from __future__ import annotations
import asyncio, logging, os, shutil, subprocess
from pathlib import Path
from fastapi import FastAPI, HTTPException, WebSocket, WebSocketDisconnect
from fastapi.responses import FileResponse
from fastapi.staticfiles import StaticFiles

ROOT = Path(__file__).resolve().parents[2]
WEB = ROOT.parent / "web-client"
ADB = os.environ.get("PHONEBRIDGE_ADB") or shutil.which("adb") or str(ROOT.parent / "tools" / "android-platform-tools" / "adb.exe")
ALLOWED_ORIGINS = {"http://127.0.0.1:8000", "http://localhost:8000"}
logging.basicConfig(level=os.getenv("PHONEBRIDGE_LOG_LEVEL", "INFO"))
log = logging.getLogger("phonebridge")
app = FastAPI(title="PhoneBridge Local Agent", version="0.1.0")
phone: WebSocket | None = None
viewers: set[WebSocket] = set()
latest: bytes | None = None
active_serial: str | None = None
lock = asyncio.Lock()

def origin_allowed(ws: WebSocket, native: bool = False) -> bool:
    origin = ws.headers.get("origin")
    return (native and not origin) or origin in ALLOWED_ORIGINS

def adb(*args: str) -> str:
    if not Path(ADB).exists() and shutil.which(ADB) is None:
        raise RuntimeError(f"ADB not found at {ADB}. Install Android Platform Tools and set PHONEBRIDGE_ADB.")
    p = subprocess.run([ADB, *args], capture_output=True, text=True, timeout=15, creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0))
    if p.returncode: raise RuntimeError((p.stderr or p.stdout).strip() or "ADB failed")
    return p.stdout.strip()

def devices():
    result=[]
    for line in adb("devices","-l").splitlines()[1:]:
        parts=line.split()
        if len(parts)<2: continue
        attrs={}
        for item in parts[2:]:
            if ":" in item:
                k,v=item.split(":",1); attrs[k]=v
        result.append({"serial":parts[0],"state":parts[1],"model":attrs.get("model","Android device").replace("_"," "),"product":attrs.get("product","")})
    return result

@app.get("/api/health")
async def health(): return {"ok":True,"name":"PhoneBridge","version":app.version}

@app.get("/api/devices")
async def list_devices():
    try: return {"devices":devices()}
    except Exception as e: raise HTTPException(503,str(e)) from e

@app.post("/api/connect/{serial}")
async def connect(serial:str):
    global active_serial
    try:
        if serial not in {d["serial"] for d in devices() if d["state"]=="device"}: raise HTTPException(404,"Device not connected or USB debugging not authorized.")
        adb("-s",serial,"reverse","tcp:8765","tcp:8765")
        active_serial=serial
        return {"connected":True,"serial":serial,"message":"ADB tunnel ready. Open PhoneBridge Companion and approve screen capture."}
    except HTTPException: raise
    except Exception as e: raise HTTPException(500,str(e)) from e

@app.post("/api/disconnect")
async def disconnect():
    global active_serial,phone,latest
    if active_serial:
        try: adb("-s",active_serial,"reverse","--remove","tcp:8765")
        except Exception: pass
    active_serial=None; latest=None
    if phone:
        try: await phone.close()
        except Exception: pass
    phone=None
    return {"disconnected":True}

async def publish(frame:bytes):
    global latest
    latest=frame; dead=[]
    for ws in list(viewers):
        try: await ws.send_bytes(frame)
        except Exception: dead.append(ws)
    for ws in dead: viewers.discard(ws)

@app.websocket("/ws/phone")
async def phone_ws(ws:WebSocket):
    global phone
    if not origin_allowed(ws, native=True):
        await ws.close(code=1008); return
    await ws.accept()
    async with lock: phone=ws
    log.info("Phone companion connected")
    try:
        while True:
            m=await ws.receive()
            if m.get("bytes") is not None: await publish(m["bytes"])
            elif m.get("text"): log.info("Phone event: %s",m["text"][:200])
    except WebSocketDisconnect: pass
    finally:
        async with lock:
            if phone is ws: phone=None
        log.info("Phone companion disconnected")

@app.websocket("/ws/view")
async def view_ws(ws:WebSocket):
    if not origin_allowed(ws):
        await ws.close(code=1008); return
    await ws.accept(); viewers.add(ws)
    try:
        if latest: await ws.send_bytes(latest)
        while True: await ws.receive_text()
    except WebSocketDisconnect: pass
    finally: viewers.discard(ws)

@app.websocket("/ws/control")
async def control_ws(ws:WebSocket):
    if not origin_allowed(ws):
        await ws.close(code=1008); return
    await ws.accept()
    try:
        while True:
            message=await ws.receive_text()
            if phone: await phone.send_text(message)
            else: await ws.send_json({"type":"error","message":"Phone companion is not connected"})
    except WebSocketDisconnect: pass

if WEB.exists():
    app.mount("/assets",StaticFiles(directory=WEB),name="assets")
    @app.get("/")
    async def index(): return FileResponse(WEB/"index.html")

if __name__=="__main__":
    import uvicorn
    uvicorn.run("app.main:app",host="127.0.0.1",port=8000)
