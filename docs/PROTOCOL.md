# Local WebSocket protocol

Phone to agent: /ws/phone. Binary messages are JPEG frames; text messages are optional status events.

Browser to agent: /ws/control. Commands:
- {"type":"tap","x":0.5,"y":0.5}
- {"type":"swipe","x1":0.5,"y1":0.8,"x2":0.5,"y2":0.2,"duration":300}
- {"type":"back"}
- {"type":"home"}
- {"type":"text","text":"example"}

Coordinates are normalized to the rendered image dimensions.
