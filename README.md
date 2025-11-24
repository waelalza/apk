# NodeCommander - Remote Node Monitoring & Control System

A complete production-ready system for monitoring and controlling remote nodes (VPS and Raspberry Pi) from an Android device.

## System Overview

- **FastAPI Backend**: Python-based monitoring API that runs on your VPS and Raspberry Pi
- **Android App**: Kotlin + Jetpack Compose mobile app for monitoring and controlling nodes

## Project Structure

```
.
├── node-api/          # FastAPI backend
│   ├── main.py
│   ├── actions.py
│   ├── requirements.txt
│   └── README.md
│
└── app/               # Android application
    ├── src/main/
    │   ├── java/com/yourname/nodecommander/
    │   └── res/
    ├── build.gradle.kts
    └── AndroidManifest.xml
```

## Quick Start

### Backend Setup

1. **Navigate to backend directory:**
   ```bash
   cd node-api
   ```

2. **Install dependencies:**
   ```bash
   pip install -r requirements.txt
   ```

3. **Create `.env` file:**
   ```env
   API_KEY=your-secret-api-key-here
   ```

4. **Run the server:**
   ```bash
   uvicorn main:app --host 0.0.0.0 --port 8000
   ```

See `node-api/README.md` for detailed backend documentation.

### Android App Setup

1. **Open in Android Studio:**
   - Open the `app` folder as an Android Studio project
   - Sync Gradle files
   - Wait for dependencies to download

2. **Build and Run:**
   - Connect an Android device or start an emulator
   - Click "Run" or press Shift+F10

3. **Configure in App:**
   - Open Settings (gear icon in top bar)
   - Enter VPS URL (e.g., `https://vps.example.com:8000`)
   - Enter Raspberry Pi URL (e.g., `http://192.168.1.100:8000`)
   - Enter API Key
   - Test connections
   - Save settings

## Features

### Backend Features
- ✅ System status monitoring (CPU, RAM, Disk, Uptime)
- ✅ Service status checking (Docker, Tailscale, custom services)
- ✅ Remote action execution (restart services, reboot, update)
- ✅ API key authentication
- ✅ Works on both VPS and Raspberry Pi

### Android App Features
- ✅ Dark theme Material3 design
- ✅ Real-time monitoring with 15-second polling
- ✅ Two-node support (VPS + Raspberry Pi)
- ✅ System resource visualization (CPU, RAM, Disk)
- ✅ Service management with restart capability
- ✅ Remote action execution
- ✅ Encrypted settings storage
- ✅ Connection testing
- ✅ Beautiful, premium UI

## Security

- **API Key Authentication**: All endpoints require `X-API-Key` header
- **Encrypted Storage**: Android app uses EncryptedSharedPreferences
- **HTTPS Support**: Backend can run behind reverse proxy with SSL
- **Self-Signed Cert Support**: Android app accepts self-signed certificates

## Configuration

### Backend Actions

Edit `node-api/actions.py` to customize available actions:

```python
ACTIONS = {
    "restart_docker": "systemctl restart docker",
    "restart_tailscale": "systemctl restart tailscaled",
    # Add your custom actions here
}
```

### Monitored Services

Edit `node-api/main.py` to change monitored services:

```python
MONITORED_SERVICES = [
    "docker",
    "tailscaled",
    "my-bot.service",
    "wg-quick@wg0",
    "ssh",
]
```

## Troubleshooting

### Backend Issues

- **Permission Denied**: Ensure user has sudo access for systemctl commands
- **Service Not Found**: Some services may not exist on all systems
- **Port Already in Use**: Change port in uvicorn command

### Android App Issues

- **Connection Failed**: Check URL format and API key
- **SSL Errors**: App accepts self-signed certs, but ensure URL is correct
- **No Data**: Verify backend is running and accessible

## Development

### Backend Development
```bash
cd node-api
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

### Android Development
- Open in Android Studio
- Enable "Build Variants" for different build types
- Use Logcat for debugging

## Production Deployment

### Backend
1. Use systemd service or supervisor
2. Set up reverse proxy (Nginx) with SSL
3. Configure firewall rules
4. Use strong API key

### Android
1. Generate signed APK
2. Test on multiple devices
3. Distribute via Play Store or direct install

## License

This project is provided as-is for personal and commercial use.

## Support

For issues or questions:
1. Check the README files in each component
2. Review error logs
3. Verify configuration settings

---

**Built with ❤️ using FastAPI, Kotlin, and Jetpack Compose**

