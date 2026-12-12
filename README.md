# PhoneBridge

Universal Android screen mirroring and remote-control platform for Windows.

All project files, SDKs, caches, temporary files and build outputs are intended to live under E:\\PhoneBridge. Development is Windows-only; no Linux or WSL is required.

## Repository components

- desktop-agent: Python FastAPI service, ADB discovery, USB reverse tunnel, WebSocket relay and local browser hosting.
- android-companion: Java Android app using MediaProjection for user-approved capture and AccessibilityService for explicitly enabled gestures.
- web-client: browser interface with live JPEG frame preview and basic pointer/keyboard controls.
- cloud-service: hosted-mode design notes; hosted mode is not implemented in this MVP.
- docs: architecture, development and protocol notes.

## Implemented local USB MVP

1. Windows agent discovers authorized Android devices with ADB.
2. Connect creates an ADB reverse tunnel on TCP port 8765.
3. User opens the Android companion, enables Accessibility if remote gestures are desired, and approves MediaProjection.
4. Companion streams JPEG frames to the Windows agent over WebSocket.
5. Browser displays frames and forwards supported touch/navigation/text commands.

The initial JPEG/WebSocket transport is a compatibility baseline, not the final high-performance media pipeline. WebRTC with hardware H.264 encoding is planned as a subsequent upgrade.

## Not implemented yet

- Wi-Fi pairing and authenticated LAN listener.
- Bluetooth discovery/pairing.
- WebRTC media transport, STUN/TURN and hosted signalling.
- Cloud accounts, multi-device sessions, audio and file transfer.
- Production packaging and automated compatibility testing.

## Requirements

- Windows 10/11
- Python 3.11+
- JDK 17
- Android SDK Platform Tools and Android SDK Platform 35+
- Android device with USB debugging enabled for USB setup

## Security

MediaProjection requires explicit user approval. Remote gestures require the user to enable the PhoneBridge Accessibility Service. The local agent binds to loopback and validates browser WebSocket origins. Do not expose this development agent to an untrusted network. Protected Android surfaces may be blocked from capture.

## Local development

Follow docs/DEVELOPMENT.md. Android sources have not yet been compiled or tested on a physical device.
