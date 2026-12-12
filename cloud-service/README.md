# Hosted mode (planned)

Not enabled in the local MVP. Before launch implement user authentication, device ownership, outbound authenticated agent connections, short-lived pairing credentials, WebRTC signalling, STUN/TURN, TLS, origin validation, abuse prevention and audit events.

Cloud should coordinate sessions without proxying or persisting screen contents by default. Hosted browsers cannot directly access a user's USB device; the Windows agent must initiate an authenticated outbound connection.
