private fun carregarAppsRecentes() {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val runningProcesses = activityManager.runningAppProcesses

        val activePackageNames = mutableSetOf<String>()
        if (runningProcesses != null) {
            for (processInfo in runningProcesses) {
                // Adiciona os pacotes ativos na RAM (excluindo processos do próprio app)
                if (processInfo.pkgList != null) {
                    for (pkg in processInfo.pkgList) {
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
