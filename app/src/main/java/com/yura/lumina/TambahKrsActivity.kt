package com.yura.lumina

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat

class TambahKrsActivity : AppCompatActivity() {

    // UI Components
    private lateinit var btnBack: ImageView
    private lateinit var tvSemesterInfo: TextView
    private lateinit var tableMatkul: TableLayout
    private lateinit var tvTotalSksTerpilih: TextView
    private lateinit var btnSimpan: Button
    private lateinit var tvEmptyMatkul: TextView
    private lateinit var cardTable: CardView

    // Data
    private val daftarMatkul = mutableListOf<MatkulModel>()
    private val matkulTerpilih = mutableListOf<MatkulModel>()
    private var semesterAktif = 5
    private var totalSksTerpilih = 0

    companion object {
        const val EXTRA_SEMESTER = "extra_semester"
        const val EXTRA_MATKUL_TERPILIH = "extra_matkul_terpilih"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_krs)

        // Ambil data semester dari intent
        semesterAktif = intent.getIntExtra(EXTRA_SEMESTER, 5)

        initViews()
        setupClickListeners()
        loadDummyMatkul()
        populateTable()
        updateTotalSks()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSemesterInfo = findViewById(R.id.tvSemesterInfo)
        tableMatkul = findViewById(R.id.tableMatkul)
        tvTotalSksTerpilih = findViewById(R.id.tvTotalSksTerpilih)
        btnSimpan = findViewById(R.id.btnSimpan)
        tvEmptyMatkul = findViewById(R.id.tvEmptyMatkul)
        cardTable = findViewById(R.id.cardTable)

