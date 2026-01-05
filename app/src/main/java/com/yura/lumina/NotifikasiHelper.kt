package com.yura.lumina

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.*

class NotifikasiHelper(private val context: Context) {

    companion object {
        private const val CHANNEL_ID = "lumina_notification_channel"
        private const val CHANNEL_NAME = "Lumina Notifications"

        // Request codes untuk pending intent
        private const val REQUEST_CODE_DAILY = 1001
        private const val REQUEST_CODE_UTS_UAS = 1002
        private const val REQUEST_CODE_UKT = 1003
    }

    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for Lumina App"
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    // ================= FUNGSI UNTUK CEK PERMISSION =================
    private fun cekPermissionExactAlarm(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.canScheduleExactAlarms()
        } else {
            true // Untuk Android < 12, selalu return true
        }
    }

    private fun cekPermissionNotifikasi(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Untuk Android < 13, notifikasi tidak perlu permission eksplisit
        }
    }

    // ================= NOTIFIKASI JADWAL PAGI =================
    fun scheduleDailyNotification() {
        try {
            // Cek permission dulu
            if (!cekPermissionExactAlarm()) {
                Toast.makeText(context, "Izin alarm eksak diperlukan untuk notifikasi harian", Toast.LENGTH_SHORT).show()
                return
            }

            if (!cekPermissionNotifikasi()) {
                Toast.makeText(context, "Izin notifikasi diperlukan", Toast.LENGTH_SHORT).show()
                return
            }

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                action = "DAILY_SCHEDULE_NOTIFICATION"
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_DAILY,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Set alarm untuk jam 6 pagi setiap hari
            val calendar = Calendar.getInstance().apply {
                timeInMillis = System.currentTimeMillis()
                set(Calendar.HOUR_OF_DAY, 6)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)

                // Jika sudah lewat jam 6 hari ini, set untuk besok
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            // Gunakan AlarmManager untuk schedule berulang
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }

            Toast.makeText(context, "Notifikasi harian diaktifkan (06:00)", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(context, "Izin ditolak: ${e.message}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // ================= NOTIFIKASI UTS/UAS =================
    fun scheduleUtsUasNotification(examDate: Date, title: String, message: String) {
        try {
            // Cek permission dulu
            if (!cekPermissionExactAlarm()) {
                return
            }

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                action = "EXAM_NOTIFICATION"
                putExtra("title", title)
                putExtra("message", message)
                putExtra("type", "exam")
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_UTS_UAS,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    examDate.time,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    examDate.time,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Handle security exception
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ================= NOTIFIKASI PEMBAYARAN UKT =================
    fun scheduleUktNotification(dueDate: Date, amount: String, periode: String) {
        try {
            // Cek permission dulu
            if (!cekPermissionExactAlarm()) {
                return
            }

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                action = "UKT_NOTIFICATION"
                putExtra("amount", amount)
                putExtra("periode", periode)
                putExtra("type", "ukt")
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_UKT,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Notifikasi 3 hari sebelum jatuh tempo
            val calendar = Calendar.getInstance().apply {
                time = dueDate
                add(Calendar.DAY_OF_YEAR, -3)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.time.time,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.time.time,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            // Handle security exception
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ================= FUNGSI UNTUK MENGIRIM NOTIFIKASI =================
    fun kirimNotifikasiHarian() {
        try {
            // Cek permission notifikasi
            if (!cekPermissionNotifikasi()) {
                return
            }

            val intent = Intent(context, JadwalActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                REQUEST_CODE_DAILY,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_schedule)
                .setContentTitle("Jadwal Kuliah Hari Ini")
                .setContentText("Lihat jadwal kuliah Anda hari ini")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            with(NotificationManagerCompat.from(context)) {
                notify(REQUEST_CODE_DAILY, notification)
            }
        } catch (e: SecurityException) {
            Toast.makeText(context, "Izin notifikasi diperlukan", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun kirimNotifikasiUjian(title: String, message: String) {
        try {
            // Cek permission notifikasi
            if (!cekPermissionNotifikasi()) {
                return
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                REQUEST_CODE_UTS_UAS,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_exam)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            with(NotificationManagerCompat.from(context)) {
                notify(REQUEST_CODE_UTS_UAS, notification)
            }
        } catch (e: SecurityException) {
            // Handle security exception
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun kirimNotifikasiUkt(amount: String, periode: String) {
        try {
            // Cek permission notifikasi
            if (!cekPermissionNotifikasi()) {
                return
            }

            val intent = Intent(context, UktActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                REQUEST_CODE_UKT,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_payment)
                .setContentTitle("Pengingat Pembayaran UKT")
                .setContentText("UKT $periode sebesar $amount jatuh tempo dalam 3 hari")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            with(NotificationManagerCompat.from(context)) {
                notify(REQUEST_CODE_UKT, notification)
            }
        } catch (e: SecurityException) {
            // Handle security exception
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ================= FUNGSI UNTUK MENGIRIM NOTIFIKASI UMUM =================
    fun kirimNotifikasi(title: String, message: String) {
        try {
            // Cek permission notifikasi
            if (!cekPermissionNotifikasi()) {
                return
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Gunakan ID unik untuk setiap notifikasi umum
            val notificationId = System.currentTimeMillis().toInt()

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            with(NotificationManagerCompat.from(context)) {
                notify(notificationId, notification)
            }
        } catch (e: SecurityException) {
            // Handle security exception
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ================= FUNGSI UNTUK MENGATUR SEMUA NOTIFIKASI =================
    fun aturSemuaNotifikasi() {
        try {
            // Cek semua permission terlebih dahulu
            if (!cekPermissionExactAlarm() || !cekPermissionNotifikasi()) {
                Toast.makeText(context, "Izin diperlukan untuk mengatur notifikasi", Toast.LENGTH_SHORT).show()
                return
            }

            aturNotifikasiHarian()
            aturNotifikasiUjian()
            aturNotifikasiUkt()
            Toast.makeText(context, "Semua notifikasi diatur", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal mengatur notifikasi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun aturNotifikasiHarian() {
        try {
            scheduleDailyNotification()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun aturNotifikasiUjian() {
        try {
            // Data UTS untuk 2025
            val utsList = listOf(
                UjianData("Pemrograman Mobile", Calendar.JANUARY, 15, 8, 0),
                UjianData("Big Data Analytics", Calendar.JANUARY, 16, 8, 0),
                UjianData("Machine Learning", Calendar.JANUARY, 17, 8, 0)
            )

            // Data UAS untuk 2025
            val uasList = listOf(
                UjianData("Pemrograman Mobile", Calendar.JANUARY, 25, 8, 0),
                UjianData("Big Data Analytics", Calendar.JANUARY, 26, 8, 0),
                UjianData("Machine Learning", Calendar.JANUARY, 27, 8, 0)
            )

            // Schedule notifikasi UTS (1 hari sebelum)
            utsList.forEach { ujian ->
                val tanggalUjian = Calendar.getInstance().apply {
                    set(2025, ujian.bulan, ujian.hari, ujian.jam, ujian.menit)
                    add(Calendar.DAY_OF_YEAR, -1)
                }.time

                scheduleUtsUasNotification(
                    tanggalUjian,
                    "UTS ${ujian.mataKuliah}",
                    "Ujian besok pukul ${ujian.jam}:${ujian.menit.toString().padStart(2, '0')}"
                )
            }

            // Schedule notifikasi UAS (1 hari sebelum)
            uasList.forEach { ujian ->
                val tanggalUjian = Calendar.getInstance().apply {
                    set(2025, ujian.bulan, ujian.hari, ujian.jam, ujian.menit)
                    add(Calendar.DAY_OF_YEAR, -1)
                }.time

                scheduleUtsUasNotification(
                    tanggalUjian,
                    "UAS ${ujian.mataKuliah}",
                    "Ujian besok pukul ${ujian.jam}:${ujian.menit.toString().padStart(2, '0')}"
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun aturNotifikasiUkt() {
        try {
            // Data UKT untuk tahun ajaran 2024/2025
            val uktList = listOf(
                UktData("2024/2025 Semester 5", "Rp 5.000.000", Calendar.DECEMBER, 31),
                UktData("2024/2025 Semester 6", "Rp 5.000.000", Calendar.JUNE, 30, 2025)
            )

            uktList.forEach { ukt ->
                val tanggalJatuhTempo = Calendar.getInstance().apply {
                    set(ukt.tahun, ukt.bulan, ukt.hari, 0, 0)
                }.time

                scheduleUktNotification(
                    tanggalJatuhTempo,
                    ukt.jumlah,
                    ukt.periode
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    data class UjianData(
        val mataKuliah: String,
        val bulan: Int,
        val hari: Int,
        val jam: Int,
        val menit: Int
    )

    data class UktData(
        val periode: String,
        val jumlah: String,
        val bulan: Int,
        val hari: Int,
        val tahun: Int = 2024
    )
}