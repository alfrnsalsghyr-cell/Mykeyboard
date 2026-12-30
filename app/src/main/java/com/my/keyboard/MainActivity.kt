package com.my.keyboard
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.view.inputmethod.InputMethodManager
import android.content.Context

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val btn1 = Button(this).apply {
            text = "1- فعّل الكيبورد"
            setOnClickListener { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }
        val btn2 = Button(this).apply {
            text = "2- اختر كيبوردي"
            setOnClickListener {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
        }
        layout.addView(btn1); layout.addView(btn2)
        setContentView(layout)
    }
}
