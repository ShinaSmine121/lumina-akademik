package com.yura.lumina

// Model untuk header KHS PDF
data class KhsPdfHeader(
    val nama: String,
    val nim: String,
    val programStudi: String,
    val semesterAktif: String,
    val tahunAjaran: String,
    val ipSemester: Double,
    val ipk: Double,
    val sksSemester: Int,
    val sksTotal: Int
)

// Model untuk item KHS PDF
data class KhsPdfItem(
    val no: Int,
    val kodeMk: String,
    val mataKuliah: String,
    val sks: Int,
    val nilaiAngka: Double,
    val nilaiHuruf: String,
    val mutu: Double,
    val dosen: String
)