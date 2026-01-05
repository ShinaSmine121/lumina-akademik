package com.yura.lumina

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import android.content.Intent
import android.widget.Toast

class UktActivity : AppCompatActivity() {

    // UI Components
    private lateinit var drawerLayout: DrawerLayout  // Tambah ini
    private lateinit var navView: NavigationView  // Tambah ini
    private lateinit var btnMenu: ImageView  // Ubah dari btnBack
    private lateinit var tvNotification: TextView
    private lateinit var tableUktAktif: TableLayout
    private lateinit var tableUktLampau: TableLayout
    private lateinit var cardTable1: CardView

    // Data
    private val uktAktifList = mutableListOf<UktModel>()
    private val uktLampauList = mutableListOf<UktModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ukt)

        initViews()
        setupClickListeners()
        setupNavigation()  // Tambah ini
        loadUktData()
        populateTables()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)  // Tambah ini
        navView = findViewById(R.id.navView)  // Tambah ini
        btnMenu = findViewById(R.id.btnMenu)  // Ubah dari btnBack
        tvNotification = findViewById(R.id.tvNotification)
        tableUktAktif = findViewById(R.id.tableUktAktif)
        tableUktLampau = findViewById(R.id.tableUktLampau)
        cardTable1 = findViewById(R.id.cardTable1)
    }

    private fun setupClickListeners() {
        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)  // Ubah fungsi ini
        }
    }

    private fun setupNavigation() {
        navView.setNavigationItemSelectedListener { menuItem ->
            drawerLayout.closeDrawer(GravityCompat.START)
            when (menuItem.itemId) {
                R.id.nav_dashboard -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.menu_jadwal -> {
                    startActivity(Intent(this, JadwalActivity::class.java))
                    true
                }
                R.id.nav_khs -> {
                    startActivity(Intent(this, AkademikActivity::class.java))
                    true
                }
                R.id.nav_krs -> {
                    startActivity(Intent(this, KrsActivity::class.java))
                    true
                }
                R.id.nav_ukt -> {
                    // Sudah di halaman UKT
                    true
                }
                /*R.id.nav_profil -> {
                    Toast.makeText(this, "Menu Profil: Segera Hadir", Toast.LENGTH_SHORT).show()
                    true
                }*/
                R.id.nav_logout -> {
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

    private fun loadUktData() {
        // Data untuk UKT aktif (tagihan saat ini)
        uktAktifList.clear()
        uktAktifList.addAll(
            listOf(
                UktModel(
                    id = "1",
                    periode = "2024/2025 Semester 5",
                    batasPembayaran = "31 Desember 2024",
                    status = "Belum Bayar",
                    jumlahTagihan = "Rp 5.000.000",
                    bank = "BNI",
                    virtualAccount = "9882304123456789",
                    tanggalPembayaran = null,
                    statusVa = "Aktif"
                )
            )
        )

        // Data untuk UKT lampau (riwayat)
        uktLampauList.clear()
        uktLampauList.addAll(
            listOf(
                UktModel(
                    id = "2",
                    periode = "2024/2025 Semester 4",
                    batasPembayaran = "30 Juni 2024",
                    status = "Lunas",
                    jumlahTagihan = "Rp 5.000.000",
                    bank = "Mandiri",
                    virtualAccount = "8888012345678901",
                    tanggalPembayaran = "25 Juni 2024",
                    statusVa = "Kadaluarsa"
                ),
                UktModel(
                    id = "3",
                    periode = "2023/2024 Semester 3",
                    batasPembayaran = "31 Desember 2023",
                    status = "Lunas",
                    jumlahTagihan = "Rp 4.500.000",
                    bank = "BRI",
                    virtualAccount = "7777012345678901",
                    tanggalPembayaran = "28 Desember 2023",
                    statusVa = "Kadaluarsa"
                ),
                UktModel(
                    id = "4",
                    periode = "2023/2024 Semester 2",
                    batasPembayaran = "30 Juni 2023",
                    status = "Lunas",
                    jumlahTagihan = "Rp 4.500.000",
                    bank = "BNI",
                    virtualAccount = "9882304987654321",
                    tanggalPembayaran = "25 Juni 2023",
                    statusVa = "Kadaluarsa"
                )
            )
        )
    }

    private fun populateTables() {
        // Clear tables
        tableUktAktif.removeAllViews()
        tableUktLampau.removeAllViews()

        // Populate active UKT table
        if (uktAktifList.isNotEmpty()) {
            addTableHeader(tableUktAktif, true)
            uktAktifList.forEachIndexed { index, ukt ->
                addUktRow(tableUktAktif, index, ukt, true)
            }
        } else {
            // Empty state untuk tabel aktif
            val emptyView = TextView(this).apply {
                text = "Tidak ada tagihan UKT saat ini"
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@UktActivity, R.color.teks_secondary))
                gravity = android.view.Gravity.CENTER
                setPadding(0, dpToPx(40), 0, dpToPx(40))
            }
            tableUktAktif.addView(emptyView)
        }

        // Populate history UKT table
        if (uktLampauList.isNotEmpty()) {
            addTableHeader(tableUktLampau, false)
            uktLampauList.forEachIndexed { index, ukt ->
                addUktRow(tableUktLampau, index, ukt, false)
            }
        } else {
            // Empty state untuk tabel lampau
            val emptyView = TextView(this).apply {
                text = "Belum ada riwayat pembayaran UKT"
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@UktActivity, R.color.teks_secondary))
                gravity = android.view.Gravity.CENTER
                setPadding(0, dpToPx(40), 0, dpToPx(40))
            }
            tableUktLampau.addView(emptyView)
        }
    }

    private fun addTableHeader(table: TableLayout, isActiveTable: Boolean) {
        val headerRow = TableRow(this)
        headerRow.setBackgroundColor(ContextCompat.getColor(this, R.color.lumina_accent))
        headerRow.setPadding(0, dpToPx(12), 0, dpToPx(12))

        // Kolom untuk tabel UKT
        val headers = arrayOf(
            "No",
            "Periode",
            "Batas Pembayaran",
            "Status",
            "Jumlah Tagihan",
            "Bank",
            "VA",
            "Aksi"
        )

        headers.forEach { headerText ->
            val tv = TextView(this)
            tv.text = headerText
            tv.textSize = 12f
            tv.setTypeface(null, android.graphics.Typeface.BOLD)
            tv.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
            tv.setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4))
            tv.gravity = android.view.Gravity.CENTER

            // Atur max width untuk beberapa kolom
            when (headerText) {
                "Periode", "Batas Pembayaran", "Jumlah Tagihan" -> {
                    tv.maxWidth = dpToPx(120)
                    tv.ellipsize = android.text.TextUtils.TruncateAt.END
                }
                "Status", "Bank", "VA" -> {
                    tv.maxWidth = dpToPx(80)
                }
            }

            headerRow.addView(tv)
        }

        table.addView(headerRow)
    }

    private fun addUktRow(table: TableLayout, index: Int, ukt: UktModel, isActiveTable: Boolean) {
        val row = TableRow(this)
        row.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8))

        // Alternating row colors
        row.setBackgroundColor(
            ContextCompat.getColor(
                this,
                if (index % 2 == 0) R.color.white else R.color.lumina_accent
            )
        )

        // No
        addTextCell((index + 1).toString(), row, true, dpToPx(40))

        // Periode
        addTextCell(ukt.periode, row, false, dpToPx(120))

        // Batas Pembayaran
        addTextCell(ukt.batasPembayaran, row, true, dpToPx(120))

        // Status dengan warna
        addStatusCell(ukt.status, row, ukt.getStatusColor())

        // Jumlah Tagihan
        addTextCell(ukt.jumlahTagihan, row, true, dpToPx(120))

        // Bank
        addTextCell(ukt.bank, row, true, dpToPx(80))

        // Virtual Account (potong jika terlalu panjang)
        val vaShort = if (ukt.virtualAccount.length > 12) {
            "${ukt.virtualAccount.take(4)}...${ukt.virtualAccount.takeLast(4)}"
        } else {
            ukt.virtualAccount
        }
        addTextCell(vaShort, row, true, dpToPx(100))

        // Tombol Aksi
        if (isActiveTable) {
            row.addView(createKonfirmasiButton(ukt))
        } else {
            row.addView(createDetailButton(ukt))
        }

        table.addView(row)
    }

    // ========== HELPER FUNCTIONS ==========

    private fun addTextCell(text: String, row: TableRow, center: Boolean, maxWidth: Int? = null) {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 11f  // Lebih kecil karena banyak kolom
        tv.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
        tv.setPadding(dpToPx(6), dpToPx(4), dpToPx(6), dpToPx(4))
        tv.gravity = if (center) android.view.Gravity.CENTER
        else android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
        tv.maxLines = 1
        tv.ellipsize = android.text.TextUtils.TruncateAt.END

        maxWidth?.let {
            tv.maxWidth = it
        }

        row.addView(tv)
    }

    private fun addStatusCell(status: String, row: TableRow, colorRes: Int) {
        val tv = TextView(this)
        tv.text = status
        tv.textSize = 10f
        tv.setTextColor(ContextCompat.getColor(this, R.color.white))
        tv.setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4))
        tv.gravity = android.view.Gravity.CENTER

        // Background dengan warna sesuai status
        val bg = android.graphics.drawable.GradientDrawable().apply {
            setColor(ContextCompat.getColor(this@UktActivity, colorRes))
            cornerRadius = dpToPx(4).toFloat()
        }
        tv.background = bg

        row.addView(tv)
    }

    private fun createKonfirmasiButton(ukt: UktModel): Button {
        val button = Button(this)
        button.text = "Cek/Konfirmasi"
        button.textSize = 9f
        button.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        button.setPadding(dpToPx(6), dpToPx(2), dpToPx(6), dpToPx(2))

        // Remove default button styling
        button.minHeight = 0
        button.minWidth = 0

        // Set background selector
        val bgDrawable = ContextCompat.getDrawable(this, R.drawable.selector_ultimate_primary)
        button.background = bgDrawable

        // Try to set animator (optional)
        try {
            // Alternative way to set animator
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                val animator = android.animation.AnimatorInflater.loadStateListAnimator(this, R.animator.anim_button_press)
                button.stateListAnimator = animator
            }
        } catch (e: Exception) {
            // If animator not found or error, just continue
            e.printStackTrace()
        }

        // Click listener
        button.setOnClickListener {
            showKonfirmasiSuccess(ukt)
        }

        // Set layout params
        val params = TableRow.LayoutParams(
            dpToPx(80),
            dpToPx(24)
        )
        params.gravity = android.view.Gravity.CENTER
        params.marginStart = dpToPx(4)
        params.marginEnd = dpToPx(4)
        button.layoutParams = params

        return button
    }

    private fun createDetailButton(ukt: UktModel): Button {
        val button = Button(this)
        button.text = "Detail"
        button.textSize = 9f
        button.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        button.setPadding(dpToPx(8), dpToPx(2), dpToPx(8), dpToPx(2))

        // Remove default button styling
        button.minHeight = 0
        button.minWidth = 0

        // Set background selector
        val bgDrawable = ContextCompat.getDrawable(this, R.drawable.selector_ultimate_secondary)
        button.background = bgDrawable

        // Try to set animator (optional)
        try {
            // Alternative way to set animator
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                val animator = android.animation.AnimatorInflater.loadStateListAnimator(this, R.animator.anim_button_press)
                button.stateListAnimator = animator
            }
        } catch (e: Exception) {
            // If animator not found or error, just continue
            e.printStackTrace()
        }

        // Click listener
        button.setOnClickListener {
            showDetailDialog(ukt)
        }

        // Set layout params
        val params = TableRow.LayoutParams(
            dpToPx(60),
            dpToPx(24)
        )
        params.gravity = android.view.Gravity.CENTER
        params.marginStart = dpToPx(4)
        params.marginEnd = dpToPx(4)
        button.layoutParams = params

        return button
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    private fun showKonfirmasiSuccess(ukt: UktModel) {
        // Tampilkan notifikasi sukses
        tvNotification.visibility = View.VISIBLE
        tvNotification.text = "Berhasil. Pembayaran untuk periode ${ukt.periode} telah dikonfirmasi"

        // Update status UKT menjadi "Lunas"
        uktAktifList.find { it.id == ukt.id }?.let { uktItem ->
            val updatedUkt = uktItem.copy(
                status = "Lunas",
                tanggalPembayaran = "21 Desember 2024", // Tanggal hari ini
                statusVa = "Kadaluarsa"
            )

            // Pindahkan ke riwayat lampau
            uktLampauList.add(0, updatedUkt) // Tambah di urutan pertama
            uktAktifList.remove(uktItem)

            // Refresh tabel
            populateTables()
        }

        // Sembunyikan notifikasi setelah 5 detik
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            tvNotification.visibility = View.GONE
        }, 5000)
    }

    private fun showDetailDialog(ukt: UktModel) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.item_ukt_detail, null)

        // Set data ke detail view
        val tvDetailTanggal: TextView = dialogView.findViewById(R.id.tvDetailTanggal)
        val tvDetailStatusVa: TextView = dialogView.findViewById(R.id.tvDetailStatusVa)
        val tvDetailJumlah: TextView = dialogView.findViewById(R.id.tvDetailJumlah)
        val btnCloseDetail: ImageView = dialogView.findViewById(R.id.btnCloseDetail)

        tvDetailTanggal.text = ukt.tanggalPembayaran ?: "Belum dibayar"
        tvDetailStatusVa.text = ukt.statusVa ?: "-"
        tvDetailJumlah.text = ukt.jumlahTagihan

        // Set warna status VA
        val statusVaColor = when (ukt.statusVa) {
            "Aktif" -> R.color.lumina_secondary
            "Kadaluarsa" -> R.color.teks_secondary
            else -> R.color.teks_secondary
        }
        tvDetailStatusVa.setTextColor(ContextCompat.getColor(this, statusVaColor))

        // Buat dialog
        val dialog = android.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        // Setup tombol close
        btnCloseDetail.setOnClickListener {
            dialog.dismiss()
        }

        // Tampilkan dialog
        dialog.show()

        // Atur ukuran dialog
        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            android.view.WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}