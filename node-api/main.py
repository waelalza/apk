import os
import subprocess
import time
from typing import List, Dict, Optional
from datetime import timedelta

import psutil
from dotenv import load_dotenv
from fastapi import FastAPI, Header, HTTPException, status
from fastapi.responses import JSONResponse
from pydantic import BaseModel

# Load environment variables
load_dotenv()

app = FastAPI(title="Node API", version="1.0.0")

# Load API key from environment
API_KEY = os.getenv("API_KEY", "")

if not API_KEY:
    print("WARNING: API_KEY not set in environment or .env file")


def verify_api_key(x_api_key: Optional[str] = Header(None)) -> None:
    """Verify API key from X-API-Key header"""
    if not API_KEY:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="API key not configured on server"
        )
    if x_api_key != API_KEY:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Invalid API key"
        )


def get_service_status(service_name: str) -> str:
    """Get systemd service status"""
    try:
        # Handle special case for wireguard
        if service_name.startswith("wg-quick@"):
            # Check if interface exists
            result = subprocess.run(
                ["ip", "link", "show", "wg0"],
                capture_output=True,
                text=True,
                timeout=5
            )
            if result.returncode == 0:
                return "active"
            return "inactive"
        
        # Standard systemd service check
        result = subprocess.run(
            ["systemctl", "is-active", "--quiet", service_name],
            capture_output=True,
            timeout=5
        )
        if result.returncode == 0:
            return "active"
        
        # Check if service exists and is failed
        result = subprocess.run(
            ["systemctl", "is-failed", "--quiet", service_name],
            capture_output=True,
            timeout=5
        )
        if result.returncode == 0:
            return "failed"
        
        return "inactive"
    except Exception:
        return "unknown"


def get_uptime() -> str:
    """Get human-readable uptime"""
    uptime_seconds = time.time() - psutil.boot_time()
    uptime_delta = timedelta(seconds=int(uptime_seconds))
    days = uptime_delta.days
    hours, remainder = divmod(uptime_delta.seconds, 3600)
    minutes, _ = divmod(remainder, 60)
    
    if days > 0:
        return f"{days}d {hours}h {minutes}m"
    elif hours > 0:
        return f"{hours}h {minutes}m"
    else:
        return f"{minutes}m"


# Services to monitor
MONITORED_SERVICES = [
    "docker",
    "tailscaled",
    "my-bot.service",
    "wg-quick@wg0",
    "ssh",
]


class ServiceStatus(BaseModel):
    name: str
    status: str


class StatusResponse(BaseModel):
    hostname: str
    uptime: str
    cpu_percent: float
    mem_percent: float
    mem_used: int
    mem_total: int
    disk_percent: float
    disk_used: int
    disk_total: int
    services: List[ServiceStatus]


class ActionRequest(BaseModel):
    action: str


@app.get("/")
async def root():
    return {"message": "Node API", "version": "1.0.0"}


@app.get("/api/status")
async def get_status(x_api_key: Optional[str] = Header(None)):
    """Get system status"""
    verify_api_key(x_api_key)
    
    try:
        # Hostname
        hostname = os.uname().nodename
        
        # CPU
        cpu_percent = psutil.cpu_percent(interval=0.1)
        
        # Memory
        mem = psutil.virtual_memory()
        mem_percent = mem.percent
        mem_used = mem.used
        mem_total = mem.total
        
        # Disk
        disk = psutil.disk_usage('/')
        disk_percent = disk.percent
        disk_used = disk.used
        disk_total = disk.total
        
        # Services
        services = []
        for service in MONITORED_SERVICES:
            status_val = get_service_status(service)
            services.append(ServiceStatus(name=service, status=status_val))
        
        return StatusResponse(
            hostname=hostname,
            uptime=get_uptime(),
            cpu_percent=round(cpu_percent, 1),
            mem_percent=round(mem_percent, 1),
            mem_used=mem_used,
            mem_total=mem_total,
            disk_percent=round(disk_percent, 1),
            disk_used=disk_used,
            disk_total=disk_total,
            services=services
        )
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Error getting status: {str(e)}"
        )


@app.get("/api/services")
async def get_services(x_api_key: Optional[str] = Header(None)):
    """Get detailed service list"""
    verify_api_key(x_api_key)
    
    try:
        services = []
        for service in MONITORED_SERVICES:
            status_val = get_service_status(service)
            services.append({
                "name": service,
                "status": status_val
            })
        return {"services": services}
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Error getting services: {str(e)}"
        )


@app.post("/api/action")
async def execute_action(
    request: ActionRequest,
    x_api_key: Optional[str] = Header(None)
):
    """Execute a predefined action"""
    verify_api_key(x_api_key)
    
    from actions import ACTIONS
    
    if request.action not in ACTIONS:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"Unknown action: {request.action}"
        )
    
    command = ACTIONS[request.action]
    
    try:
        # Execute command with sudo if needed (for systemctl commands)
        if command.startswith("systemctl") or command.startswith("reboot") or command.startswith("apt") or command.startswith("wg-quick"):
            # Use sudo for privileged commands
            full_command = f"sudo {command}"
        else:
            full_command = command
        
        result = subprocess.run(
            full_command,
            shell=True,
            capture_output=True,
            text=True,
            timeout=300  # 5 minute timeout
        )
        
        if result.returncode == 0:
            return {
                "success": True,
                "message": f"Action '{request.action}' executed successfully",
                "output": result.stdout
            }
        else:
            return JSONResponse(
                status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
                content={
                    "success": False,
                    "message": f"Action '{request.action}' failed",
                    "error": result.stderr
                }
            )
    except subprocess.TimeoutExpired:
        raise HTTPException(
            status_code=status.HTTP_504_GATEWAY_TIMEOUT,
            detail="Action timed out"
        )
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Error executing action: {str(e)}"
        )


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)

