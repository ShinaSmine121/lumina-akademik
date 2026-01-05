package com.yura.lumina

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var notifikasiHelper: NotifikasiHelper
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var btnMenu: ImageView

    // UI Components
    private lateinit var tvGreeting: TextView
    private lateinit var tvWelcome: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var tvIpk: TextView
    private lateinit var tvSks: TextView
    private lateinit var tvTodaySchedule: TextView
    private lateinit var tvUktStatus: TextView
    private lateinit var tvKrsStatus: TextView

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(this, "Izin Notifikasi Diberikan!", Toast.LENGTH_SHORT).show()
                // Setelah izin diberikan, atur semua notifikasi
                aturSemuaNotifikasi()
            } else {
                Toast.makeText(this, "Izin Ditolak, notifikasi tidak akan muncul", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inisialisasi Komponen UI
        initComponents()

        // 2. Setup Notifikasi
        setupNotifikasi()

        // 3. Update Data Dashboard
        updateDashboardData()

        // 4. Setup Navigation
        setupNavigation()
    }

    private fun initComponents() {
        // Inisialisasi drawer dan navigation
        drawerLayout = findViewById(R.id.drawerLayout)
        navView = findViewById(R.id.navView)
        btnMenu = findViewById(R.id.btnMenu)

        // Inisialisasi TextView untuk dashboard
        tvGreeting = findViewById(R.id.tvGreeting)
        tvWelcome = findViewById(R.id.tvWelcome)
        tvSubtitle = findViewById(R.id.tvSubtitle)
        tvIpk = findViewById(R.id.tvIpk)
        tvSks = findViewById(R.id.tvSks)
        tvTodaySchedule = findViewById(R.id.tvTodaySchedule)
        tvUktStatus = findViewById(R.id.tvUktStatus)
        tvKrsStatus = findViewById(R.id.tvKrsStatus)

        // Inisialisasi Notifikasi Helper
        notifikasiHelper = NotifikasiHelper(this)
    }

    private fun setupNotifikasi() {
        // Buat channel notifikasi
        notifikasiHelper.createNotificationChannel()

        // Cek dan minta izin notifikasi
        cekIzinNotifikasi()

        // Atur notifikasi setelah izin diberikan (jika sudah ada izin)
        if (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED) {
            aturSemuaNotifikasi()
        }
    }

    private fun aturSemuaNotifikasi() {
        // Atur semua notifikasi yang dijadwalkan
        notifikasiHelper.aturSemuaNotifikasi()

        // Kirim notifikasi sambutan untuk testing
        kirimNotifikasiSambutan()
    }

    private fun kirimNotifikasiSambutan() {
        // Kirim notifikasi sambutan pertama kali
        val greeting = getGreetingBasedOnTime()
        notifikasiHelper.kirimNotifikasi(
            "$greeting Yura!",
            "Selamat datang di aplikasi Lumina"
        )
    }

    private fun updateDashboardData() {
        // Update greeting berdasarkan waktu
        tvGreeting.text = getGreetingBasedOnTime()

        // Data statis untuk demo (bisa diganti dengan data real)
        tvWelcome.text = "Yura" // Nama mahasiswa
        tvSubtitle.text = "E1E123000 • Informatika • Semester 5"
        tvIpk.text = "3.85"
        tvSks.text = "24"
        tvTodaySchedule.text = "3 Matkul"
        tvUktStatus.text = "Lunas"
        tvKrsStatus.text = "Aktif"

        // Warna status
        tvUktStatus.setTextColor(ContextCompat.getColor(this, R.color.lumina_secondary))
        tvKrsStatus.setTextColor(ContextCompat.getColor(this, R.color.teks_secondary))
    }

    private fun getGreetingBasedOnTime(): String {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        return when {
            hour < 12 -> "Selamat Pagi,"
            hour < 15 -> "Selamat Siang,"
            hour < 18 -> "Selamat Sore,"
            else -> "Selamat Malam,"
        }
    }

    private fun setupNavigation() {
        // Buka menu drawer
        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        // Navigation item selection
        navView.setNavigationItemSelectedListener { menuItem ->
            drawerLayout.closeDrawer(GravityCompat.START)
            when (menuItem.itemId) {
                R.id.nav_dashboard -> {
                    // Kirim notifikasi pengingat dashboard
                    notifikasiHelper.kirimNotifikasi(
                        "Dashboard",
                        "Anda membuka menu Dashboard"
                    )
                    true // Sudah di dashboard
                }
                R.id.menu_jadwal -> {
                    // Kirim notifikasi pengingat jadwal
                    notifikasiHelper.kirimNotifikasi(
                        "Pengingat Jadwal",
                        "Anda membuka menu Jadwal Kuliah"
                    )
                    startActivity(Intent(this, JadwalActivity::class.java))
                    true
                }
                R.id.nav_khs -> {
                    // Kirim notifikasi pengingat KHS
                    notifikasiHelper.kirimNotifikasi(
                        "Kartu Hasil Studi",
                        "Anda membuka menu KHS"
                    )
                    startActivity(Intent(this, AkademikActivity::class.java))
                    true
                }
                R.id.nav_krs -> {
                    // Kirim notifikasi pengingat KRS
                    notifikasiHelper.kirimNotifikasi(
                        "Kartu Rencana Studi",
                        "Anda membuka menu KRS"
                    )
                    startActivity(Intent(this, KrsActivity::class.java))
                    true
                }
                R.id.nav_ukt -> {
                    // Kirim notifikasi pengingat UKT
                    notifikasiHelper.kirimNotifikasi(
                        "Uang Kuliah Tunggal",
                        "Anda membuka menu UKT"
                    )
                    startActivity(Intent(this, UktActivity::class.java))
                    true
                }
                R.id.nav_logout -> {
                    // Kirim notifikasi logout
                    notifikasiHelper.kirimNotifikasi(
                        "Logout",
                        "Anda telah logout dari aplikasi"
                    )
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun cekIzinNotifikasi() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}