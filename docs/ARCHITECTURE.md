# PhoneBridge architecture

The repository contains a local Windows MVP and documented extension points for hosted mode.

## Local data flow
1. Windows FastAPI agent discovers an authorized Android device with ADB.
2. Agent creates an ADB reverse tunnel on TCP port 8765.
3. User opens the Java companion and explicitly approves MediaProjection.
4. Companion connects to ws://127.0.0.1:8765/ws/phone through the ADB reverse tunnel.
5. Companion sends JPEG frames as binary WebSocket messages.
6. Browser receives frames on /ws/view and sends normalized input commands to /ws/control.
7. Agent relays commands; AccessibilityService performs supported gestures and navigation.

## Transport roadmap
JPEG/WebSocket is the initial compatibility baseline, not a high-performance final codec. WebRTC with MediaCodec H.264, RTCPeerConnection, ICE/STUN and optional TURN is the next media milestone.

## Wi-Fi and hosted mode
Current agent binds to loopback only. Wi-Fi requires an explicitly enabled LAN listener, pairing, authentication, TLS or secure local transport, origin checks and session authorization. Hosted mode additionally requires user accounts and an outbound authenticated agent connection. These modes are documented but not implemented in this MVP.

## Security
MediaProjection requires user consent. AccessibilityService must be enabled manually. Protected Android surfaces may be blocked. Do not expose the unauthenticated development agent to an untrusted network.