        // Set info semester
        tvSemesterInfo.text = "DAFTAR MATA KULIAH SEMESTER $semesterAktif"
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        btnSimpan.setOnClickListener {
            if (matkulTerpilih.isEmpty()) {
                Toast.makeText(this, "Pilih minimal 1 mata kuliah", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Kirim data kembali ke KrsActivity
            val resultIntent = Intent()
            resultIntent.putExtra(EXTRA_SEMESTER, semesterAktif)

            // Konversi matkul terpilih ke format string untuk dikirim
            val matkulDataList = matkulTerpilih.map { matkul ->
                // Format: MataKuliah|SKS|Hari|Jam|Dosen|Ruang|Kelas|Jenis
                "${matkul.nama}|${matkul.sks}|${getRandomHari()}|${getRandomJam()}|${matkul.dosen}|${getRandomRuang()}|${matkul.kelas}|${matkul.jenis}"
            }.toTypedArray()

            resultIntent.putExtra(EXTRA_MATKUL_TERPILIH, matkulDataList)
            setResult(RESULT_OK, resultIntent)
            finish()

            Toast.makeText(this,
                "${matkulTerpilih.size} mata kuliah disimpan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loadDummyMatkul() {
        daftarMatkul.clear()

        // Dummy data untuk semester 5
        if (semesterAktif == 5) {
            daftarMatkul.addAll(
                listOf(
                    MatkulModel(
                        id = "IF501",
                        kode = "IF501",
                        nama = "Pemrograman Mobile",
                        sks = 3,
                        semester = "5",
                        jenis = "Wajib",
                        prasyarat = "IF301, IF302",
                        dosen = "Dr. Jumadil",
                        kelas = "A",
                        slotTerisi = 11,
                        slotTotal = 28
                    ),
                    MatkulModel(
                        id = "IF502",
                        kode = "IF502",
                        nama = "Big Data Analytics",
                        sks = 3,
                        semester = "5",
                        jenis = "Wajib",
                        prasyarat = "IF401",
                        dosen = "Subar, M.Kom",
                        kelas = "B",
                        slotTerisi = 9,
                        slotTotal = 28
                    ),
                    MatkulModel(
                        id = "IF503",
                        kode = "IF503",
                        nama = "Sistem Pendukung Keputusan",
                        sks = 3,
                        semester = "5",
                        jenis = "Wajib",
                        dosen = "Dr. M. Yusuf",
                        kelas = "A",
                        slotTerisi = 15,
                        slotTotal = 28
                    ),
                    MatkulModel(
                        id = "IF504",
                        kode = "IF504",
                        nama = "Kecerdasan Buatan",
                        sks = 3,
                        semester = "5",
                        jenis = "Pilihan",
                        dosen = "Ahmad S.Kom",
                        kelas = "C",
                        slotTerisi = 7,
                        slotTotal = 28
                    ),
                    MatkulModel(
                        id = "IF505",
                        kode = "IF505",
                        nama = "Internet of Things",
                        sks = 2,
                        semester = "5",
                        jenis = "Pilihan",
                        dosen = "Budi Santoso, M.Kom",
                        kelas = "A",
                        slotTerisi = 5,
                        slotTotal = 20
                    ),
                    MatkulModel(
                        id = "IF506",
                        kode = "IF506",
                        nama = "Machine Learning",
                        sks = 3,
                        semester = "5",
                        jenis = "Pilihan",
                        prasyarat = "IF402",
                        dosen = "Cahya W., M.Kom",
                        kelas = "B",
                        slotTerisi = 18,
                        slotTotal = 28
                    ),
                    MatkulModel(
                        id = "KU501",
                        kode = "KU501",
                        nama = "Kewirausahaan",
                        sks = 2,
                        semester = "5",
                        jenis = "Wajib",
                        dosen = "Isnavat, M.T",
                        kelas = "Reguler",
                        slotTerisi = 22,
                        slotTotal = 30
                    ),
                    MatkulModel(
                        id = "IF507",
                        kode = "IF507",
                        nama = "Keamanan Jaringan",
                        sks = 3,
                        semester = "5",
                        jenis = "Pilihan",
                        dosen = "Diana P., M.T",
                        kelas = "A",
                        slotTerisi = 12,
                        slotTotal = 28
                    ),
                    MatkulModel(
                        id = "IF508",
                        kode = "IF508",
                        nama = "Data Mining",
                        sks = 3,
                        semester = "5",
                        jenis = "Pilihan",
                        dosen = "Eko S., M.Kom",
                        kelas = "C",
                        slotTerisi = 6,
                        slotTotal = 25
                    ),
                    MatkulModel(
                        id = "IF509",
                        kode = "IF509",
                        nama = "Cloud Computing",
                        sks = 3,
                        semester = "5",
                        jenis = "Pilihan",
                        dosen = "Fajar R., M.T",
                        kelas = "B",
                        slotTerisi = 20,
                        slotTotal = 28
                    )
                )
            )
        }

        // Untuk demo, tambah juga data untuk semester lain
        if (semesterAktif == 3) {
            daftarMatkul.addAll(
                listOf(
                    MatkulModel(
                        id = "IF301",
                        kode = "IF301",
                        nama = "Struktur Data",
                        sks = 3,
                        semester = "3",
                        jenis = "Wajib",
                        dosen = "Gina M., M.Kom",
                        kelas = "A",
                        slotTerisi = 24,
                        slotTotal = 28
                    ),
                    MatkulModel(
                        id = "IF302",
                        kode = "IF302",
                        nama = "Basis Data",
                        sks = 3,
                        semester = "3",
                        jenis = "Wajib",
                        dosen = "Hadi S., M.T",
                        kelas = "B",
                        slotTerisi = 19,
                        slotTotal = 28
                    ),
                    MatkulModel(
                        id = "IF303",
                        kode = "IF303",
                        nama = "Algoritma Pemrograman",
                        sks = 3,
                        semester = "3",
                        jenis = "Wajib",
                        dosen = "Indra W., M.Kom",
                        kelas = "A",
                        slotTerisi = 26,
                        slotTotal = 30
                    )
                )
            )
        }
    }

    private fun populateTable() {
        tableMatkul.removeAllViews()
        addTableHeader()

        if (daftarMatkul.isEmpty()) {
            tvEmptyMatkul.visibility = View.VISIBLE
            cardTable.visibility = View.GONE
            return
        }

        tvEmptyMatkul.visibility = View.GONE
        cardTable.visibility = View.VISIBLE

        daftarMatkul.forEachIndexed { index, matkul ->
            addMatkulRow(index, matkul)
        }
    }

    private fun addTableHeader() {
        val headerRow = TableRow(this)
        headerRow.setBackgroundColor(ContextCompat.getColor(this, R.color.lumina_accent))
        headerRow.setPadding(0, dpToPx(12), 0, dpToPx(12))

        val headers = arrayOf(
            "No", "Kode", "Mata Kuliah", "SKS", "Jenis", "Dosen", "Kelas", "Slot", "Prasyarat", "Aksi"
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

        tableMatkul.addView(headerRow)
    }

    private fun addMatkulRow(index: Int, matkul: MatkulModel) {
        val row = TableRow(this)
        row.setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))

        row.setBackgroundColor(
            ContextCompat.getColor(
                this,
                if (index % 2 == 0) R.color.white else R.color.background_utama
            )
        )

        // No
        addTextCell((index + 1).toString(), row, true)

        // Kode Matkul
        addTextCell(matkul.kode, row, true)

        // Nama Matkul
        addTextCell(matkul.nama, row, false)

        // SKS
        addTextCell(matkul.sks.toString(), row, true)

        // Jenis
        addTextCell(matkul.jenis, row, true)

        // Dosen
        addTextCell(matkul.dosen, row, false)

        // Kelas
        addTextCell(matkul.kelas, row, true)

        // Slot (format: 11/28)
        val slotText = "${matkul.slotTerisi}/${matkul.slotTotal}"
        addTextCell(slotText, row, true)

        // Prasyarat
        addTextCell(matkul.prasyarat ?: "-", row, true)

        // Tombol Aksi
        row.addView(createTambahButton(matkul))

        tableMatkul.addView(row)
    }

    private fun addTextCell(text: String, row: TableRow, center: Boolean) {
        val tv = TextView(this)
        tv.text = text
        tv.textSize = 11f  // Perkecil sedikit karena banyak kolom
        tv.setTextColor(ContextCompat.getColor(this, R.color.teks_utama))
        tv.setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4)) // Kurangi padding
        tv.gravity =
            if (center) android.view.Gravity.CENTER
            else android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
        tv.maxLines = 1
        tv.ellipsize = android.text.TextUtils.TruncateAt.END
        row.addView(tv)
    }

