package com.h3110w0r1d.phoenix.hook

import android.content.pm.ApplicationInfo
import android.os.Build
import com.h3110w0r1d.phoenix.data.config.ModuleConfig
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import java.lang.reflect.Method

/** 在系统决定是否冻结时匹配包名，不轮询进程，不改动冻结后的内核或 Binder 状态。 */
internal object FreezeProtection {
    @Volatile
    private var protectedPackages: Set<String> = emptySet()

    @Volatile
    var support: String = ""
        private set

    fun update(config: ModuleConfig) {
        protectedPackages =
            if (config.moduleEnabled) {
                config.appKeepAliveConfigs.filterValues { it.enabled && it.preventFreeze }.keys.toSet()
            } else {
                emptySet()
            }
    }

    fun install(loader: ClassLoader) {
        val installed = mutableListOf<String>()
        try {
            installAndroid(loader)
            installed += "Android"
        } catch (e: Throwable) {
            XposedBridge.log("Phoenix 不能适配 Android 缓存冻结: $e")
        }

        try {
            val hans = XposedHelpers.findClassIfExists("com.android.server.hans.scene.HansSceneManager", loader)
            if (hans != null) {
                installHans(loader, hans)
                installed += "ColorOS Hans"
            }
        } catch (e: Throwable) {
            XposedBridge.log("Phoenix 不能完整适配 ColorOS Hans: $e")
        }
        support = installed.joinToString(" + ")
        XposedBridge.log("Phoenix 禁止冻结已适配 ${installed.size} 项 [$support]")
    }

    private fun installAndroid(loader: ClassLoader) {
        val optimizer = loader.loadClass("com.android.server.am.CachedAppOptimizer")
        val record = loader.loadClass("com.android.server.am.ProcessRecord")
        val info = XposedHelpers.findField(record, "info")
        check(info.type == ApplicationInfo::class.java)
        // Android 14 起，普通、立即和强制冻结共用内部入口。保留显式强制请求。
        val schedule =
            XposedHelpers.findMethodExactIfExists(
                optimizer,
                "freezeAppAsyncInternalLSP",
                record,
                Long::class.javaPrimitiveType,
                Boolean::class.javaPrimitiveType,
            ) ?: optimizer.getDeclaredMethod(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "freezeAppAsyncLSP" else "freezeAppAsync",
                record,
            )
        check(schedule.returnType == Void.TYPE)
        intercept(schedule, null) { param ->
            if (param.args.getOrNull(2) == true) return@intercept null
            (info.get(param.args[0]) as? ApplicationInfo)?.packageName
        }
    }

    private fun installHans(
        loader: ClassLoader,
        scene: Class<*>,
    ) {
        val pkg = loader.loadClass("com.android.server.hans.OplusHansPackage")
        val restriction = loader.loadClass("com.android.server.hans.OplusHansRestriction")
        val machine = loader.loadClass("com.android.server.hans.states.HansAppStateMachine")
        val result = loader.loadClass("com.android.server.hans.scene.HansSceneManager\$Freezing")
        val name = XposedHelpers.findField(pkg, "pkgName")
        val frozen = XposedHelpers.findField(pkg, "frozen")
        val current = XposedHelpers.findField(machine, "mHansPkg")
        check(name.type == String::class.java && frozen.type == Boolean::class.javaPrimitiveType && current.type == pkg)

        // 先核实整组签名和返回值，避免在不匹配的 ROM 上误用枚举或改变状态机。
        val important = machine.getDeclaredMethod("isImportantForSM", Boolean::class.javaPrimitiveType, String::class.java)
        val normal = scene.getDeclaredMethod("freezeForSceneCombo", pkg, restriction)
        val preload = scene.getDeclaredMethod("freezeForPreload", pkg)
        val direct = scene.getDeclaredMethod("freezeDirectlyForSceneCombo", pkg)
        check(important.returnType == Boolean::class.javaPrimitiveType)
        check(normal.returnType == result && preload.returnType == result && direct.returnType == result)
        val skipNormal = result.getField("IMPORTANT").get(null)
        val skipPreload = result.getField("HOLD").get(null)
        val skipDirect = result.getField("FALSE").get(null)

        fun pendingPackage(target: Any?): String? {
            if (target == null || frozen.getBoolean(target)) return null
            return name.get(target) as? String
        }

        // 仅影响冻结状态机。通用的 isImportantPkg 也参与网络、闹钟等判断，不能全局替换。
        intercept(important, true) { pendingPackage(current.get(it.thisObject)) }
        intercept(normal, skipNormal) { pendingPackage(it.args[0]) }
        intercept(preload, skipPreload) { pendingPackage(it.args[0]) }
        // 对已排队的直接冻结请求，FALSE 让 FrozenState 回到运行态。HOLD 会被当作已冻结。
        intercept(direct, skipDirect) { pendingPackage(it.args[0]) }
    }

    private fun intercept(
        method: Method,
        skipResult: Any?,
        packageOf: (XC_MethodHook.MethodHookParam) -> String?,
    ) {
        XposedBridge.hookMethod(
            method,
            object : XC_MethodHook() {
                @Volatile
                private var failed = false

                override fun beforeHookedMethod(param: MethodHookParam) {
                    val packages = protectedPackages
                    if (packages.isEmpty() || failed) return
                    try {
                        val name = packageOf(param) ?: return
                        if (name in packages) param.result = skipResult
                    } catch (e: Throwable) {
                        // 反射不兼容时只停用出错的入口，放行原调用，避免在系统进程重复刷日志。
                        failed = true
                        XposedBridge.log("Phoenix 已跳过 ${method.name}: $e")
                    }
                }
            },
        )
    }
}
