
# Face Mask and Temperature Detection

This repo contains a simple reference implementation of a **NodeMCU (ESP8266)** + **Android** project:

- NodeMCU + **MLX90614** IR temperature sensor exposes the current temperature over HTTP.
- Android app lets you:
  - Enter the NodeMCU IP
  - Fetch and display the current temperature
  - Manually toggle a mask / no-mask status (placeholder for ML model integration)

Your original B.E. project report is in `docs/BE-Project-Report.pdf`. You can extend this code
to fully match your project (e.g., integrate TensorFlow Lite for mask detection, add a login
screen, history logging, etc.).

## Structure

```text
.
├─ android-app/      # Android Studio project
├─ firmware/         # NodeMCU / ESP8266 firmware (Arduino)
├─ models/           # Placeholder for mask-detection model files
├─ docs/             # Project report and docs
└─ data/             # Sample CSV logs
```

## Quick Start

1. Open `android-app/` in Android Studio, let Gradle sync, and run on a device.
2. Open `firmware/nodemcu_firmware.ino` in the Arduino IDE, update `YOUR_SSID` / `YOUR_PASSWORD`,
   upload to a NodeMCU with an MLX90614 connected.
3. In the Android app, type the IP shown in the NodeMCU serial monitor and tap **Read Temperature**.
