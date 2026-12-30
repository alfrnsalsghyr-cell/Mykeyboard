package com.my.keyboard

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MyKeyboardService : InputMethodService() {

    private val dictionary = linkedMapOf(
        "ثانوي" to "Secondary - سكندري",
        "ثانوية" to "Secondary - سكندري",
        "دقيق" to "Flour - فلاور",
        "أرز" to "Rice - رايس",
        "ارز" to "Rice - رايس",
        "زيت" to "Oil - أويل",
        "مدرسة" to "School - سكول",
        "كتاب" to "Book - بوك",
        "ماء" to "Water - ووتر",
        "بيت" to "House - هاوس",
        "سيارة" to "Car - كار"
    )

    private var arabic = true
    private lateinit var root: LinearLayout
    private lateinit var suggestion: TextView
    private var foundEnglish = ""

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(8, 8, 8, 8)
        }
        buildKeyboard()
        return root
    }

    private fun buildKeyboard() {
        root.removeAllViews()
        suggestion = TextView(this).apply {
            text = ""
            setTextColor(Color.RED)
            textSize = 20f
            gravity = Gravity.CENTER
            setPadding(10, 18, 10, 18)
            setOnClickListener { replaceWithEnglish() }
        }
        root.addView(suggestion)
        addRow(listOf("1","2","3","4","5","6","7","8","9","0"))
        if (arabic) {
            addRow(listOf("ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج"))
            addRow(listOf("ش","س","ي","ب","ل","ا","ت","ن","م","ك"))
            addRow(listOf("ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ","د"))
        } else {
            addRow(listOf("q","w","e","r","t","y","u","i","o","p"))
            addRow(listOf("a","s","d","f","g","h","j","k","l"))
            addRow(listOf("z","x","c","v","b","n","m"))
        }
        val bottom = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bottom.addView(key(if (arabic) "EN" else "عربي", 1.5f) {
            arabic = !arabic; buildKeyboard()
        })
        bottom.addView(key("◀", 1f) { move(KeyEvent.KEYCODE_DPAD_LEFT) })
        bottom.addView(key("مسافة", 4f) { commit(" ") })
        bottom.addView(key("▶", 1f) { move(KeyEvent.KEYCODE_DPAD_RIGHT) })
        bottom.addView(key("⌫", 1.5f) { delete() })
        bottom.addView(key("⏎", 1.5f) { commit("\n") })
        root.addView(bottom)
        updateSuggestion()
    }

    private fun addRow(letters: List<String>) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (letter in letters) {
            row.addView(key(letter, 1f) { commit(letter) })
        }
        root.addView(row)
    }

    private fun key(label: String, weight: Float, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#333333"))
            layoutParams = LinearLayout.LayoutParams(0, 130, weight).apply {
                setMargins(3, 3, 3, 3)
            }
            setOnClickListener { action() }
        }
    }

    private fun commit(text: String) {
        currentInputConnection?.commitText(text, 1)
        updateSuggestion()
    }

    private fun delete() {
        currentInputConnection?.deleteSurroundingText(1, 0)
        updateSuggestion()
    }

    private fun move(code: Int) {
        currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }

    private fun currentWord(): String {
        val before = currentInputConnection?.getTextBeforeCursor(50, 0)?.toString() ?: ""
        return before.split(" ", "\n").lastOrNull() ?: ""
    }

    private fun updateSuggestion() {
        if (!::suggestion.isInitialized) return
        val word = currentWord()
        foundEnglish = ""
        if (word.length >= 2) {
            for ((ar, en) in dictionary) {
                if (ar.startsWith(word) || word.startsWith(ar)) {
                    foundEnglish = en; break
                }
            }
        }
        suggestion.text = foundEnglish
    }

    private fun replaceWithEnglish() {
        if (foundEnglish.isEmpty()) return
        val word = currentWord()
        val englishOnly = foundEnglish.substringBefore(" -")
        currentInputConnection?.deleteSurroundingText(word.length, 0)
        currentInputConnection?.commitText("$englishOnly ", 1)
        updateSuggestion()
    }
}
