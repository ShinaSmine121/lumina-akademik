package com.yura.lumina

data class KhsModel(
    val id: Int,
    val kodeMk: String,
    val mataKuliah: String,
    val sks: Int,
    val semester: Int,
    val nilaiAngka: Double,
    val nilaiHuruf: String,
    val mutu: Double,
    val dosen: String,
    val tahunAjaran: String
) {

    // Constructor alternatif tanpa id
    constructor(
        kodeMk: String,
        mataKuliah: String,
        sks: Int,
        semester: Int,
        nilaiAngka: Double,
        nilaiHuruf: String,
        mutu: Double,
        dosen: String,
        tahunAjaran: String
    ) : this(
        0,
        kodeMk,
        mataKuliah,
        sks,
        semester,
        nilaiAngka,
        nilaiHuruf,
        mutu,
        dosen,
        tahunAjaran
    )

    // Hitung bobot (sks * mutu)
    fun hitungBobot(): Double = sks * mutu
}

// Data class untuk header KHS (identitas mahasiswa)
data class KhsHeader(
    val nama: String,
    val nim: String,
    val programStudi: String,
    val semesterAktif: String, // Contoh: "Semester 5"
    val ipSemester: Double,
    val ipk: Double,
    val sksSemester: Int,
    val sksTotal: Int,
    val tahunAjaran: String,   // Contoh: "2024/2025"
    val tanggalCetak: String = ""
)
