# On-device MT5 runtime feasibility: Redmi A5

## Known device profile

The target test device is a Redmi A5 with Android 15 and 4 GB physical RAM. Xiaomi lists the chipset as UNISOC T7250, an eight-core 64-bit CPU up to 1.8 GHz, with Mali-G57 graphics. The exact Android ABI and graphics-driver behavior should still be confirmed on the actual handset before selecting a runtime.

## What this means

- The phone can build and run the native Android app.
- The phone's 4 GB RAM is a tight budget for Android plus a desktop compatibility layer plus a Windows trading terminal.
- The Mali GPU and UNISOC chipset are not a guarantee of compatibility with a particular Windows-on-Android environment.
- Android background limits, thermal throttling, battery management, and network interruptions are important risks for an always-on trading process.

## MT5 compatibility facts

MetaQuotes documents running the Windows MT5 terminal on desktop Linux through Wine. Its documented path covers desktop Linux distributions; it does not certify Android or this Redmi model. Running MT5 through Wine/Winlator on this phone is therefore an experiment, not a supported or proven configuration.

## Required proof-of-concept tests

1. Confirm device ABI, available RAM, free storage, and graphics/Vulkan support on the handset.
2. Install a reputable Android Windows-compatibility environment only after checking its current requirements and source.
3. Test whether the MT5 installer starts, then whether the terminal can launch and connect to a Deriv demo server.
4. Test whether a harmless EA can be loaded and execute on a demo account.
5. Test stability with the screen off, app backgrounded, phone charging, and network switching.
6. Do not enable live trading unless all tests pass repeatedly and the user explicitly chooses to proceed.

## Product decision

Do not promise that arbitrary .ex5 files will run natively in Android. An .ex5 file is intended for the MetaTrader runtime; the Android app cannot interpret it by itself. A separate native strategy engine could support selected strategies rewritten for Android, but that would be a port, not execution of arbitrary compiled EAs.

## Safety rule

The current app only stores a user-selected EA file reference. It does not compile EAs, connect to Deriv, or place trades. Keep live trading disabled until a real execution runtime and safeguards have been implemented and tested.
