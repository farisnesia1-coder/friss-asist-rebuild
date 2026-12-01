package id.friss.assist

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Temporary rebuild shell.
 * Original floating services and Lens/OCR flow will be restored from APK evidence;
 * this screen intentionally does not pretend those systems are implemented yet.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.rgb(235, 245, 255))
        }
        root.addView(TextView(this).apply {
            text = "ASISTEN FRISS"
            textSize = 28f
            setTextColor(Color.rgb(15, 75, 190))
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Rebuild baseline — fitur asli sedang dipulihkan dari APK."
            textSize = 15f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 0)
        })
        setContentView(root)
    }
}
