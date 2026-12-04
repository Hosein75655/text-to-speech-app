package com.example.ttsapp

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // طراحی پس‌زمینه ترکیبی زرد و قرمز به صورت گرادینت خلاقانه
        val gradient = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(Color.parseColor("#FFC107"), Color.parseColor("#D32F2F"))
        )

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = gradient
            setPadding(40, 40, 40, 40)
        }

        val title = TextView(this).apply {
            text = "مبدل هوشمند متن به صوت"
            textSize = 24f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 60)
        }

        val loginButton = Button(this).apply {
            text = "ورود به برنامه"
            textSize = 18f
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#FFE082"))
            setPadding(40, 20, 40, 20)
            setOnClickListener {
                val intent = Intent(this@MainActivity, MainScreenActivity::class.java)
                startActivity(intent)
            }
        }

        layout.addView(title)
        layout.addView(loginButton)
        setContentView(layout)
    }
}
