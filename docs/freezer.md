# 禁止冻结

## 本机现象

在一台 ColorOS 17 设备上，前台服务仍在运行，进程的 `oom_score_adj` 为 −800，控制组的 `cgroup.events` 仍出现 `frozen 1`。相邻采样间隔达到 200.758 秒，估计深睡仅 1 毫秒。提高进程回收优先级不足以保证它持续得到 CPU 时间。

## 使用与范围

1. 系统更新模块代码后重启，保留可在 LSPosed 停用模块的恢复手段。仅需系统框架作用域。
2. 开启不死鸟总开关，在列表启用目标应用的保活，再展开该应用并打开「禁止冻结」。无需开启 Persistent。界面显示已安装的适配入口，无法确认当前系统存在入口时不允许新开启。
3. 设置变更作用于后续自动冻结请求。若应用已经冻结，先正常打开一次。已经投递的系统消息仍可能执行。关闭选项后恢复系统自行决定，应用不一定立即冻结。
4. 留意后台耗电。功能不主动唤醒设备，不强制重启应用，也不修改强制停止、安装更新和卸载流程。Android 侧的显式强制冻结仍保留。

沿用现有按包名存储的规则，同包名的多个用户或分身没有独立开关。Hans 可能在 UID 层面决策，同 UID 的进程可能受同一策略影响。

## 实现与兼容

`KeepAliveConfig.preventFreeze` 缺省为 false。DataStore 保存未启用条目的偏好，系统侧仍由 `commitModuleConfig` 过滤。系统启动完成后注册一次，开关变化后更新只读包名集合。回调不查包管理器、不访问配置文件、不创建定时任务。新增只读命令 `queryFreezeSupport:` 沿用既有的模块 UID 校验。

### Android 缓存进程

[Android 缓存应用冻结机制](https://source.android.com/docs/core/perf/cached-apps-freezer)由系统决定何时暂停缓存进程。这里从 `ProcessRecord.info.packageName` 取实际包名，不用 PID 缓存或按包名前缀猜测。按当前系统实际提供的签名安装一个调度入口。

| 对照源码 | CachedAppOptimizer 中的方法 |
| --- | --- |
| [Android 11](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-11.0.0_r1/services/core/java/com/android/server/am/CachedAppOptimizer.java) | `freezeAppAsync(ProcessRecord)` |
| [Android 12](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-12.0.0_r1/services/core/java/com/android/server/am/CachedAppOptimizer.java) 至 13 | `freezeAppAsyncLSP(ProcessRecord)` |
| [Android 14](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-14.0.0_r1/services/core/java/com/android/server/am/CachedAppOptimizer.java) 至 [Android 17](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-17.0.0_r1/services/core/java/com/android/server/am/CachedAppOptimizer.java) | 优先 `freezeAppAsyncInternalLSP(ProcessRecord, long, boolean)`，最后一个参数为 true 时放行 |

### ColorOS Hans

已对照本机 Android 17 的 `oplus-services.jar`。以下是本版本的返回语义。不要对所有路径直接返回相同的布尔值，也不要把系统全局重要性接口改成固定结果。

| 入口 | 已选择且尚未冻结时的处理 |
| --- | --- |
| `HansAppStateMachine.isImportantForSM` | 走已有的重要应用分支，尽量避免后续进入冻结状态。 |
| `HansSceneManager.freezeForSceneCombo` | 返回该 ROM 的 `IMPORTANT`。 |
| `HansSceneManager.freezeForPreload` | 返回该 ROM 对重要应用使用的 `HOLD`。 |
| `HansSceneManager.freezeDirectlyForSceneCombo` | 已进入直接请求时使用 `FALSE`。本机的 `FrozenState.enter` 会回到运行态。`TRUE` 和 `HOLD` 会让调用方继续执行冻结后的动作。 |

不写 cgroup、不手工干预 Binder、不拦截全局网络或闹钟策略。Android 与 Hans 独立匹配。ROM 改动私有签名、独立原生服务、其他第三方冻结工具等情形可能不受这里的规则影响。

## 验收建议

- 日志筛选「Phoenix 禁止冻结」，先核对系统实际加载的版本及适配结果。显示 Android 并不代表同时支持 Hans。
- 选用不涉及重要任务的普通应用，分别在关闭和开启选项时观察相同的亮屏后台、熄屏和小窗场景。对照一款未勾选的应用，确认未改变其他应用的选择。
- 比较同一 PID 的 `/proc/<pid>/cgroup`、对应进程控制组 `cgroup.events`、进程运行时间与应用实际采样间隔。检查已冻结后重新打开、关闭单应用保活、关闭模块总开关及重新启用等情况。

## 本机验证

2026-12-19，用户签名并安装 0.3.4（19）后重启 ColorOS 17。系统日志在 16:10:35 记录 `Phoenix 禁止冻结已适配 2 项 [Android + ColorOS Hans]`。16:12:05 系统收到目标应用的保活和禁止冻结配置。全局 MaxAdj 为 −800，目标没有单独覆盖，也未启用 Persistent、Activity 或 Service 保活。16:12:32 重新打开应用后，进程的 `oom_score_adj` 为 −800，控制组为 `frozen 0`。这是入口注册和配置传递的证据。仅凭某个时刻的运行状态无法判定系统是否发出了冻结请求。

16:13:02 至 16:15:22，目标应用连续在后台记录 29 帧 Root 样本，帧间隔为 4.911～5.106 秒，未出现断采。随后应用回到前台。在此期间系统仍有其他 UID 的 Hans 状态变化。当前实现不为每次决策写日志，无法据此确认向这个 UID 发出了多少次冻结请求，长期效果仍需观察。
