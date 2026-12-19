<div align="center">
  <img src="./app/src/main/ic_launcher-round.png" alt="Phoenix" width="128" height="128">
  <h1>不死鸟</h1>

[![GitHub release](https://img.shields.io/github/v/release/h3110w0r1d-y/Phoenix)](https://github.com/h3110w0r1d-y/Phoenix/releases)
[![CI/CD](https://github.com/h3110w0r1d-y/Phoenix/actions/workflows/release.yml/badge.svg)](https://github.com/h3110w0r1d-y/Phoenix/actions/workflows/release.yml)
![Android](https://img.shields.io/badge/Android-8.0%2B-blue)
![License](https://img.shields.io/github/license/h3110w0r1d-y/Phoenix)
![GitHub stars](https://img.shields.io/github/stars/h3110w0r1d-y/Phoenix?style=social)
</div>

---

简体中文 | [English](README.en.md)

## 项目简介

基于 Xposed，Hook 系统框架的进程创建函数，修改进程的 MaxOomAdj 实现应用进程保活。

理论上支持 Android 8+。此前在 Android 15～17 上测试过，ColorOS 17 上已确认系统框架和冻结入口可加载。不同系统上的实际效果仍需验证。入口见 [Hook.kt](./app/src/main/java/com/h3110w0r1d/phoenix/hook/Hook.kt)。

## 下载模块

  - [Latest Release](https://github.com/h3110w0r1d-y/Phoenix/releases/latest)

## 使用说明

1. 在 LSPosed 启用模块，勾选「系统框架」并重启系统。仅使用进程保活、Activity 保活或禁止冻结时，无需勾选目标应用。
2. 打开不死鸟总开关，再打开目标应用的主开关。MaxAdj 自动生效，优先使用单应用设置，选择「默认」时跟随全局值。Android 10+ 会尝试同步更新运行中的进程。
3. 展开应用可分别设置 Persistent、Activity 保活、Service 保活和禁止冻结。关闭应用主开关会保留子选项，重新启用时沿用。Service 保活还需在 LSPosed 勾选目标应用、授予通知权限并选择服务，界面仅对目标 SDK 低于 34 的应用开放。已创建的服务需等下次创建时应用设置。

### 禁止冻结（Android 11+，实验性）

更新模块后需重启系统以加载系统端代码。打开模块总开关，勾选需要保活的应用，展开该应用并打开「禁止冻结」。默认关闭，不要求开启 Persistent。设置页会显示成功匹配的 Android 缓存冻结或 ColorOS Hans 入口。已冻结的应用请先手动打开一次。

开关只影响之后的自动冻结决策，可能增加后台耗电。不同系统可能有独立策略，不能保证持续运行。涉及系统框架的更新请预留在 LSPosed 停用模块的恢复方式。详见[适配说明](./docs/freezer.md)。

## 应用截图

<details>
    <summary>点击展开截图</summary>
    <img src="img/home.png" width="300">
    <img src="img/app.png" width="300">
    <img src="img/setting.png" width="300">
</details>

## 画饼

  - [x] 配置默认MaxAdj
  - [x] 为应用配置不同MaxAdj
  - [x] 支持开启Persistent
  - [x] 保活Activity (Android 11+)
  - [x] 保活Service (TargetApi < 34)

如有建议或问题欢迎提交 Issue 反馈或加群交流1083682874。

## 打赏

<img src="img/wechat.png" width="300">
<img src="img/alipay.jpg" width="300">

## ❤️赞助者

- [Jie0746](https://github.com/Jie0746)
