package com.yura.lumina

data class JadwalModel(
    val id: String,
    val matkul: String,
    val sks: String,
    val hari: String,
    val jam: String,
    val dosen: String,
    val ruang: String,
    val kelas: String,
    val jenis: String,
    val semester: String,
    val hariIndex: Int
) {
    companion object {
        fun getHariIndex(hari: String): Int {
            return when (hari.toLowerCase()) {
                "minggu" -> 1
                "senin" -> 2
                "selasa" -> 3
                "rabu" -> 4
                "kamis" -> 5
                "jumat" -> 6
                "sabtu" -> 7
                else -> 1
            }
        }

        fun getHariName(index: Int): String {
            return when (index) {
                1 -> "Minggu"
                2 -> "Senin"
                3 -> "Selasa"
                4 -> "Rabu"
                5 -> "Kamis"
                6 -> "Jumat"
                7 -> "Sabtu"
                else -> "Minggu"
            }
        }
    }
}