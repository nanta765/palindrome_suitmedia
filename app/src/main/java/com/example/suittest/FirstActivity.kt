package com.example.suittest

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.suittest.databinding.ActivityFirstBinding

class FirstActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val b = ActivityFirstBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnCheck.setOnClickListener {
            val text = b.etPalindrome.text.toString()
            if (text.isBlank()) {
                b.etPalindrome.error = "Isi kalimat dulu"
                return@setOnClickListener
            }
            AlertDialog.Builder(this)
                .setMessage(if (isPalindrome(text)) "isPalindrome" else "not palindrome")
                .setPositiveButton("OK", null)
                .show()
        }
        b.btnNext.setOnClickListener {
            val name = b.etName.text.toString().trim()
            if (name.isEmpty()) b.etName.error = "Isi nama dulu"
            else startActivity(Intent(this, SecondActivity::class.java).putExtra("name", name))
        }
    }

    private fun isPalindrome(text: String): Boolean {
        val clean = text.filter { it.isLetterOrDigit() }.lowercase()
        return clean.isNotEmpty() && clean == clean.reversed()
    }
}
