# Quick Setup Guide

## Backend (FastAPI)

### 1. Install Python Dependencies
```bash
cd node-api
pip install -r requirements.txt
```

### 2. Create `.env` File
```bash
echo "API_KEY=your-secret-api-key-here" > .env
```

### 3. Run Server
```bash
uvicorn main:app --host 0.0.0.0 --port 8000
```

**Note**: For production, use systemd service or supervisor. See `node-api/README.md` for details.

## Android App

### 1. Open in Android Studio
- Open the `app` folder as a project
- Wait for Gradle sync to complete

### 2. Build & Run
- Connect device or start emulator
- Click Run (Shift+F10)

### 3. Configure App
1. Open Settings (gear icon)
2. Enter VPS URL: `https://your-vps.com:8000` or `http://your-vps.com:8000`
3. Enter Pi URL: `http://192.168.1.100:8000` (or your Pi's IP)
4. Enter API Key (same as in backend `.env`)
5. Test connections
6. Save

## First Run Checklist

- [ ] Backend running on VPS/Pi
- [ ] API key configured in backend `.env`
- [ ] API key entered in Android app
- [ ] URLs configured correctly
- [ ] Test connections successful
- [ ] Nodes appear in list
- [ ] Status updates every 15 seconds

## Troubleshooting

**Backend won't start:**
- Check Python version (3.8+)
- Verify all dependencies installed
- Check port 8000 is available

**Android app can't connect:**
- Verify backend is running
- Check URL format (include http:// or https://)
- Verify API key matches
- Check firewall rules
- For HTTPS with self-signed certs, app will accept them automatically

**Services show as inactive:**
- Some services may not exist on all systems
- Check service names in `node-api/main.py`
- Verify services are actually installed

## Next Steps

1. Customize actions in `node-api/actions.py`
2. Add/remove monitored services in `node-api/main.py`
3. Set up reverse proxy for HTTPS (see `node-api/README.md`)
4. Configure systemd service for auto-start
5. Generate signed APK for distribution

---

For detailed documentation, see:
- Backend: `node-api/README.md`
- Main: `README.md`

