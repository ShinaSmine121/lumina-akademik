package com.yura.lumina

data class MatkulModel(
    val id: String,
    val kode: String,
    val nama: String,
    val sks: Int,
    val semester: String,
    val jenis: String, // "Wajib" atau "Pilihan"
    val prasyarat: String? = null,
    val dosen: String = "", // Tambahkan ini
    val kelas: String = "", // Tambahkan ini
    val slotTerisi: Int = 0, // Tambahkan ini
    val slotTotal: Int = 28 // Tambahkan ini
) {
    // Function untuk mendapatkan format slot
    fun getSlotFormat(): String = "$slotTerisi/$slotTotal"
}