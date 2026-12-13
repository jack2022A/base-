# REAPER Surface — Web Preview

This folder contains the browser-only visual prototype for reviewing the product UI before building Windows and Android installers.

## Run locally

Open `index.html` in a modern browser. No backend, REAPER process, audio engine, or network bridge is required for this design phase.

## Current scope

- Responsive mixer and channel strips
- Channel banks
- Rack and effect catalogue
- Example Waves plugin catalogue (illustrative names only)
- Scenes and layouts
- Master controls
- Feature roadmap

## Important

This is a visual prototype. Faders, transport, mute/solo and navigation demonstrate UI behavior only; they do not process audio or change REAPER projects. Plugin names are examples and are not scanned from the host computer.

## Delivery order

1. Validate and refine the visual experience in the browser.
2. Complete rack editors, routing, snapshots, automation and project views.
3. Freeze the feature specification.
4. Build the Windows installer and test the REAPER communication layer.
5. Build the Android APK and test tablet-to-Windows communication.
