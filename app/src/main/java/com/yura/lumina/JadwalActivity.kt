package com.yura.lumina

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class JadwalActivity : AppCompatActivity() {

    // UI Components
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var btnMenu: ImageView
    private lateinit var tvDateInfo: TextView
    private lateinit var cardToday: CardView
    private lateinit var cardTomorrow: CardView
    private lateinit var cardUpcoming: CardView
    private lateinit var tvTodayCount: TextView
    private lateinit var tvTomorrowCount: TextView
    private lateinit var tvEmptyToday: TextView
    private lateinit var tvEmptyTomorrow: TextView
    private lateinit var containerToday: LinearLayout
    private lateinit var containerTomorrow: LinearLayout
    private lateinit var containerUpcoming: LinearLayout
    private lateinit var tvUpcomingCount: TextView
    private lateinit var btnRefresh: ImageView
    private lateinit var mainContent: LinearLayout // Untuk scroll utama

    // Data
    private val jadwalList = mutableListOf<JadwalModel>()
    private var todayIndex = 1
    private var tomorrowIndex = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jadwal)

        initViews()
        setupClickListeners()
        setupNavigation()
        calculateDayIndices()
        loadJadwalFromKrs()
        setupDateInfo()
        displayJadwal()
    }

    private fun initViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        navView = findViewById(R.id.navView)
        btnMenu = findViewById(R.id.btnMenu)
        tvDateInfo = findViewById(R.id.tvDateInfo)
        cardToday = findViewById(R.id.cardToday)
        btnRefresh = findViewById(R.id.btnRefresh)
        cardTomorrow = findViewById(R.id.cardTomorrow)
        cardUpcoming = findViewById(R.id.cardUpcoming)
        tvTodayCount = findViewById(R.id.tvTodayCount)
        tvTomorrowCount = findViewById(R.id.tvTomorrowCount)
        tvEmptyToday = findViewById(R.id.tvEmptyToday)
        tvEmptyTomorrow = findViewById(R.id.tvEmptyTomorrow)
        containerToday = findViewById(R.id.containerToday)
        containerTomorrow = findViewById(R.id.containerTomorrow)
        containerUpcoming = findViewById(R.id.containerUpcoming)
        tvUpcomingCount = findViewById(R.id.tvUpcomingCount)
    }

    private fun setupClickListeners() {
        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        btnRefresh.setOnClickListener {
            loadJadwalFromKrs()
            displayJadwal()
            Toast.makeText(this, "Jadwal diperbarui", Toast.LENGTH_SHORT).show()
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
                    // Sudah di halaman jadwal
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

    private fun calculateDayIndices() {
        val calendar = Calendar.getInstance()

        // Get current day of week (Calendar.SUNDAY = 1, Calendar.MONDAY = 2, etc.)
        val currentDay = calendar.get(Calendar.DAY_OF_WEEK)

        // Convert to our system (Minggu=1, Senin=2, Selasa=3, Rabu=4, Kamis=5, Jumat=6, Sabtu=7)
        todayIndex = when (currentDay) {
            Calendar.SUNDAY -> 1    // Minggu
            Calendar.MONDAY -> 2    // Senin
            Calendar.TUESDAY -> 3   // Selasa
            Calendar.WEDNESDAY -> 4 // Rabu
            Calendar.THURSDAY -> 5  // Kamis
            Calendar.FRIDAY -> 6    // Jumat
            Calendar.SATURDAY -> 7  // Sabtu
            else -> 1  // Default to Minggu
        }

        // Calculate tomorrow (7 hari penuh)
        tomorrowIndex = if (todayIndex == 7) {
            1 // Jika hari ini Sabtu, besok Minggu
        } else {
            todayIndex + 1
        }
    }

    private fun loadJadwalFromKrs() {
        jadwalList.clear()

        // Load data dari SharedPreferences KRS
        val prefs = getSharedPreferences("krs_prefs", MODE_PRIVATE)
        val json = prefs.getString("krs_data", null)

        if (json != null && json.isNotEmpty()) {
            try {
                val type = object : TypeToken<MutableList<KrsModel>>() {}.type
                val krsList: MutableList<KrsModel> = Gson().fromJson(json, type)

                if (krsList.isNotEmpty()) {
                    // Konversi KrsModel ke JadwalModel
                    krsList.forEach { krs ->
                        val jadwal = JadwalModel(
                            id = krs.id,
                            matkul = krs.matkul,
                            sks = krs.sks,
                            hari = krs.hari,
                            jam = krs.jam,
                            dosen = krs.dosen,
                            ruang = krs.ruang,
                            kelas = krs.kelas,
                            jenis = krs.jenis,
                            semester = krs.semester,
                            hariIndex = JadwalModel.getHariIndex(krs.hari)
                        )
                        jadwalList.add(jadwal)
                    }

                    // Sort by hariIndex then jam
                    jadwalList.sortWith(compareBy({ it.hariIndex }, { it.jam }))

                    Toast.makeText(this, "Jadwal diambil dari KRS Anda", Toast.LENGTH_SHORT).show()
                } else {
                    loadDummyJadwalForDemo()
                    Toast.makeText(this, "Menggunakan data demo (KRS kosong)", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                loadDummyJadwalForDemo()
                Toast.makeText(this, "Error, menggunakan data demo", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Jika tidak ada data KRS sama sekali
            loadDummyJadwalForDemo()
            Toast.makeText(this, "KRS kosong, menggunakan data demo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadDummyJadwalForDemo() {
        // Dummy data yang meniru format KRS (untuk demo jika KRS kosong)
        jadwalList.addAll(
            listOf(
                JadwalModel(
                    id = "1",
                    matkul = "Pemrograman Mobile",
                    sks = "3",
                    hari = "Senin",
                    jam = "08:00-10:30",
                    dosen = "Dr. Jumadil",
                    ruang = "Lab 2",
                    kelas = "A",
                    jenis = "Praktikum",
                    semester = "5",
                    hariIndex = 2 // Senin = 2
                ),
                JadwalModel(
                    id = "2",
                    matkul = "Big Data Analytics",
                    sks = "3",
                    hari = "Senin",
                    jam = "13:00-14:40",
                    dosen = "Subar, M.Kom",
                    ruang = "A301",
                    kelas = "B",
                    jenis = "Teori",
                    semester = "5",
                    hariIndex = 2 // Senin = 2
                ),
                JadwalModel(
                    id = "3",
                    matkul = "Sistem Pendukung Keputusan",
                    sks = "3",
                    hari = "Selasa",
                    jam = "10:00-11:40",
                    dosen = "Dr. M. Yusuf",
                    ruang = "B201",
                    kelas = "A",
                    jenis = "Teori",
                    semester = "5",
                    hariIndex = 3 // Selasa = 3
                ),
                JadwalModel(
                    id = "4",
                    matkul = "Kewirausahaan",
                    sks = "2",
                    hari = "Rabu",
                    jam = "08:00-09:40",
                    dosen = "Isnavat, M.T",
                    ruang = "C101",
                    kelas = "A",
                    jenis = "Teori",
                    semester = "5",
                    hariIndex = 4 // Rabu = 4
                ),
                JadwalModel(
                    id = "5",
                    matkul = "Machine Learning",
                    sks = "3",
                    hari = "Kamis",
                    jam = "13:00-14:40",
                    dosen = "Ahmad S.Kom",
                    ruang = "Lab 1",
                    kelas = "A",
                    jenis = "Praktikum",
                    semester = "5",
                    hariIndex = 5 // Kamis = 5
                ),
                JadwalModel(
                    id = "6",
                    matkul = "Keamanan Jaringan",
                    sks = "3",
                    hari = "Jumat",
                    jam = "10:00-11:40",
                    dosen = "Diana P., M.T",
                    ruang = "A301",
                    kelas = "A",
                    jenis = "Teori",
                    semester = "5",
                    hariIndex = 6 // Jumat = 6
                ),
                // Contoh untuk Sabtu dan Minggu
                JadwalModel(
                    id = "7",
                    matkul = "Kuliah Umum",
                    sks = "2",
                    hari = "Sabtu",
                    jam = "09:00-11:00",
                    dosen = "Prof. Ahmad",
                    ruang = "Auditorium",
                    kelas = "Umum",
                    jenis = "Seminar",
                    semester = "5",
                    hariIndex = 7 // Sabtu = 7
                ),
                JadwalModel(
                    id = "8",
                    matkul = "E-Learning",
                    sks = "1",
                    hari = "Minggu",
                    jam = "Flexible",
                    dosen = "Dosen Online",
                    ruang = "Platform",
                    kelas = "Online",
                    jenis = "Online",
                    semester = "5",
                    hariIndex = 1 // Minggu = 1
                )
            )
        )

        // Sort by hariIndex then jam
        jadwalList.sortWith(compareBy({ it.hariIndex }, { it.jam }))
    }

    private fun setupDateInfo() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
        val todayFormatted = dateFormat.format(calendar.time)

        // Get tomorrow's date for info
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrowFormatted = dateFormat.format(calendar.time)

        val hariIni = JadwalModel.getHariName(todayIndex)
        val besok = JadwalModel.getHariName(tomorrowIndex)

        tvDateInfo.text = "$hariIni\n$todayFormatted\n\nBesok: $besok"
    }

    private fun displayJadwal() {
        // Clear containers
        containerToday.removeAllViews()
        containerTomorrow.removeAllViews()
        containerUpcoming.removeAllViews()

        // Filter jadwal untuk hari ini
        val todayJadwal = jadwalList.filter { it.hariIndex == todayIndex }

        // Filter jadwal untuk besok
        val tomorrowJadwal = jadwalList.filter { it.hariIndex == tomorrowIndex }

        // Filter jadwal untuk hari-hari mendatang (setelah besok)
        val upcomingJadwal = jadwalList.filter {
            val dayIndex = it.hariIndex
            // Hari setelah besok (termasuk hari sebelumnya jika sudah lewat)
            (dayIndex > tomorrowIndex && dayIndex <= 7) ||
                    (dayIndex < todayIndex && dayIndex >= 1) && dayIndex != todayIndex
        }.sortedBy { it.hariIndex }

        // Display today's schedule
        if (todayJadwal.isNotEmpty()) {
            tvEmptyToday.visibility = View.GONE
            tvTodayCount.text = "${todayJadwal.size} Matkul"

            todayJadwal.forEach { jadwal ->
                containerToday.addView(createJadwalItemView(jadwal, true))
            }
        } else {
            tvEmptyToday.visibility = View.VISIBLE
            tvTodayCount.text = "0 Matkul"
        }

        // Display tomorrow's schedule
        if (tomorrowJadwal.isNotEmpty()) {
            tvEmptyTomorrow.visibility = View.GONE
            tvTomorrowCount.text = "${tomorrowJadwal.size} Matkul"

            tomorrowJadwal.forEach { jadwal ->
                containerTomorrow.addView(createJadwalItemView(jadwal, false))
            }
        } else {
            tvEmptyTomorrow.visibility = View.VISIBLE
            tvTomorrowCount.text = "0 Matkul"
        }

        // Display upcoming schedule
        if (upcomingJadwal.isNotEmpty()) {
            tvUpcomingCount.text = "${upcomingJadwal.size} Matkul"
            val daysMap = mutableMapOf<Int, MutableList<JadwalModel>>()

            upcomingJadwal.forEach { jadwal ->
                if (!daysMap.containsKey(jadwal.hariIndex)) {
                    daysMap[jadwal.hariIndex] = mutableListOf()
                }
                daysMap[jadwal.hariIndex]?.add(jadwal)
            }

            daysMap.keys.sorted().forEach { dayIndex ->
                val dayName = JadwalModel.getHariName(dayIndex)
                addDayHeader(containerUpcoming, dayName)

                daysMap[dayIndex]?.forEach { jadwal ->
                    containerUpcoming.addView(createJadwalItemView(jadwal, false))
                }
            }
        } else {
            val tvEmpty = TextView(this).apply {
                text = "Tidak ada jadwal mendatang"
                textSize = 14f
                setTextColor(ContextCompat.getColor(this@JadwalActivity, R.color.teks_secondary))
                gravity = android.view.Gravity.CENTER
                setPadding(0, 40, 0, 40)
            }
            containerUpcoming.addView(tvEmpty)
        }
    }

    private fun createJadwalItemView(jadwal: JadwalModel, isToday: Boolean): View {
        val inflater = LayoutInflater.from(this)
        val itemView = inflater.inflate(R.layout.item_jadwal, containerToday, false)

        // Set data ke view
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvType: TextView = itemView.findViewById(R.id.tvType)
        val tvRoom: TextView = itemView.findViewById(R.id.tvRoom)
        val tvMatkul: TextView = itemView.findViewById(R.id.tvMatkul)
        val tvDosen: TextView = itemView.findViewById(R.id.tvDosen)
        val tvKelas: TextView = itemView.findViewById(R.id.tvKelas)
        val tvSks: TextView = itemView.findViewById(R.id.tvSks)
        val tvSemester: TextView = itemView.findViewById(R.id.tvSemester)

        tvTime.text = jadwal.jam
        tvType.text = jadwal.jenis
        tvRoom.text = jadwal.ruang
        tvMatkul.text = jadwal.matkul
        tvDosen.text = jadwal.dosen
        tvKelas.text = "Kelas ${jadwal.kelas}"
        tvSks.text = "${jadwal.sks} SKS"
        tvSemester.text = "Semester ${jadwal.semester}"

        // Set background based on type - gunakan drawable yang sudah dibuat
        val typeDrawable = when (jadwal.jenis.toLowerCase()) {
            "praktikum" -> R.drawable.bg_type_badge
            "teori" -> R.drawable.bg_time_badge  // Gunakan bg_time_badge untuk teori
            else -> R.drawable.bg_time_badge
        }

        tvType.background = ContextCompat.getDrawable(this, typeDrawable)

        // Jika hari ini, beri highlight khusus dengan border
        if (isToday) {
            itemView.background = ContextCompat.getDrawable(this, R.drawable.bg_today_highlight)
        } else {
            itemView.background = ContextCompat.getDrawable(this, R.drawable.bg_jadwal_upcoming)
        }

        return itemView
    }

    private fun addDayHeader(container: LinearLayout, dayName: String) {
        val inflater = LayoutInflater.from(this)
        val headerView = inflater.inflate(R.layout.item_day_header, container, false)

        val tvDayName: TextView = headerView.findViewById(R.id.tvDayName)
        tvDayName.text = dayName.uppercase(Locale.getDefault())

        container.addView(headerView)
    }

    override fun onBackPressed() {
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawerLayout)
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}