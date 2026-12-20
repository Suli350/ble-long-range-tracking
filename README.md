# BLE Long-Range Tracking

A 2018 Android prototype from a computer engineering capstone at Umm Al-Qura University. The project explored how a nearby phone could help find a Bluetooth Low Energy (BLE) tag outside the searcher's direct range.

This archive contains the `BLE_Expanded26` source snapshot. The original handoff also contained a later demo APK, but not its matching source. The APK is not included here. This is an archival prototype, not a production tracking app.

## What's in the code

- `app/src/main/java/final1/project/app/ble`: beacon scanning, device records, and the scan results list.
- `app/src/main/java/final1/project/app/main`: the search screen and app flow, BLE advertising, and storage for saved tags.
- `app/src/main/res`: the original Android UI resources, with personal contact details and student IDs removed.

The relay was intended to extend reach by adding a second phone, not to increase a BLE radio's physical range. Received signal strength (RSSI) can vary with orientation, obstructions, and the surrounding environment. The project materials do not establish a measured range or timing result.

## Build notes

The archived Gradle files target Android SDK 27 and Build Tools 27.0.2, with Android Gradle Plugin 3.0.1 and Gradle 4.1. Use a compatible legacy Android toolchain and JDK if reconstructing the build. Gradle wrapper executables and binaries are not bundled. Some old dependencies use JCenter, so a fresh build may require dependency migration. A build on a current Android toolchain and an on-device test have not been verified.

The archived manifest referenced a Google Maps key. The source now uses the optional `MAPS_API_KEY` environment variable at build time instead of embedding a credential. Do not put keys in source control.

## Credits

This was a team capstone. The original app credits the five student developers in its About screen and identifies the university supervisor. The GitHub commit identifies the account that imported the files; it is not a claim of sole authorship. No open-source license is granted by this archive.
