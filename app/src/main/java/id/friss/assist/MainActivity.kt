package id.friss.assist

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 24)
            setBackgroundColor(0xFFEAF4FF.toInt())
        }
        root.addView(TextView(this).apply {
            text = "ASISTEN FRISS\nSmart tools. One floating assistant."
            textSize = 25f; setTextColor(0xFF102A50.toInt()); setPadding(0, 0, 0, 22)
        })
        root.addView(TextView(this).apply {
            text = "FRISS SMART PANEL\nScan objek dari aplikasi mana pun lewat tombol mengambang."
            textSize = 18f; setTextColor(-1); setPadding(18, 20, 18, 20)
            setBackgroundColor(0xFF2584EF.toInt())
        })
        status = TextView(this).apply { textSize = 15f; setTextColor(0xFF16805C.toInt()); setPadding(0, 22, 0, 18) }
        root.addView(TextView(this).apply { text = "Persiapan akses"; textSize = 21f; setTextColor(0xFF102A50.toInt()); setPadding(0,20,0,8) })
        root.addView(status)
        root.addView(action("Izinkan overlay", "Agar panel FRISS tampil di atas aplikasi lain") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        })
        root.addView(action("Izinkan kontrol kecerahan", "Mengatur brightness dari panel") {
            startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName")))
        })
        root.addView(action("Aktifkan bot", "Tampilkan tombol robot ASISTEN FRISS") {
            if (Settings.canDrawOverlays(this)) startService(Intent(this, FloatingAssistantService::class.java))
            else startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        })
        root.addView(action("Matikan bot", "Hentikan tombol dan panel mengambang") {
            stopService(Intent(this, FloatingAssistantService::class.java))
        })
        root.addView(TextView(this).apply {
            text = "FRISS ASIST  •  Android 11+"; gravity = Gravity.CENTER
            setTextColor(0xFF78889A.toInt()); setPadding(0, 22, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() {
        super.onResume()
        val overlay = Settings.canDrawOverlays(this)
        val brightness = Settings.System.canWrite(this)
        status.text = "Izin overlay  •  " + if (overlay) "Aktif" else "Belum aktif" +
            "\nIzin ubah kecerahan  •  " + if (brightness) "Aktif" else "Belum aktif"
    }

    private fun action(label: String, detail: String, click: () -> Unit): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(16, 16, 16, 16)
            setBackgroundColor(-1)
            addView(TextView(this@MainActivity).apply { text = label; textSize = 18f; setTextColor(0xFF172B45.toInt()) })
            addView(TextView(this@MainActivity).apply { text = detail; textSize = 13f; setTextColor(0xFF78889A.toInt()) })
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 }
            setOnClickListener { click() }
        }
}
