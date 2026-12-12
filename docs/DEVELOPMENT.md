# Windows development

All project files, SDKs, caches, temporary files and build outputs belong on E:. Expected root: E:\PhoneBridge.

## Desktop agent
PowerShell commands:
    Set-Location E:\PhoneBridge
    py -3.11 -m venv desktop-agent\.venv
    .\desktop-agent\.venv\Scripts\Activate.ps1
    python -m pip install --upgrade pip
    pip install -r desktop-agent\requirements.txt
    $env:PHONEBRIDGE_ADB = "E:\PhoneBridge\tools\android-platform-tools\adb.exe"
    $env:TEMP = "E:\PhoneBridge\temp"
    $env:TMP = "E:\PhoneBridge\temp"
    Set-Location E:\PhoneBridge\desktop-agent
    python -m app.main

Open http://127.0.0.1:8000.

## Android
Install JDK 17 and Android SDK under E:\PhoneBridge\tools. Set ANDROID_HOME, ANDROID_USER_HOME and GRADLE_USER_HOME to E: locations. Open android-companion in Android Studio or build with Gradle configured to use the E: Gradle home.

The Gradle wrapper is not checked in yet. Generate it using a trusted Gradle installation after inspecting the Windows toolchain.

## USB test
Enable Developer options and USB debugging, connect the phone, accept the RSA prompt, confirm adb devices -l shows state device, start the agent, press Connect, open the companion, enable Accessibility if gestures are needed, tap Start screen mirroring and approve capture.

## Known limitations
- Web UI is functional scaffolding and can be replaced by the Claude-designed interface.
- JPEG frame streaming is bandwidth-heavy and currently targets a low frame rate.
- Wi-Fi pairing and LAN listener are not implemented; agent is loopback-only.
- Keyboard text entry is basic and varies by app/IME.
- WebRTC, hosted accounts/signalling, TURN, Bluetooth discovery, audio, file transfer and multi-device sessions are future work.
- Android code has not yet been compiled or tested on a physical phone.
