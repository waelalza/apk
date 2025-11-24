# Node API - FastAPI Monitoring & Control Server

A production-ready FastAPI server for monitoring system resources and executing remote actions on VPS or Raspberry Pi nodes. Designed to work seamlessly with the NodeCommander Android application.

## Features

- ✅ **System Status Monitoring**: Real-time CPU, RAM, Disk usage, and uptime tracking
- ✅ **Service Management**: Monitor and control systemd services (Docker, Tailscale, custom services)
- ✅ **Remote Actions**: Execute predefined safe actions (restart services, reboot, system updates)
- ✅ **API Key Authentication**: Secure access with X-API-Key header authentication
- ✅ **Cross-Platform**: Works on both VPS (Ubuntu/Debian) and Raspberry Pi (Raspberry Pi OS/Kali Linux)
- ✅ **Lightweight**: Minimal dependencies, fast startup, low resource usage

## Requirements

- Python 3.8 or higher
- Linux-based system (Ubuntu, Debian, Raspberry Pi OS, Kali Linux)
- Systemd (for service management)
- Sudo access (for executing privileged commands)

## Installation

### 1. Install Python Dependencies

```bash
pip install -r requirements.txt
```

Or using a virtual environment (recommended):

```bash
python3 -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
pip install -r requirements.txt
```

### 2. Configure API Key

Create a `.env` file in the project root:

```env
API_KEY=your-secret-api-key-here
```

**Generate a secure API key:**

```bash
python3 -c "import secrets; print(secrets.token_urlsafe(32))"
```

Or export as an environment variable:

```bash
export API_KEY=your-secret-api-key-here
```

### 3. Run the Server

**Development mode:**

```bash
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

**Production mode:**

```bash
uvicorn main:app --host 0.0.0.0 --port 8000
```

Or using Python directly:

```bash
python main.py
```

## API Endpoints

All endpoints require the `X-API-Key` header with your configured API key.

### GET /api/status

Returns comprehensive system status including hostname, uptime, resource usage, and service statuses.

**Headers:**
```
X-API-Key: your-api-key-here
```

**Response Example:**
```json
{
  "hostname": "raspberrypi",
  "uptime": "5d 12h 30m",
  "cpu_percent": 15.5,
  "mem_percent": 45.2,
  "mem_used": 1932739584,
  "mem_total": 4278190080,
  "disk_percent": 62.3,
  "disk_used": 65432109876,
  "disk_total": 105000000000,
  "services": [
    {"name": "docker", "status": "active"},
    {"name": "tailscaled", "status": "active"},
    {"name": "my-bot.service", "status": "inactive"},
    {"name": "wg-quick@wg0", "status": "active"},
    {"name": "ssh", "status": "active"}
  ]
}
```

**Service Status Values:**
- `active`: Service is running
- `inactive`: Service is stopped
- `failed`: Service has failed
- `unknown`: Unable to determine status

### GET /api/services

Returns a detailed list of all monitored services and their current status.

**Response Example:**
```json
{
  "services": [
    {"name": "docker", "status": "active"},
    {"name": "tailscaled", "status": "active"},
    {"name": "my-bot.service", "status": "inactive"}
  ]
}
```

### POST /api/action

Execute a predefined system action.

**Headers:**
```
X-API-Key: your-api-key-here
Content-Type: application/json
```

**Request Body:**
```json
{
  "action": "restart_docker"
}
```

**Available Actions:**

| Action | Description | Command |
|--------|-------------|---------|
| `restart_docker` | Restart Docker service | `systemctl restart docker` |
| `restart_tailscale` | Restart Tailscale service | `systemctl restart tailscaled` |
| `restart_bot` | Restart custom bot service | `systemctl restart my-bot.service` |
| `reboot_node` | Reboot the system | `reboot now` |
| `update_system` | Update system packages | `apt update && apt upgrade -y && apt autoremove -y` |
| `restart_wireguard` | Restart WireGuard VPN | `wg-quick down wg0 && wg-quick up wg0` |

**Success Response:**
```json
{
  "success": true,
  "message": "Action 'restart_docker' executed successfully",
  "output": ""
}
```

**Error Response:**
```json
{
  "success": false,
  "message": "Action 'restart_docker' failed",
  "error": "Error message here"
}
```

## Configuration

### Customizing Actions

Edit `actions.py` to add or modify available actions:

```python
ACTIONS = {
    "restart_docker": "systemctl restart docker",
    "restart_tailscale": "systemctl restart tailscaled",
    "restart_bot": "systemctl restart my-bot.service",
    "reboot_node": "reboot now",
    "update_system": "apt update && apt upgrade -y && apt autoremove -y",
    "restart_wireguard": "wg-quick down wg0 && wg-quick up wg0",
    # Add your custom actions here
    "restart_nginx": "systemctl restart nginx",
    "backup_database": "/usr/local/bin/backup.sh",
}
```

### Customizing Monitored Services

Edit `main.py` to change which services are monitored:

```python
MONITORED_SERVICES = [
    "docker",
    "tailscaled",
    "my-bot.service",
    "wg-quick@wg0",
    "ssh",
    # Add your services here
    "nginx",
    "postgresql",
]
```

## Production Deployment

### Running as a Systemd Service

Create `/etc/systemd/system/node-api.service`:

```ini
[Unit]
Description=Node API FastAPI Server
After=network.target

