package app.recentes

import android.content.Intent
import android.os.Build
import android.service.quicksettings.TileService
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
class RecentesTile : TileService() {
    override fun onClick() {
        super.onClick()
        sendBroadcast(Intent("app.recentes.ABRIR_PAINEL"))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Fecha painel de notificações se possível
        }
    }
}
