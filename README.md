# Better MC Screenshots (UNOFFICIAL)

Build with Gradle 8.14.3 on JDK 21 using gradle clean build. Output targets Java 17. Run gradle -b check.gradle clean runClient to run the separate prelaunch probe in a clean checkout. The probe exits before opening a game window. Always clean build afterwards.

Take a screenshot with **F2**, preview it in the HUD and browse saved images in the in-game gallery. Open **F8** to adjust preview placement, chat notifications, shutter sounds and sharing settings.

This is an unofficial Fabric 1.20.1 backport of [Better MC Screenshots](https://modrinth.com/mod/better-mc-screenshots) v1.12 by GDLev.

## Installation

Install on the client with Java 17 or newer, Fabric Loader 0.16.14 or newer and Fabric API for Minecraft 1.20.1. Mod Menu is optional. No server installation is needed.

## Privacy and compatibility

Uploads are disabled by default on a fresh install. Enabling a provider can send screenshots to an external service. Review any existing settings before taking screenshots and keep **config/better_screenshots.json** private if you configure credentials. Avoid combining with other mods that replace screenshot capture.

## Alpha testing

A headless Fabric test loaded seven client mixins, checked thumbnail sampling and verified that the save callback selects the confirmed PNG even when another image is newer. Live rendering, hotkeys, audio, clipboard and external uploads have not been tested.

[Upstream source](https://github.com/GDLev/BetterMCScreenshots/tree/ec94dba5018e5d522dcd6fe0053fa3e2b880f4ab) by GDLev. Distributed under GPL-3.0-only. Please report backport issues to [JustHari01](https://github.com/JustHari01/Better-MC-Screenshots-1.20.1-Fabric-Backport/issues).

AI assisted with porting, testing and documentation.
