<div align="center">
  <img src="./app/src/main/ic_launcher-round.png" alt="Phoenix" width="128" height="128">
  <h1>Phoenix</h1>

[![GitHub release](https://img.shields.io/github/v/release/h3110w0r1d-y/Phoenix)](https://github.com/h3110w0r1d-y/Phoenix/releases)
[![CI/CD](https://github.com/h3110w0r1d-y/Phoenix/actions/workflows/release.yml/badge.svg)](https://github.com/h3110w0r1d-y/Phoenix/actions/workflows/release.yml)
![Android](https://img.shields.io/badge/Android-8.0%2B-blue)
![License](https://img.shields.io/github/license/h3110w0r1d-y/Phoenix)
![GitHub stars](https://img.shields.io/github/stars/h3110w0r1d-y/Phoenix?style=social)
</div>

---

[简体中文](README.md) | English

## About

Based on Xposed. It hooks the process creation functions of the system framework and
changes the MaxOomAdj of a process to keep app processes alive.

Android 8+ is supported in theory. Earlier testing covered Android 15 ~ 17.
On ColorOS 17 we confirmed that the framework and freezer hooks load. Behavior
can vary by device. See [Hook.kt](./app/src/main/java/com/h3110w0r1d/phoenix/hook/Hook.kt).

## Download

  - [Latest Release](https://github.com/h3110w0r1d-y/Phoenix/releases/latest)

## Usage

1. Enable Phoenix in LSPosed, select **System Framework**, and reboot. This scope covers process and Activity settings and freeze prevention.
2. Turn on Phoenix and enable keep-alive for an app. MaxAdj uses the app's override or the global value. On Android 10+ Phoenix also tries to update running processes.
3. Expand the app to configure Persistent, Activity, Service, and freeze prevention independently. Disabling keep-alive preserves those preferences. To use Service keep-alive, also select the app in LSPosed, grant notification permission and choose the services. This option is available for apps targeting SDKs below 34 and takes effect when the selected services are created.

### Prevent freezing (Android 11+, experimental)

Reboot after updating Phoenix so the system framework loads the new code. Enable
Phoenix and keep-alive for the selected app, expand its row and turn on **Prevent
freezing**. This option is off by default and works independently of Persistent.
The row shows which Android or ColorOS Hans hooks were registered. Open an
already frozen app once to resume it.

The option only affects future automatic freeze decisions. It may increase
battery use. Other device policies can still suspend the app. Keep a way to
disable the module in LSPosed before changing system framework hooks.

## Screenshots

<details>
    <summary>Click to expand the screenshots</summary>
    <img src="img/home.png" width="300">
    <img src="img/app.png" width="300">
    <img src="img/setting.png" width="300">
</details>

## Language

The app follows the system language. A device in Chinese shows the original Simplified
Chinese text; every other language falls back to English, which is the default resource
set.

To choose the language explicitly, use the per-app language preference of Android 13+:
**Settings › Apps › Phoenix › Language**.

## Roadmap

  - [x] Configure the default MaxAdj
  - [x] Configure a different MaxAdj per app
  - [x] Support for enabling Persistent
  - [x] Activity keep-alive (Android 11+)
  - [x] Service keep-alive (TargetApi < 34)

Suggestions and problems are welcome: open an Issue, or join the QQ group 1083682874.

## Donate

<img src="img/wechat.png" width="300">
<img src="img/alipay.jpg" width="300">

## ❤️Sponsors

- [Jie0746](https://github.com/Jie0746)