    private fun createTambahButton(matkul: MatkulModel): Button {
        val button = Button(this)
        val sudahDipilih = matkulTerpilih.any { it.id == matkul.id }
        val slotPenuh = matkul.slotTerisi >= matkul.slotTotal

        // Atur teks dan styling berdasarkan kondisi
        if (sudahDipilih) {
            button.text = "✓ Terpilih"
            button.setTextColor(ContextCompat.getColor(this, R.color.white))

            // Gunakan selector_ultimate_secondary
            button.setBackgroundResource(R.color.nilai_bagus)
            button.isEnabled = false
        } else if (slotPenuh) {
            button.text = "Penuh"
            button.setTextColor(ContextCompat.getColor(this, R.color.white))

            // Buat background untuk status penuh
            val bgFull = android.graphics.drawable.GradientDrawable().apply {
                setColor(ContextCompat.getColor(this@TambahKrsActivity, R.color.nilai_kurang))
                cornerRadius = dpToPx(4).toFloat()
            }
            button.background = bgFull
            button.isEnabled = false
        } else {
            button.text = "Tambah"
            button.setTextColor(ContextCompat.getColor(this, R.color.white))

            // Gunakan selector_ultimate_primary
            button.setBackgroundResource(R.drawable.selector_ultimate_primary)
            button.isEnabled = true
        }

        // ===== PERKECIL UKURAN & TAMBAH ANIMATOR =====
        button.textSize = 9f  // Lebih kecil
        button.setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3)) // Padding lebih kecil
        button.minHeight = 0  // Hilangkan minHeight default
        button.minWidth = 0   // Hilangkan minWidth default

        // Tambah animator button press
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                val animator = android.animation.AnimatorInflater.loadStateListAnimator(
                    this,
                    R.animator.anim_button_press
                )
                button.stateListAnimator = animator
            }
        } catch (e: Exception) {
            // Jika animator tidak ada, skip saja
            e.printStackTrace()
        }

        // Click listener
        button.setOnClickListener {
            if (!sudahDipilih && !slotPenuh) {
                matkulTerpilih.add(matkul)
                totalSksTerpilih += matkul.sks
                updateTotalSks()
                populateTable() // Refresh table untuk update tombol

                Toast.makeText(this,
                    "${matkul.nama} ditambahkan (Slot: ${matkul.slotTerisi + 1}/${matkul.slotTotal})",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Set layout params dengan ukuran fixed yang lebih kecil
        val params = TableRow.LayoutParams(
            dpToPx(65),  // Lebar fixed lebih kecil
            dpToPx(28)   // Tinggi fixed lebih kecil
        )
        params.gravity = android.view.Gravity.CENTER
        params.setMargins(dpToPx(3), 0, dpToPx(3), 0) // Margin kecil
        button.layoutParams = params

        return button
    }

    private fun updateTotalSks() {
        tvTotalSksTerpilih.text = "$totalSksTerpilih"
    }

    // Fungsi helper untuk generate data dummy
    private fun getRandomHari(): String {
        val hari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat")
        return hari.random()
    }

    private fun getRandomJam(): String {
        val jam = listOf(
            "08:00-09:40",
            "10:00-11:40",
            "13:00-14:40",
            "15:00-16:40",
            "19:00-20:40"
        )
        return jam.random()
    }

    private fun getRandomDosen(): String {
        val dosen = listOf(
            "Dr. Jumadil",
            "Subar, M.Kom",
            "Dr. M. Yusuf",
            "Isnavat, M.T",
            "Ahmad S.Kom",
            "Budi Santoso, M.Kom",
            "Cahya W., M.Kom",
            "Diana P., M.T"
        )
        return dosen.random()
    }

    private fun getRandomRuang(): String {
        val ruang = listOf("A301", "B201", "C101", "Lab 1", "Lab 2", "Lab 3", "Online", "D102")
        return ruang.random()
    }

    private fun getRandomKelas(): String {
        val kelas = listOf("A", "B", "C", "Reguler", "Karyawan", "Khusus")
        return kelas.random()
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()
}