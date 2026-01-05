package com.yura.lumina

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class KrsActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_CODE_ADD_KRS = 1001
        private const val REQUEST_CODE_TAMBAH_KRS = 1002
        private const val REQUEST_CODE_PERMISSION = 1003
    }

    private val namaMahasiswa = "Zulfikar Jaisyul Usra"
    private val nim = "E1E123055"
    private val prodi = "Informatika"

    // UI
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var btnMenu: ImageView
    private lateinit var tvHeaderTitle: TextView
    private lateinit var tvLabelPeriode: TextView
    private lateinit var spinnerPeriode: Spinner
    private lateinit var btnTambahKrs: Button
    private lateinit var btnCetakKrs: Button
    private lateinit var tvKrsTitle: TextView
    private lateinit var tvMahasiswaInfo: TextView
    private lateinit var cardTable: CardView
    private lateinit var tableKrs: TableLayout
    private lateinit var tvTotalSks: TextView
    private lateinit var tvEmptyKrs: TextView

    // Data
    private val krsList = mutableListOf<KrsModel>()
    private var selectedSemester = 5

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_krs)

        initViews()
        setupClickListeners()
        setupNavigation()
        setupSpinner()
        loadKrs()
        populateTable()
        updateTextColors()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        navView = findViewById(R.id.navView)
        btnMenu = findViewById(R.id.btnMenu)
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        tvLabelPeriode = findViewById(R.id.tvLabelPeriode)
        spinnerPeriode = findViewById(R.id.spinnerPeriode)
        btnTambahKrs = findViewById(R.id.btnTambahKrs)
        btnCetakKrs = findViewById(R.id.btnCetakKrs)
        tvKrsTitle = findViewById(R.id.tvKrsTitle)
        tvMahasiswaInfo = findViewById(R.id.tvMahasiswaInfo)
        cardTable = findViewById(R.id.cardTable)
        tableKrs = findViewById(R.id.tableKrs)
        tvTotalSks = findViewById(R.id.tvTotalSks)
        tvEmptyKrs = findViewById(R.id.tvEmptyKrs)
    }

    private fun setupClickListeners() {
        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        btnTambahKrs.setOnClickListener {
            val intent = Intent(this, TambahKrsActivity::class.java)
            intent.putExtra(TambahKrsActivity.EXTRA_SEMESTER, selectedSemester)
            startActivityForResult(intent, REQUEST_CODE_TAMBAH_KRS)
        }

        btnCetakKrs.setOnClickListener {
            // Filter KRS berdasarkan semester yang dipilih
            val filteredKrs = krsList.filter { it.semester == selectedSemester.toString() }

            if (filteredKrs.isEmpty()) {
                Toast.makeText(this, "Tidak ada data KRS untuk dicetak", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Cek dan minta permission
            if (checkAndRequestPermissions()) {
                generateAndSavePdf(filteredKrs)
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
                    startActivity(Intent(this, AkademikActivity::class.java))
                    true
                }
                R.id.nav_krs -> {
                    // Sudah di halaman KRS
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

    private fun saveKrs() {
        val prefs = getSharedPreferences("krs_prefs", MODE_PRIVATE)
        val json = Gson().toJson(krsList)
        prefs.edit()
            .putString("krs_data", json)
            .apply()

        Log.d("KRS_DEBUG", "Data disimpan: ${krsList.size} matkul")
    }

    private fun loadKrs() {
        val prefs = getSharedPreferences("krs_prefs", MODE_PRIVATE)
        val json = prefs.getString("krs_data", null)

        if (json != null && json.isNotEmpty()) {
            val type = object : TypeToken<MutableList<KrsModel>>() {}.type
            val savedList: MutableList<KrsModel> = Gson().fromJson(json, type)

            krsList.clear()
            krsList.addAll(savedList)

            Log.d("KRS_DEBUG", "Data dimuat: ${krsList.size} matkul")
        } else {
            loadDummyData()
            saveKrs()
            Log.d("KRS_DEBUG", "Muat data dummy: ${krsList.size} matkul")
        }
    }

    private fun calculateTotalSKS() {
        val filteredKrs = krsList.filter { it.semester == selectedSemester.toString() }
        val total = filteredKrs.sumOf { it.sks.toIntOrNull() ?: 0 }
        tvTotalSks.text = "Total SKS: $total"

        if (filteredKrs.isEmpty()) {
            tvEmptyKrs.visibility = View.VISIBLE
            cardTable.visibility = View.GONE
        } else {
            tvEmptyKrs.visibility = View.GONE
            cardTable.visibility = View.VISIBLE
        }
    }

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
                REQUEST_CODE_PERMISSION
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

        if (requestCode == REQUEST_CODE_PERMISSION) {
            val filteredKrs = krsList.filter { it.semester == selectedSemester.toString() }

            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                generateAndSavePdf(filteredKrs)
            } else {
                Toast.makeText(this, "Izin diperlukan untuk mencetak PDF", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSpinner() {
        val periodeOptions = arrayOf(
            "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            periodeOptions
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerPeriode.adapter = adapter
        spinnerPeriode.setSelection(4)

        spinnerPeriode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                selectedSemester = position + 1
                tvKrsTitle.text = "KARTU RENCANA STUDI SEMESTER $selectedSemester"
                populateTable()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadDummyData() {
        krsList.clear()
        krsList.addAll(
            listOf(
                KrsModel(
                    id = "1",
                    matkul = "Pemrograman Mobile",
                    sks = "3",
                    hari = "Senin",
                    jam = "08:00-10:30",
                    dosen = "Jumadil",
                    ruang = "Lab 2",
                    kelas = "A",
                    jenis = "Praktikum",
                    semester = "5"
                ),
                KrsModel(
                    id = "2",
                    matkul = "Big Data Analytics",
                    sks = "3",
                    hari = "Selasa",
                    jam = "13:00-14:40",
                    dosen = "Subar",
                    ruang = "A301",
                    kelas = "B",
                    jenis = "Teori",
                    semester = "5"
                ),
                KrsModel(
                    id = "3",
                    matkul = "SPK",
                    sks = "3",
                    hari = "Rabu",
                    jam = "10:00-11:40",
                    dosen = "Dr. M",
                    ruang = "B201",
                    kelas = "A",
                    jenis = "Teori",
                    semester = "5"
                ),
                KrsModel(
                    id = "4",
                    matkul = "Kewirausahaan",
                    sks = "2",
                    hari = "Kamis",
                    jam = "08:00-09:40",
                    dosen = "Isnavat",
                    ruang = "C101",
                    kelas = "A",
                    jenis = "Teori",
                    semester = "7"
                ),
                KrsModel(
                    id = "5",
                    matkul = "Algoritma",
                    sks = "3",
                    hari = "Jumat",
                    jam = "13:00-14:40",
                    dosen = "Ahmad",
                    ruang = "Lab 1",
                    kelas = "A",
                    jenis = "Praktikum",
                    semester = "1"
                )
            )
        )
    }

    private fun populateTable() {
        tableKrs.removeAllViews()
        addTableHeader()

        val filteredKrs = krsList.filter { it.semester == selectedSemester.toString() }

        filteredKrs.forEachIndexed { index, krs ->
            addKrsRow(index, krs)
        }

        calculateTotalSKS()
    }

    private fun addTableHeader() {
        val headerRow = TableRow(this)
        headerRow.setBackgroundColor(ContextCompat.getColor(this, R.color.lumina_accent))
        headerRow.setPadding(0, dpToPx(12), 0, dpToPx(12))

        val headers = arrayOf(
            "No", "Mata Kuliah", "SKS", "Hari",
            "Jam", "Dosen", "Ruang", "Kelas", "Aksi"
        )

        headers.forEach {
            val tv = TextView(this)
            tv.text = it
            tv.textSize = 13f
            tv.setTypeface(null, android.graphics.Typeface.BOLD)
            tv.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
            tv.setPadding(dpToPx(12), dpToPx(4), dpToPx(12), dpToPx(4))
            tv.gravity = android.view.Gravity.CENTER
            headerRow.addView(tv)
        }

        tableKrs.addView(headerRow)
    }

    private fun addKrsRow(index: Int, krs: KrsModel) {
        val row = TableRow(this)
        row.setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))

        row.setBackgroundColor(
            ContextCompat.getColor(
                this,
                if (index % 2 == 0) R.color.lumina_accent else R.color.background_utama
            )
        )

        addTextCell((index + 1).toString(), row, true)
        addTextCell(krs.matkul, row, false)
        addTextCell(krs.sks, row, true)
        addTextCell(krs.hari, row, true)
        addTextCell(krs.jam, row, true)
        addTextCell(krs.dosen, row, false)
        addTextCell(krs.ruang, row, true)
        addTextCell(krs.kelas, row, true)

        row.addView(createDeleteButton(krs))
        tableKrs.addView(row)
    }

    private fun addTextCell(text: String, row: TableRow, center: Boolean) {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 12f
        tv.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
        tv.setPadding(dpToPx(12), dpToPx(4), dpToPx(12), dpToPx(4))
        tv.gravity =
            if (center) android.view.Gravity.CENTER
            else android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
        tv.maxLines = if (center) 1 else 2
        row.addView(tv)
    }

    private fun createDeleteButton(krs: KrsModel): Button {
        return Button(this).apply {
            text = "Hapus"
            textSize = 10f  // Lebih kecil
            setTextColor(ContextCompat.getColor(this@KrsActivity, R.color.white))
            setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3))
            minHeight = 0
            minWidth = 0

            // Background
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(ContextCompat.getColor(this@KrsActivity, R.color.nilai_kurang))
                cornerRadius = dpToPx(4).toFloat()
            }

            // Animator
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                    val animator = android.animation.AnimatorInflater.loadStateListAnimator(
                        this@KrsActivity,
                        R.animator.anim_button_press
                    )
                    stateListAnimator = animator
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            setOnClickListener {
                krsList.remove(krs)
                saveKrs()
                populateTable()
            }

            layoutParams = TableRow.LayoutParams(
                dpToPx(60),  // Lebar fixed
                dpToPx(28)   // Tinggi fixed
            ).apply {
                gravity = android.view.Gravity.CENTER
                setMargins(dpToPx(2), 0, dpToPx(2), 0)
            }
        }
    }

    private fun updateTextColors() {
        tvHeaderTitle.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
        tvLabelPeriode.setTextColor(ContextCompat.getColor(this, R.color.teks_secondary))
        tvKrsTitle.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
        tvMahasiswaInfo.setTextColor(ContextCompat.getColor(this, R.color.teks_secondary))
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            REQUEST_CODE_TAMBAH_KRS -> {
                if (resultCode == RESULT_OK) {
                    if (data != null && data.hasExtra("extra_matkul_terpilih")) {
                        val matkulDataArray = data.getStringArrayExtra("extra_matkul_terpilih")

                        if (!matkulDataArray.isNullOrEmpty()) {
                            var jumlahDitambahkan = 0

                            for (matkulData in matkulDataArray) {
                                val parts = matkulData.split("|")

                                if (parts.size >= 8) {
                                    val newKrs = KrsModel(
                                        id = System.currentTimeMillis().toString(),
                                        matkul = parts[0],
                                        sks = parts[1],
                                        hari = parts[2],
                                        jam = parts[3],
                                        dosen = parts[4],
                                        ruang = parts[5],
                                        kelas = parts[6],
                                        jenis = parts[7],
                                        semester = selectedSemester.toString()
                                    )

                                    val isDuplicate = krsList.any {
                                        it.matkul == newKrs.matkul && it.semester == newKrs.semester
                                    }

                                    if (!isDuplicate) {
                                        krsList.add(newKrs)
                                        jumlahDitambahkan++
                                    }
                                }
                            }

                            if (jumlahDitambahkan > 0) {
                                saveKrs()
                                populateTable()

                                Toast.makeText(this,
                                    "$jumlahDitambahkan mata kuliah berhasil ditambahkan",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(this,
                                    "Mata kuliah sudah ada di KRS",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        } else {
                            Toast.makeText(this,
                                "Tidak ada mata kuliah yang dipilih",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    } else {
                        // Jika tidak ada data, tambah dummy untuk testing
                        addDummyMatkulForTesting()
                    }

                } else {
                    Toast.makeText(this, "Penambahan KRS dibatalkan", Toast.LENGTH_SHORT).show()
                }
            }

            REQUEST_CODE_ADD_KRS -> {
                // Kode lama untuk REQUEST_CODE_ADD_KRS (jika masih digunakan)
                if (resultCode == RESULT_OK) {
                    if (data != null && data.hasExtra("selected_matkul_list")) {
                        val selectedMatkulList = data.getStringArrayListExtra("selected_matkul_list")

                        if (!selectedMatkulList.isNullOrEmpty()) {
                            selectedMatkulList.forEach { matkulData ->
                                val parts = matkulData.split("|")

                                if (parts.size >= 8) {
                                    val newKrs = KrsModel(
                                        id = System.currentTimeMillis().toString(),
                                        matkul = parts[0],
                                        sks = parts[1],
                                        hari = parts[2],
                                        jam = parts[3],
                                        dosen = parts[4],
                                        ruang = parts[5],
                                        kelas = parts[6],
                                        jenis = parts[7],
                                        semester = selectedSemester.toString()
                                    )

                                    val isDuplicate = krsList.any {
                                        it.matkul == newKrs.matkul && it.semester == newKrs.semester
                                    }

                                    if (!isDuplicate) {
                                        krsList.add(newKrs)
                                    }
                                }
                            }

                            saveKrs()
                            populateTable()

                            Toast.makeText(this,
                                "${selectedMatkulList.size} matkul berhasil ditambahkan",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else {
                            Toast.makeText(this,
                                "Tidak ada matkul yang dipilih",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    } else {
                        // SEMENTARA: Tambah data dummy untuk testing
                        addDummyMatkulForTesting()
                    }

                } else {
                    Toast.makeText(this, "Penambahan KRS dibatalkan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun addDummyMatkulForTesting() {
        val dummyMatkul = listOf(
            "Pemrograman Web|3|Senin|10:00-11:40|Budi|Lab 3|A|Praktikum",
            "Basis Data|3|Selasa|08:00-09:40|Ani|A201|B|Teori",
            "Jaringan Komputer|3|Rabu|13:00-14:40|Cahya|Lab 1|A|Praktikum"
        )

        dummyMatkul.forEach { matkulData ->
            val parts = matkulData.split("|")

            if (parts.size >= 8) {
                val newKrs = KrsModel(
                    id = System.currentTimeMillis().toString(),
                    matkul = parts[0],
                    sks = parts[1],
                    hari = parts[2],
                    jam = parts[3],
                    dosen = parts[4],
                    ruang = parts[5],
                    kelas = parts[6],
                    jenis = parts[7],
                    semester = selectedSemester.toString()
                )

                if (!krsList.any { it.matkul == newKrs.matkul && it.semester == newKrs.semester }) {
                    krsList.add(newKrs)
                }
            }
        }

        saveKrs()
        populateTable()

        Toast.makeText(this, "3 matkul dummy ditambahkan untuk testing", Toast.LENGTH_SHORT).show()
    }

    private fun generateAndSavePdf(filteredKrs: List<KrsModel>) {
        // Show loading
        Toast.makeText(this, "Membuat PDF...", Toast.LENGTH_SHORT).show()

        // Run in background thread
        Thread {
            try {
                val pdfGenerator = PdfGenerator(this)
                val pdfFile = pdfGenerator.generateKrsPdf(
                    krsList = filteredKrs,
                    semester = selectedSemester,
                    namaMahasiswa = namaMahasiswa,
                    nim = nim,
                    prodi = prodi
                )

                runOnUiThread {
                    if (pdfFile != null && pdfFile.exists()) {
                        showPdfSuccessDialog(pdfFile)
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

    private fun showPdfSuccessDialog(pdfFile: File) {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("PDF Berhasil Dibuat")
            .setMessage("KRS telah disimpan di: ${pdfFile.absolutePath}")
            .setPositiveButton("Buka File") { dialogInterface, _ ->
                openPdfFile(pdfFile)
                dialogInterface.dismiss()
            }
            .setNegativeButton("OK") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun openPdfFile(pdfFile: File) {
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

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()
}