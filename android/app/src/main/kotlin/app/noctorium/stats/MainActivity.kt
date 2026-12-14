package app.noctorium.stats

import android.content.ComponentName
import android.content.pm.PackageManager
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

/** Nearly everything Noctorium Stats does is drawn and decided in Dart; this is the window it is drawn in, and the App icon switch. */
class MainActivity : FlutterActivity() {
    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, "noctorium/app-icon").setMethodCallHandler(::appIcon)
    }

    /** Settings' App icon (app_icon.dart): one launcher entry per icon, exactly one switched on. */
    private fun appIcon(call: MethodCall, result: MethodChannel.Result) {
        val classic = ComponentName(this, javaClass.name.replace("MainActivity", "IconClassic"))
        val new = ComponentName(this, javaClass.name.replace("MainActivity", "IconNew"))
        when (call.method) {
            "get" -> result.success(packageManager.getComponentEnabledSetting(classic) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED)
            "set" -> {
                val on = call.argument<Boolean>("classic") == true
                for ((name, enabled) in listOf(new to !on, classic to on)) {
                    packageManager.setComponentEnabledSetting(
                        name,
                        if (enabled) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP,
                    )
                }
                result.success(null)
            }
            else -> result.notImplemented()
        }
    }}
