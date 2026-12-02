package id.friss.assist

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MainActivity : Activity() {
    private val blue = Color.rgb(24, 105, 224)
    private val ink = Color.rgb(19, 38, 66)
    private val muted = Color.rgb(111, 130, 154)
    private val paper = Color.rgb(245, 249, 255)
    private lateinit var status: TextView
    private lateinit var resultBox: TextView
    private val pickerCode = 741
    private val prefs by lazy { getSharedPreferences("friss_asist", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        if (intent.getBooleanExtra("open_ocr", false)) pickImage()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(26), dp(20), dp(26))
            setBackgroundColor(paper)
        }
        val scroll = ScrollView(this).apply { isFillViewport = true }
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)

        content.addView(TextView(this).apply {
            text = "FRISS ASIST"
            textSize = 28f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(ink)
        })
        content.addView(TextView(this).apply {
            text = "Your smart floating assistant"
            textSize = 14f
            setTextColor(muted)
            setPadding(0, dp(3), 0, dp(20))
        })

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = rounded(blue, 22)
        }
        hero.addView(TextView(this).apply {
            text = "FRISS SMART PANEL"
            textSize = 12f
            letterSpacing = .12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        hero.addView(TextView(this).apply {
            text = "Akses tools penting dari layar mana pun."
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(0, dp(9), 0, dp(16))
        })
        hero.addView(Button(this).apply {
            text = "AKTIFKAN FLOATING PANEL"
            setTextColor(blue)
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startService(Intent(this@MainActivity, FloatingAssistantService::class.java))
                    Toast.makeText(this@MainActivity, "FRISS ASIST aktif", Toast.LENGTH_SHORT).show()
                } else {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                }
            }
        })
        content.addView(hero)

        content.addView(sectionTitle("TOOLS"))
        val tools = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        tools.addView(toolRow("Text Scanner", "Ambil teks dari gambar dengan OCR") { pickImage() })
        tools.addView(toolRow("Catatan", "Simpan catatan secara lokal di perangkat") { openNotes() })
        tools.addView(toolRow("Google Lens", "Buka pencarian visual Google") { openLens() })
        content.addView(tools)

        content.addView(sectionTitle("AKSES PERANGKAT"))
        status = TextView(this).apply {
            textSize = 13f
            setTextColor(ink)
            setPadding(dp(15), dp(14), dp(15), dp(14))
            background = rounded(Color.WHITE, 16)
        }
        content.addView(status)
        content.addView(toolRow("Izin floating window", "Izinkan FRISS tampil di atas aplikasi lain") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        })
        content.addView(toolRow("Izin kecerahan", "Atur brightness dari quick panel") {
            startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:$packageName")))
        })
        content.addView(toolRow("Matikan floating panel", "Hentikan layanan tombol mengambang") {
            stopService(Intent(this, FloatingAssistantService::class.java))
            Toast.makeText(this, "Panel dihentikan", Toast.LENGTH_SHORT).show()
        })

        content.addView(sectionTitle("HASIL TEXT SCANNER"))
        resultBox = TextView(this).apply {
            text = "Hasil OCR akan muncul di sini."
            textSize = 14f
            setTextColor(muted)
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = rounded(Color.WHITE, 16)
            minHeight = dp(90)
        }
        content.addView(resultBox)
        content.addView(Button(this).apply {
            text = "SALIN HASIL OCR"
            setOnClickListener {
                val text = resultBox.text.toString()
                if (text.isNotBlank() && text != "Hasil OCR akan muncul di sini.") {
                    val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("FRISS OCR", text))
                    Toast.makeText(this@MainActivity, "Teks disalin", Toast.LENGTH_SHORT).show()
                }
            }
        })
        content.addView(TextView(this).apply {
            text = "FRISS ASIST • Rebuild 0.2"
            gravity = Gravity.CENTER
            setTextColor(muted)
            textSize = 12f
            setPadding(0, dp(24), 0, 0)
        })
        root.addView(scroll)
        setContentView(root)
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    private fun refreshStatus() {
        status.text = "Overlay  •  " + if (Settings.canDrawOverlays(this)) "Aktif" else "Belum diizinkan" +
            "\nUbah kecerahan  •  " + if (Settings.System.canWrite(this)) "Aktif" else "Belum diizinkan"
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" }
        startActivityForResult(Intent.createChooser(intent, "Pilih gambar untuk dipindai"), pickerCode)
    }

    @Deprecated("Legacy picker callback for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != pickerCode || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        resultBox.text = "Memindai teks..."
        try {
            val bitmap = contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            if (bitmap == null) {
                resultBox.text = "Gambar tidak dapat dibaca."
                return
            }
            runOcr(bitmap)
        } catch (e: Exception) {
            resultBox.text = "Gagal membuka gambar: ${e.localizedMessage}"
        }
    }

    private fun runOcr(bitmap: Bitmap) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { result ->
                resultBox.text = result.text.ifBlank { "Tidak ada teks yang terdeteksi." }
                recognizer.close()
            }
            .addOnFailureListener { error ->
                resultBox.text = "OCR gagal: ${error.localizedMessage}"
                recognizer.close()
            }
    }

    private fun openNotes() {
        val editor = EditText(this).apply {
            setText(prefs.getString("notes", ""))
            hint = "Tulis catatan..."
            minLines = 5
            gravity = Gravity.TOP
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        AlertDialog.Builder(this)
            .setTitle("Catatan FRISS")
            .setView(editor)
            .setPositiveButton("Simpan") { _, _ ->
                prefs.edit().putString("notes", editor.text.toString()).apply()
                Toast.makeText(this, "Catatan tersimpan di perangkat", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun openLens() {
        val launch = packageManager.getLaunchIntentForPackage("com.google.ar.lens")
            ?: packageManager.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
        } else Toast.makeText(this, "Google Lens tidak ditemukan", Toast.LENGTH_SHORT).show()
    }

    private fun sectionTitle(label: String) = TextView(this).apply {
        text = label
        textSize = 12f
        letterSpacing = .1f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(muted)
        setPadding(dp(2), dp(22), 0, dp(9))
    }

    private fun toolRow(title: String, subtitle: String, action: () -> Unit) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(15), dp(14), dp(15), dp(14))
        background = rounded(Color.WHITE, 15)
        addView(TextView(this@MainActivity).apply {
            text = title; textSize = 16f; typeface = Typeface.DEFAULT_BOLD; setTextColor(ink)
        })
        addView(TextView(this@MainActivity).apply {
            text = subtitle; textSize = 12f; setTextColor(muted); setPadding(0, dp(3), 0, 0)
        })
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
        setOnClickListener { action() }
    }

    private fun rounded(color: Int, radius: Int) = android.graphics.drawable.GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
