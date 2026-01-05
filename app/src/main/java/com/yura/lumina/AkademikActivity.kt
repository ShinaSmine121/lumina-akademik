package com.yura.lumina

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.yura.lumina.ui.academic.AcademicUiModel
import java.io.File

class AkademikActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_CODE_PERMISSION_KHS = 2001
    }

    // Data mahasiswa (gunakan data dari currentKhsHeader)
    private fun getMahasiswaNama(): String = currentKhsHeader.nama
    private fun getMahasiswaNim(): String = currentKhsHeader.nim
    private fun getMahasiswaProdi(): String = currentKhsHeader.programStudi

    private var currentMode = "KHS"

    // Tambahkan variabel drawer
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var btnMenu: ImageView
    private lateinit var tvHeaderTitle: TextView
    private lateinit var tvLabelPeriode: TextView
    private lateinit var spinnerSemester: Spinner
    private lateinit var btnLihat: Button
    private lateinit var btnCetak: Button
    private lateinit var tableData: TableLayout
    private lateinit var tvIpValue: TextView
    private lateinit var tvIpkValue: TextView
    private lateinit var tvSksValue: TextView
    private lateinit var tvTotalSks: TextView
    private lateinit var tvLabelIp: TextView
    private lateinit var tvLabelIpk: TextView
    private lateinit var tvLabelSks: TextView
    private lateinit var cardStats: androidx.cardview.widget.CardView

    // ===== KHS =====
    private val khsDataList = mutableListOf<KhsModel>()
    private lateinit var currentKhsHeader: KhsHeader

    // ===== UI LIST (SATU-SATUNYA UNTUK TABEL) =====
    private val academicUiList = mutableListOf<AcademicUiModel>()

    private val PERMISSION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_akademik)

        currentMode = intent.getStringExtra("MODE") ?: "KHS"

        initViews()
        setupSpinner()
        setupClickListeners()
        setupNavigation()  // Tambah ini
        loadDataBasedOnMode()
        updateUIForMode()
        populateTable()
        updateTextColors()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)  // Tambah ini
        navView = findViewById(R.id.navView)  // Tambah ini
        btnMenu = findViewById(R.id.btnMenu)  // Ubah dari btnBack
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        tvLabelPeriode = findViewById(R.id.tvLabelPeriode)
        spinnerSemester = findViewById(R.id.spinnerSemester)
        btnLihat = findViewById(R.id.btnLihat)
        btnCetak = findViewById(R.id.btnCetak)
        tableData = findViewById(R.id.tableKrs)
        tvIpValue = findViewById(R.id.tvIpValue)
        tvIpkValue = findViewById(R.id.tvIpkValue)
        tvSksValue = findViewById(R.id.tvSksValue)
        tvTotalSks = findViewById(R.id.tvTotalSks)
        tvLabelIp = findViewById(R.id.tvLabelIp)
        tvLabelIpk = findViewById(R.id.tvLabelIpk)
        tvLabelSks = findViewById(R.id.tvLabelSks)
        cardStats = findViewById(R.id.cardStats)
    }

    private fun setupClickListeners() {
        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)  // Ubah fungsi ini
        }

        btnLihat.setOnClickListener {
            populateTable()
        }

        btnCetak.setOnClickListener {
            if (currentMode == "KHS") {
                // Filter KHS berdasarkan semester yang dipilih
                val selectedSemester = spinnerSemester.selectedItem.toString()
                val filteredKhs = khsDataList.filter {
                    it.semester == selectedSemester.replace("Semester ", "").toIntOrNull()
                }

                if (filteredKhs.isEmpty()) {
                    Toast.makeText(this, "Tidak ada data KHS untuk dicetak", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Cek dan minta permission
                if (checkAndRequestPermissions()) {
                    generateAndSaveKhsPdf(filteredKhs)
                }
            } else {
                Toast.makeText(this, "Cetak KRS (coming soon)", Toast.LENGTH_SHORT).show()
            }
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
                    // Sudah di halaman KHS
                    true
                }
                R.id.nav_krs -> {
                    startActivity(Intent(this, KrsActivity::class.java))
                    true
                }
                R.id.nav_ukt -> {
                    startActivity(Intent(this, UktActivity::class.java))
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

    // =========================
    // PERMISSION HANDLING BARU
    // =========================
    private fun checkAndRequestPermissions(): Boolean {
        val permissionsNeeded = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            // Untuk Android < 10, butuh WRITE_EXTERNAL_STORAGE
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        return if (permissionsNeeded.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissionsNeeded.toTypedArray(),
                REQUEST_CODE_PERMISSION_KHS
            )
            false
        } else {
            true
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_CODE_PERMISSION_KHS) {
            val selectedSemester = spinnerSemester.selectedItem.toString()
            val filteredKhs = khsDataList.filter {
                it.semester == selectedSemester.replace("Semester ", "").toIntOrNull()
            }

            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                generateAndSaveKhsPdf(filteredKhs)
            } else {
                Toast.makeText(this, "Izin diperlukan untuk mencetak PDF", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSpinner() {
        val semesters = (1..8).map { "Semester $it" }
        spinnerSemester.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, semesters)
        spinnerSemester.setSelection(4)
    }

    // =========================
    // DATA LOADER
    // =========================
    private fun loadDataBasedOnMode() {
        academicUiList.clear()

        if (currentMode == "KHS") {
            loadKhsData()
            mapKhsToAcademicUi()
        } else {
            loadKrsAcademicUi()
        }
    }

    // =========================
    // KHS
    // =========================
    private fun loadKhsData() {
        currentKhsHeader = KhsHeader(
            nama = "Yura",
            nim = "F1G121001",
            programStudi = "Teknik Informatika",
            semesterAktif = "Semester 5",
            ipSemester = 3.75,
            ipk = 3.85,
            sksSemester = 24,
            sksTotal = 120,
            tahunAjaran = "2024/2025"
        )

        khsDataList.clear()
        khsDataList.addAll(
            listOf(
                KhsModel("IF101", "Algoritma", 3, 1, 85.5, "A", 4.0, "Dr. Ahmad", "2022/2023"),
                KhsModel("IF102", "Matematika Diskrit", 3, 1, 82.0, "A-", 3.7, "Prof. Budi", "2022/2023"),
                KhsModel("IF501", "Pemrograman Mobile", 3, 5, 92.0, "A", 4.0, "Jumadil", "2024/2025")
            )
        )
    }

    private fun mapKhsToAcademicUi() {
        khsDataList.forEachIndexed { index, khs ->
            academicUiList.add(
                AcademicUiModel(
                    no = (index + 1).toString(),
                    mataKuliah = khs.mataKuliah,
                    sks = khs.sks.toString(),
                    nilaiAngka = "%.1f".format(khs.nilaiAngka),
                    nilaiHuruf = khs.nilaiHuruf,
                    mutu = "%.1f".format(khs.mutu),
                    semester = khs.semester.toString(),
                    dosen = khs.dosen
                )
            )
        }
    }

    // =========================
    // KRS (TANPA KrsModel)
    // =========================
    private fun loadKrsAcademicUi() {
        academicUiList.addAll(
            listOf(
                AcademicUiModel("1", "Big Data", "3", hari = "Senin", jam = "08:00", dosen = "Ir. Subar", ruang = "Lab 2", kelas = "A"),
                AcademicUiModel("2", "SPK", "3", hari = "Selasa", jam = "10:00", dosen = "Dr. M", ruang = "A301", kelas = "A")
            )
        )
    }

    // =========================
    // TABLE
    // =========================
    private fun populateTable() {
        while (tableData.childCount > 1) tableData.removeViewAt(1)

        academicUiList.forEachIndexed { index, data ->
            addAcademicRow(index, data)
        }
    }

    private fun addAcademicRow(index: Int, data: AcademicUiModel) {
        val row = TableRow(this)
        val pad = dpToPx(8)
        row.setPadding(pad, pad, pad, pad)

        if (index % 2 == 0)
            row.setBackgroundColor(ContextCompat.getColor(this, R.color.lumina_accent))

        addCell(data.no, row)
        addCell(data.mataKuliah, row)
        addCell(data.sks, row)

        if (currentMode == "KHS") {
            addCell(data.nilaiAngka, row)
            addCell(data.nilaiHuruf, row)
            addCell(data.mutu, row)
            addCell(data.semester, row)
            addCell(data.dosen, row)
        } else {
            addCell(data.hari, row)
            addCell(data.jam, row)
            addCell(data.dosen, row)
            addCell(data.ruang, row)
            addCell(data.kelas, row)
        }

        tableData.addView(row)
    }

    private fun addCell(text: String?, row: TableRow) {
        val tv = TextView(this)
        tv.text = text ?: "-"
        tv.setPadding(dpToPx(6), dpToPx(4), dpToPx(6), dpToPx(4))
        tv.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
        row.addView(tv)
    }

    private fun dpToPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()

    // =========================
    // UI
    // =========================
    private fun updateUIForMode() {
        if (currentMode == "KHS") {
            cardStats.visibility = View.VISIBLE
            updateStatistics()
        } else {
            cardStats.visibility = View.GONE
            updateKrsFooter()
        }
    }

    private fun updateStatistics() {
        tvIpValue.text = "%.2f".format(currentKhsHeader.ipSemester)
        tvIpkValue.text = "%.2f".format(currentKhsHeader.ipk)
        tvSksValue.text = currentKhsHeader.sksSemester.toString()
    }

    private fun updateKrsFooter() {
        val total = academicUiList.sumOf { it.sks.toIntOrNull() ?: 0 }
        tvTotalSks.text = "Total SKS: $total"
    }

    private fun updateTextColors() {
        tvHeaderTitle.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
    }

    // PDF GENERATOR
    private fun generateAndSaveKhsPdf(filteredKhs: List<KhsModel>) {
        // Show loading
        Toast.makeText(this, "Membuat PDF KHS...", Toast.LENGTH_SHORT).show()

        // Run in background thread
        Thread {
            try {
                // 1. Prepare PDF Header
                val selectedSemester = spinnerSemester.selectedItem.toString()
                val pdfHeader = KhsPdfHeader(
                    nama = currentKhsHeader.nama,
                    nim = currentKhsHeader.nim,
                    programStudi = currentKhsHeader.programStudi,
                    semesterAktif = selectedSemester,
                    tahunAjaran = currentKhsHeader.tahunAjaran,
                    ipSemester = currentKhsHeader.ipSemester,
                    ipk = currentKhsHeader.ipk,
                    sksSemester = currentKhsHeader.sksSemester,
                    sksTotal = currentKhsHeader.sksTotal
                )

                // 2. Prepare PDF Items
                val pdfItems = filteredKhs.mapIndexed { index, khs ->
                    KhsPdfItem(
                        no = index + 1,
                        kodeMk = khs.kodeMk,
                        mataKuliah = khs.mataKuliah,
                        sks = khs.sks,
                        nilaiAngka = khs.nilaiAngka,
                        nilaiHuruf = khs.nilaiHuruf,
                        mutu = khs.mutu,
                        dosen = khs.dosen
                    )
                }

                // 3. Generate PDF
                val pdfGenerator = KhsPdfGenerator(this)
                val pdfFile = pdfGenerator.generateKhsPdf(
                    header = pdfHeader,
                    items = pdfItems
                )

                // 4. Show result
                runOnUiThread {
                    if (pdfFile != null && pdfFile.exists()) {
                        showKhsPdfSuccessDialog(pdfFile)
                    } else {
                        Toast.makeText(this, "Gagal membuat PDF", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun showKhsPdfSuccessDialog(pdfFile: File) {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("PDF KHS Berhasil Dibuat")
            .setMessage("KHS telah disimpan di: ${pdfFile.name}")
            .setPositiveButton("Buka File") { dialogInterface, _ ->
                openKhsPdfFile(pdfFile)
                dialogInterface.dismiss()
            }
            .setNegativeButton("OK") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun openKhsPdfFile(pdfFile: File) {
        try {
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                androidx.core.content.FileProvider.getUriForFile(
                    this,
                    "${packageName}.provider",
                    pdfFile
                )
            } else {
                android.net.Uri.fromFile(pdfFile)
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }

            startActivity(intent)

        } catch (e: Exception) {
            Toast.makeText(this, "Tidak ada aplikasi pembaca PDF", Toast.LENGTH_SHORT).show()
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