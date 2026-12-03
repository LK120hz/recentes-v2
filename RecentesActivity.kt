package app.recentes

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class RecentesActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sendBroadcast(Intent("app.recentes.ABRIR_PAINEL"))
        finish()
    }
}
