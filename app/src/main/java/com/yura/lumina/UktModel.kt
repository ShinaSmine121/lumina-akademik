package com.yura.lumina

data class UktModel(
    val id: String,
    val periode: String,           // Contoh: "2024/2025 Semester 5"
    val batasPembayaran: String,   // Format: "dd MMMM yyyy"
    val status: String,            // "Lunas", "Belum Bayar", "Pending"
    val jumlahTagihan: String,     // Format: "Rp 5.000.000"
    val bank: String,              // Contoh: "BNI", "Mandiri", "BRI"
    val virtualAccount: String,    // Nomor VA
    val tanggalPembayaran: String? = null, // Hanya jika sudah bayar
    val statusVa: String? = null           // "Aktif", "Kadaluarsa"
) {
    // Helper untuk warna status
    fun getStatusColor(): Int {
        return when (status) {
            "Lunas" -> R.color.lumina_secondary
            "Belum Bayar" -> R.color.nilai_kurang
            "Pending" -> R.color.warning_yellow
            else -> R.color.teks_secondary
        }
    }
}