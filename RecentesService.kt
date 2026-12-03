package app.recentes

import android.accessibilityservice.AccessibilityButtonController
import android.accessibilityservice.AccessibilityService
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class RecentesService : AccessibilityService() {

    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "app.recentes.ABRIR_PAINEL") {
                mostrarPainelRecentes()
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val filter = IntentFilter("app.recentes.ABRIR_PAINEL")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            accessibilityButtonController?.registerAccessibilityButtonCallback(
                object : AccessibilityButtonController.AccessibilityButtonCallback() {
                    override fun onClicked(controller: AccessibilityButtonController) {
                        mostrarPainelRecentes()
                    }
                }
            )
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(receiver)
        } catch (_: Exception) {}
        removerJanela()
    }

    fun mostrarPainelRecentes() {
        if (floatingView != null) {
            removerJanela()
            return
        }

        val inflater = LayoutInflater.from(this)
        floatingView = inflater.inflate(R.layout.dialog_recentes, null)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.CENTER

        floatingView?.findViewById<FrameLayout>(R.id.rootOverlay)?.setOnClickListener {
            removerJanela()
        }

        floatingView?.findViewById<Button>(R.id.btnFechar)?.setOnClickListener {
            removerJanela()
        }

        carregarAppsRecentes()
        windowManager.addView(floatingView, params)
    }

    private fun carregarAppsRecentes() {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningProcesses = activityManager.runningAppProcesses

        val activePackageNames = mutableSetOf<String>()
        if (runningProcesses != null) {
            for (processInfo in runningProcesses) {
                val pkgs = processInfo.pkgList
                if (pkgs != null) {
                    for (pkg in pkgs) {
                        if (pkg != packageName && packageManager.getLaunchIntentForPackage(pkg) != null) {
                            activePackageNames.add(pkg)
                        }
                    }
                }
            }
        }

        val container = floatingView?.findViewById<LinearLayout>(R.id.containerApps)
        container?.removeAllViews()

        if (activePackageNames.isEmpty()) {
            val vazio = TextView(this).apply {
                text = "Nenhum aplicativo ativo na RAM no momento."
                setTextColor(Color.LTGRAY)
                setPadding(24, 48, 24, 48)
            }
            container?.addView(vazio)
            return
        }

        for (pkg in activePackageNames.take(8)) {
            try {
                val appInfo = packageManager.getApplicationInfo(pkg, 0)
                val appName = packageManager.getApplicationLabel(appInfo).toString()
                val appIcon = packageManager.getApplicationIcon(appInfo)

                val cardBg = GradientDrawable().apply {
                    setColor(Color.parseColor("#2C2C2C"))
                    cornerRadius = 28f
                    setStroke(2, Color.parseColor("#444444"))
                }

                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    background = cardBg
                    setPadding(28, 36, 28, 36)
                    layoutParams = LinearLayout.LayoutParams(260, 340).apply {
                        marginEnd = 20
                    }
                    setOnClickListener {
                        val launchIntent = packageManager.getLaunchIntentForPackage(pkg)
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(launchIntent)
                            removerJanela()
                        }
                    }
                }

                val iconView = ImageView(this).apply {
                    setImageDrawable(appIcon)
                    layoutParams = LinearLayout.LayoutParams(120, 120).apply {
                        bottomMargin = 24
                    }
                }

                val textView = TextView(this).apply {
                    text = appName
                    textSize = 14f
                    maxLines = 2
                    gravity = Gravity.CENTER
                    setTextColor(Color.WHITE)
                }

                card.addView(iconView)
                card.addView(textView)
                container?.addView(card)
            } catch (_: Exception) {}
        }
    }

    private fun removerJanela() {
        if (floatingView != null) {
            try {
                windowManager.removeView(floatingView)
            } catch (_: Exception) {}
            floatingView = null
        }
    }
}
