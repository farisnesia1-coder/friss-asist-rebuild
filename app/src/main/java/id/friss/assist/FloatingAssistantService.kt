package id.friss.assist

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.provider.Settings
import android.view.*
import android.widget.*

class FloatingAssistantService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private lateinit var params: WindowManager.LayoutParams
    private val overlayType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
    private val blue = Color.rgb(24, 105, 224)

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        params = WindowManager.LayoutParams(dp(60), dp(60), overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(18); y = dp(220)
        }
        bubble = TextView(this).apply {
            text = "F"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(blue)
                shape = GradientDrawable.OVAL
                setStroke(dp(2), Color.WHITE)
            }
            elevation = dp(8).toFloat()
            setOnClickListener { togglePanel() }
            setOnTouchListener(DragTouch())
        }
        wm.addView(bubble, params)
    }

    private fun togglePanel() {
        if (panel != null) { wm.removeView(panel); panel = null; return }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), 0xFFDCE8F7.toInt())
            }
            elevation = dp(12).toFloat()
        }
        box.addView(TextView(this).apply {
            text = "FRISS ASIST"
            textSize = 20f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextColor(blue)
            setPadding(0, 0, 0, dp(10))
        })
        addSlider(box, "Ukuran tombol panel", 36, 100, 60) { value ->
            params.width = dp(value); params.height = dp(value)
            bubble?.let { wm.updateViewLayout(it, params) }
        }
        addSlider(box, "Opacity logo", 10, 100, 100) { value -> bubble?.alpha = value / 100f }
        addSlider(box, "Kecerahan layar", 1, 100, 35) { value ->
            if (Settings.System.canWrite(this)) try {
                Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, (value * 2.55f).toInt())
            } catch (_: Exception) { }
            else Toast.makeText(this, "Izinkan akses kecerahan dari aplikasi", Toast.LENGTH_SHORT).show()
        }
        addButton(box, "Text Scanner / OCR") {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("open_ocr", true)
            }
            startActivity(intent)
        }
        addButton(box, "Catatan") {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            startActivity(intent)
        }
        addButton(box, "Google Lens") { openLens() }
        addButton(box, "Sembunyikan panel") { wm.removeView(panel); panel = null }
        addButton(box, "Matikan panel") { stopSelf() }

        val panelParams = WindowManager.LayoutParams(dp(330), WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.CENTER
        }
        panel = box
        wm.addView(box, panelParams)
    }

    private fun openLens() {
        val launch = packageManager.getLaunchIntentForPackage("com.google.ar.lens")
            ?: packageManager.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
        } else Toast.makeText(this, "Google Lens belum terpasang", Toast.LENGTH_SHORT).show()
    }

    private fun addSlider(root: LinearLayout, label: String, min: Int, max: Int, initial: Int, change: (Int) -> Unit) {
        root.addView(TextView(this).apply {
            text = label; textSize = 13f; setTextColor(0xFF26384D.toInt())
        })
        root.addView(SeekBar(this).apply {
            this.max = max - min
            progress = initial - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seek: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) change(progress + min)
                }
                override fun onStartTrackingTouch(seek: SeekBar?) {}
                override fun onStopTrackingTouch(seek: SeekBar?) {}
            })
        })
    }

    private fun addButton(root: LinearLayout, label: String, action: () -> Unit) {
        root.addView(Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(blue)
            setOnClickListener { action() }
        })
    }

    private inner class DragTouch : View.OnTouchListener {
        private var sx = 0f; private var sy = 0f; private var ox = 0; private var oy = 0
        override fun onTouch(view: View, event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    sx = event.rawX; sy = event.rawY; ox = params.x; oy = params.y
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = ox + (event.rawX - sx).toInt()
                    params.y = oy + (event.rawY - sy).toInt()
                    wm.updateViewLayout(view, params)
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    if (kotlin.math.abs(event.rawX - sx) < 8 && kotlin.math.abs(event.rawY - sy) < 8) view.performClick()
                    return true
                }
            }
            return false
        }
    }

    override fun onDestroy() {
        bubble?.let { if (it.isAttachedToWindow) wm.removeView(it) }
        panel?.let { if (it.isAttachedToWindow) wm.removeView(it) }
        bubble = null; panel = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
