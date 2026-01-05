package com.yura.lumina.ui.academic

data class AcademicUiModel(
    val no: String,
    val mataKuliah: String,
    val sks: String,

    // Informasi umum
    val dosen: String? = null,
    val semester: String? = null,

    // Informasi nilai
    val nilaiAngka: String? = null,
    val nilaiHuruf: String? = null,
    val mutu: String? = null,

    // Informasi jadwal
    val hari: String? = null,
    val jam: String? = null,
    val ruang: String? = null,
    val kelas: String? = null
)
