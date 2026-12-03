package com.numbersinyou.mayapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.util.regex.Pattern

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val bundle = intent.extras ?: return
        val msgs = bundle.get("pdus") as? Array<*> ?: return

        for (pdu in msgs) {
            val sms = android.telephony.SmsMessage.createFromPdu(pdu as ByteArray)
            val body = sms?.messageBody ?: continue

            val code = extractOtp(body)
            if (code != null) {
                val i = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra("otp", code)
                }
                context.startActivity(i)
                return
            }
        }
    }

    private fun extractOtp(text: String): String? {
        val patterns = listOf(
            Pattern.compile("\\b(\\d{4,8})\\b"),
            Pattern.compile("(?i)code[:\\s]+(\\d{3,8})"),
            Pattern.compile("(?i)رمز[:\\s]+(\\d{3,8})")
        )
        for (p in patterns) {
            val m = p.matcher(text)
            if (m.find()) return m.group(1)
        }
        return null
    }
}