[Service]
Type=simple
User=youruser
WorkingDirectory=/path/to/node-api
Environment="PATH=/path/to/venv/bin"
ExecStart=/path/to/venv/bin/uvicorn main:app --host 0.0.0.0 --port 8000
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

Enable and start the service:

```bash
sudo systemctl daemon-reload
sudo systemctl enable node-api
sudo systemctl start node-api
sudo systemctl status node-api
```

### Running Behind Reverse Proxy (Nginx)

**Nginx Configuration** (`/etc/nginx/sites-available/node-api`):

```nginx
server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://127.0.0.1:8000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket support (if needed)
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        
        # Timeouts
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }
}
```

Enable the site:

```bash
sudo ln -s /etc/nginx/sites-available/node-api /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx
```

### SSL/HTTPS Setup (Let's Encrypt)

```bash
sudo apt install certbot python3-certbot-nginx
sudo certbot --nginx -d your-domain.com
```

Certbot will automatically configure SSL and renew certificates.

### Firewall Configuration

**UFW (Ubuntu/Debian):**

```bash
# Allow SSH (if not already allowed)
sudo ufw allow 22/tcp

# Allow HTTP/HTTPS (if using reverse proxy)
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp

# Or allow direct access to API (not recommended for production)
sudo ufw allow 8000/tcp

sudo ufw enable
```

**Firewalld (RHEL/CentOS):**

```bash
sudo firewall-cmd --permanent --add-port=8000/tcp
sudo firewall-cmd --reload
```

## Security Best Practices

### 1. Strong API Key

Generate a cryptographically secure API key:

```bash
python3 -c "import secrets; print(secrets.token_urlsafe(32))"
```

### 2. Sudo Configuration

Configure passwordless sudo for specific commands only:

```bash
sudo visudo
```

Add (replace `youruser` with your actual username):

```
youruser ALL=(ALL) NOPASSWD: /usr/bin/systemctl, /sbin/reboot, /usr/bin/apt, /usr/bin/wg-quick
```

### 3. Network Security

- **Use Tailscale/VPN**: Don't expose the API directly to the internet
- **Firewall Rules**: Only allow access from trusted IPs
- **HTTPS Only**: Always use HTTPS in production (via reverse proxy)
- **Rate Limiting**: Consider adding rate limiting for production use

### 4. File Permissions

```bash
chmod 600 .env  # Protect API key file
chmod 700 /path/to/node-api  # Restrict directory access
```

### 5. Regular Updates

Keep the system and dependencies updated:

```bash
pip install --upgrade -r requirements.txt
```

## Troubleshooting

### Permission Denied Errors

**Issue**: `Permission denied` when executing actions

**Solution**: 
1. Verify sudo configuration (see Security section)
2. Check user has sudo access: `sudo -l`
3. Ensure commands in `actions.py` are correct

### Service Not Found

**Issue**: Services show as "unknown" or "inactive" when they should be active

**Solution**:
1. Verify service name is correct: `systemctl list-units --type=service`
2. Check if service exists: `systemctl status service-name`
3. Some services may not exist on all systems (e.g., `wg-quick@wg0`)

### Port Already in Use

**Issue**: `Address already in use` error

**Solution**:
```bash
# Find process using port 8000
sudo lsof -i :8000
# Or
sudo netstat -tulpn | grep 8000

# Kill the process
sudo kill -9 <PID>
```

### API Key Not Working

**Issue**: 401 Unauthorized errors

**Solution**:
1. Verify `.env` file exists and contains `API_KEY=...`
2. Check API key matches in Android app settings
3. Ensure header is `X-API-Key` (case-sensitive)
4. Restart the server after changing `.env`

### High CPU Usage

**Issue**: Server using too much CPU

**Solution**:
1. Reduce polling frequency in Android app
2. Check for errors in logs
3. Monitor with: `htop` or `top`

## Monitoring & Logs

### View Logs (Systemd Service)

```bash
sudo journalctl -u node-api -f
```

### View Recent Logs

```bash
sudo journalctl -u node-api -n 100
```

### Check Service Status

```bash
sudo systemctl status node-api
```

## Development

### Run with Auto-Reload

```bash
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

### Test Endpoints Locally

```bash
# Get status
curl -H "X-API-Key: your-api-key" http://localhost:8000/api/status

# Execute action
curl -X POST -H "X-API-Key: your-api-key" \
  -H "Content-Type: application/json" \
  -d '{"action":"restart_docker"}' \
  http://localhost:8000/api/action
```

## Support

For issues, questions, or contributions:

1. Check this README for common solutions
2. Review error logs: `sudo journalctl -u node-api`
3. Verify configuration files are correct
4. Test API endpoints with curl

## License

This project is provided as-is for personal and commercial use.

---

**Version**: 1.0.0  
**Last Updated**: 2024
