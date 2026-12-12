# PhoneBridge

Universal Android screen mirroring and remote-control platform for Windows.

This repository is being initialized with the PhoneBridge application source. All local development files, SDKs, caches, temporary files and build outputs are configured to live under `E:\PhoneBridge`.

## Components

- `desktop-agent/`: Python FastAPI service, ADB device discovery, session routing and browser WebSocket endpoints.
- `android-companion/`: Java Android companion app using MediaProjection for user-approved screen capture and AccessibilityService for explicitly enabled remote gestures.
- `web-client/`: browser UI and live MJPEG/JPEG-frame viewer with touch, pointer and keyboard controls.
- `cloud-service/`: hosted-mode architecture and deployment notes; local mode is the first supported deployment.
- `shared/`: protocol and security documentation.

## Current transport design

USB uses ADB to install/launch the companion and `adb reverse` to expose the Windows agent to the phone. Wi-Fi uses a paired local-network connection to the Windows agent. Bluetooth is reserved for optional discovery/pairing and is not used for video. The first implementation uses JPEG frame streaming over WebSocket as a portable baseline; WebRTC is the planned high-performance media transport.

## Requirements

- Windows 10/11
- Python 3.11+
- JDK 17
- Android SDK Platform Tools and Android SDK Platform 35+
- Android device with USB debugging enabled for USB setup

## Security

Screen capture requires Android MediaProjection consent. Remote gestures require the user to enable the PhoneBridge Accessibility Service. The local agent binds to loopback by default. Do not expose it to an untrusted network. Hosted mode is not enabled by default.

## Local development

See `docs/DEVELOPMENT.md` and `docs/ARCHITECTURE.md`.
