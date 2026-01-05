package com.yura.lumina

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notifikasiHelper = NotifikasiHelper(context)

        when (intent.action) {
            "DAILY_SCHEDULE_NOTIFICATION" -> {
                notifikasiHelper.kirimNotifikasiHarian()
            }
            "EXAM_NOTIFICATION" -> {
                val title = intent.getStringExtra("title") ?: "Ujian"
                val message = intent.getStringExtra("message") ?: "Jadwal ujian mendatang"
                notifikasiHelper.kirimNotifikasiUjian(title, message)
            }
            "UKT_NOTIFICATION" -> {
                val amount = intent.getStringExtra("amount") ?: "Rp 0"
                val periode = intent.getStringExtra("periode") ?: "Periode"
                notifikasiHelper.kirimNotifikasiUkt(amount, periode)
            }
            // Handle boot completed untuk restart notifikasi
            Intent.ACTION_BOOT_COMPLETED -> {
                notifikasiHelper.aturSemuaNotifikasi()
            }
        }
    }
}