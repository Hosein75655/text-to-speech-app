package com.example.ttsapp

import android.content.ContentValues
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.util.Locale

class MainScreenActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var inputField: EditText
    private var isTtsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        // طراحی صفحه اصلی با ترکیب رنگ زرد و قرمز
        val gradient = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.parseColor("#FFE082"), Color.parseColor("#C62828"))
        )

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = gradient
            setPadding(50, 50, 50, 50)
        }

        inputField = EditText(this).apply {
            hint = "متن خود را اینجا وارد کنید..."
            setHintTextColor(Color.DKGRAY)
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.parseColor("#FFFFFF"))
            setPadding(30, 30, 30, 30)
            gravity = Gravity.TOP or Gravity.START
            minLines = 5
        }

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            400
        ).apply {
            setMargins(0, 0, 0, 40)
        }
        inputField.layoutParams = params

        val generateButton = Button(this).apply {
            text = "دریافت فایل صوتی"
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#D32F2F"))
            setPadding(40, 20, 40, 20)
            setOnClickListener {
                val text = inputField.text.toString()
                if (text.isNotEmpty()) {
                    synthesizeSpeechToFile(text)
                } else {
                    Toast.makeText(this@MainScreenActivity, "لطفاً ابتدا متنی بنویسید", Toast.LENGTH_SHORT).show()
                }
            }
        }

        layout.addView(inputField)
        layout.addView(generateButton)
        setContentView(layout)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale("fa", "IR"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "زبان فارسی روی دستگاه شما پشتیبانی نمی‌شود یا نصب نیست", Toast.LENGTH_LONG).show()
            } else {
                isTtsReady = true
            }
        }
    }

    private fun synthesizeSpeechToFile(text: String) {
        if (!isTtsReady) {
            Toast.makeText(this, "موتور صوتی هنوز آماده نیست", Toast.LENGTH_SHORT).show()
            return
        }

        val fileName = "TTS_Audio_${System.currentTimeMillis()}.wav"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Audio.Media.MIME_TYPE, "audio/wav")
                put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC)
            }
            val uri: Uri? = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, contentValues)
            
            if (uri != null) {
                resolver.openFileDescriptor(uri, "w")?.use { pfd ->
                    val fileDescriptor = pfd.fileDescriptor
                    val bundle = Bundle()
                    tts.synthesizeToFile(text, bundle, fileDescriptor, fileName)
                }
                Toast.makeText(this, "فایل صوتی در پوشه Music ذخیره شد", Toast.LENGTH_LONG).show()
            }
        } else {
            val musicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
            val file = File(musicDir, fileName)
            val bundle = Bundle()
            tts.synthesizeToFile(text, bundle, file, fileName)
            Toast.makeText(this, "فایل صوتی در مسیر: ${file.absolutePath}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
