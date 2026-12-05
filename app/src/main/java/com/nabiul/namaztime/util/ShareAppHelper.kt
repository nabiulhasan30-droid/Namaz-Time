package com.nabiul.namaztime.util

import android.content.Context
import android.content.Intent

object ShareAppHelper {
    const val APP_DOWNLOAD_URL =
        "https://github.com/nabiulhasan30-droid/Namaz-Time-Releases/releases/latest"

    fun shareApp(context: Context) {
        try {
            val shareText = buildString {
                append("🕌 *নামাজের সময় (Namaz Time)* — কলকাতা ও পশ্চিমবঙ্গের প্রামাণ্য ওয়াক্তভিত্তিক অফলাইন ইসলামিক অ্যাপ!\n\n")
                append("✅ ৩৬৫ দিনের নির্ভুল নামাজের সময়সূচী\n")
                append("✅ কুরআন, হাদিস ও প্রতিদিনের দ্বীনি শিক্ষা\n")
                append("✅ কিবলা কম্পাস ও ডিজিটাল তসবিহ\n\n")
                append("📥 অ্যাপ ডাউনলোড লিংক:\n")
                append(APP_DOWNLOAD_URL)
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "নামাজের সময় (Namaz Time) - ডাউনলোড লিংক")
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(intent, "অ্যাপটি শেয়ার করুন"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
