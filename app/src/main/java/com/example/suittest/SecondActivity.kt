package com.example.suittest

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.suittest.databinding.ActivitySecondBinding

class SecondActivity : AppCompatActivity() {
    private lateinit var b: ActivitySecondBinding

    private val chooseUser = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        it.data?.getStringExtra("selected")?.let { name -> b.tvSelected.text = name }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.toolbar.tvTitle.text = "Second Screen"
        b.toolbar.btnBack.setOnClickListener { finish() }
        b.tvName.text = intent.getStringExtra("name")
        savedInstanceState?.getString("selected")?.let { b.tvSelected.text = it }
        b.btnChoose.setOnClickListener { chooseUser.launch(Intent(this, ThirdActivity::class.java)) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("selected", b.tvSelected.text.toString())
    }
}
