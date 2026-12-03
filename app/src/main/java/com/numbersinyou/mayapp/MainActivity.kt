package com.numbersinyou.mayapp

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import kotlin.random.Random

class MainActivity : Activity() {

    private lateinit var etNumber: EditText
    private lateinit var tvOtp: TextView
    private lateinit var tvLog: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etNumber = findViewById(R.id.etNumber)
        tvOtp    = findViewById(R.id.tvOtp)
        tvLog    = findViewById(R.id.tvLog)

        findViewById<Button>(R.id.btnGenerate).setOnClickListener {
            val n = genNumber()
            etNumber.setText(n)
            log("تم توليد: $n")
        }

        findViewById<Button>(R.id.btnCopy).setOnClickListener {
            val n = etNumber.text.toString().trim()
            if (n.isNotEmpty()) { copy(n); log("تم نسخ الرقم: $n") }
        }

        findViewById<Button>(R.id.btnCopyOtp).setOnClickListener {
            val c = tvOtp.text.toString()
            if (c != "— — —") { copy(c); log("تم نسخ الكود: $c") }
        }

        findViewById<Button>(R.id.btnWhatsApp).setOnClickListener {
            openUrl("https://wa.me/" + digits(etNumber.text.toString()))
        }

        findViewById<Button>(R.id.btnTelegram).setOnClickListener {
            openUrl("https://t.me/+" + digits(etNumber.text.toString()))
        }

        findViewById<Button>(R.id.btnPerm).setOnClickListener {
            askSmsPermission()
        }

        val code = intent?.getStringExtra("otp")
        if (!code.isNullOrEmpty()) {
            tvOtp.text = code
            log("وصلك كود من SMS: $code")
        }
    }

    private fun genNumber(): String {
        val ccs = listOf("+1","+44","+49","+33","+7","+62","+91","+20","+90","+34")
        val cc = ccs.random()
        val tail = (1..9).map { Random.nextInt(0,10) }.joinToString("")
        return cc + tail
    }

    private fun digits(s: String) = s.filter { it.isDigit() }

    private fun copy(text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("x", text))
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            log("فتح: $url")
        } catch (e: Exception) {
            log("فشل الفتح: ${e.message}")
        }
    }

    private fun log(s: String) {
        tvLog.text = "› $s"
    }

    private fun askSmsPermission() {
        if (checkSelfPermission(Manifest.permission.RECEIVE_SMS)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECEIVE_SMS), 101)
        } else {
            log("صلاحية SMS مفعّلة بالفعل ✓")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                log("تم تفعيل قراءة SMS ✓")
            else
                log("تم رفض الصلاحية ✗")
        }
    }
}