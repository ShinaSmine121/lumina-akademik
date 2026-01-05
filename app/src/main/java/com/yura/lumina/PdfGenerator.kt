package com.yura.lumina

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class PdfGenerator(private val context: Context) {

    companion object {
        private const val MARGIN = 50f
        private const val TITLE_SIZE = 24f
        private const val HEADER_SIZE = 14f
        private const val CONTENT_SIZE = 10f
        private const val ROW_HEIGHT = 40f
    }

    fun generateKrsPdf(
        krsList: List<KrsModel>,
        semester: Int,
        namaMahasiswa: String,
        nim: String,
        prodi: String
    ): File? {
        try {
            // 1. Create PDF Document
            val document = PdfDocument()

            // 2. Create Page
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            var page = document.startPage(pageInfo)
            var canvas = page.canvas
            val paint = Paint()

            // 3. Set Background Color
            canvas.drawColor(Color.WHITE)

            var yPosition = MARGIN

            // 4. Draw Header Institution
            paint.color = Color.BLACK
            paint.textSize = 16f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("UNIVERSITAS LUMINA", MARGIN, yPosition, paint)

            yPosition += 30

            // 5. Draw Title
            paint.textSize = TITLE_SIZE
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("KARTU RENCANA STUDI (KRS)", MARGIN, yPosition, paint)

            yPosition += 40

            // 6. Draw Semester Info
            paint.textSize = HEADER_SIZE
            paint.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("SEMESTER $semester", MARGIN, yPosition, paint)

            yPosition += 30

            // 7. Draw Student Info
            paint.textSize = CONTENT_SIZE
            paint.typeface = Typeface.DEFAULT

            val studentInfo = listOf(
                "Nama Mahasiswa: $namaMahasiswa",
                "NIM: $nim",
                "Program Studi: $prodi"
            )

            studentInfo.forEach { info ->
                canvas.drawText(info, MARGIN, yPosition, paint)
                yPosition += 20
            }

            yPosition += 20

            // 8. Draw Table Header
            drawTableHeader(canvas, yPosition, paint)
            yPosition += ROW_HEIGHT

            // 9. Draw KRS Items
            var totalSks = 0
            krsList.forEachIndexed { index, krs ->
                if (yPosition > 700) { // If near bottom, create new page
                    document.finishPage(page)
                    val newPageInfo = PdfDocument.PageInfo.Builder(595, 842, document.pages.size + 1).create()
                    val newPage = document.startPage(newPageInfo)
                    val newCanvas = newPage.canvas
                    newCanvas.drawColor(Color.WHITE)

                    // Draw header on new page
                    paint.textSize = HEADER_SIZE
                    paint.typeface = Typeface.DEFAULT_BOLD
                    newCanvas.drawText("KARTU RENCANA STUDI (KRS) - Lanjutan", MARGIN, MARGIN, paint)

                    yPosition = MARGIN + 40
                    drawTableHeader(newCanvas, yPosition, paint)
                    yPosition += ROW_HEIGHT
                    canvas = newCanvas
                    page = newPage
                }

                drawTableRow(canvas, index + 1, krs, yPosition, paint)
                yPosition += ROW_HEIGHT
                totalSks += krs.sks.toIntOrNull() ?: 0
            }

            // 10. Draw Total SKS
            yPosition += 20
            paint.textSize = HEADER_SIZE
            paint.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("TOTAL SKS: $totalSks", MARGIN, yPosition, paint)

            yPosition += 30

            // 11. Draw Footer
            val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
            val currentDate = dateFormat.format(Date())

            paint.textSize = CONTENT_SIZE
            paint.typeface = Typeface.DEFAULT
            canvas.drawText("Tanggal Cetak: $currentDate", MARGIN, yPosition, paint)

            yPosition += 20
            canvas.drawText("Tanda Tangan Mahasiswa:", MARGIN, yPosition, paint)

            yPosition += 40
            canvas.drawText("_________________________", MARGIN, yPosition, paint)

            yPosition += 20
            canvas.drawText("($namaMahasiswa)", MARGIN + 50, yPosition, paint)

            // 12. Finish and save
            document.finishPage(page)

            // Create file name
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "KRS_S${semester}_${nim}_$timestamp.pdf"

            // Save to Downloads folder
            val file = getOutputFile(fileName)
            val fos = FileOutputStream(file)
            document.writeTo(fos)
            document.close()
            fos.close()

            return file

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal membuat PDF: ${e.message}", Toast.LENGTH_SHORT).show()
            return null
        }
    }

    private fun drawTableHeader(canvas: Canvas, y: Float, paint: Paint) {
        paint.color = Color.LTGRAY
        canvas.drawRect(MARGIN, y - 25, 545f, y + 15, paint)

        paint.color = Color.BLACK
        paint.textSize = CONTENT_SIZE
        paint.typeface = Typeface.DEFAULT_BOLD

        val headers = arrayOf("No", "Mata Kuliah", "SKS", "Hari", "Jam", "Dosen", "Ruang")
        val columnWidths = floatArrayOf(30f, 150f, 30f, 60f, 80f, 120f, 60f)

        var xPosition = MARGIN + 5
        headers.forEachIndexed { index, header ->
            canvas.drawText(header, xPosition, y, paint)
            xPosition += columnWidths[index]
        }
    }

    private fun drawTableRow(
        canvas: Canvas,
        no: Int,
        krs: KrsModel,
        y: Float,
        paint: Paint
    ) {
        paint.color = Color.BLACK
        paint.textSize = CONTENT_SIZE
        paint.typeface = Typeface.DEFAULT

        val columns = arrayOf(
            no.toString(),
            krs.matkul,
            krs.sks,
            krs.hari,
            krs.jam,
            krs.dosen,
            krs.ruang
        )

        val columnWidths = floatArrayOf(30f, 150f, 30f, 60f, 80f, 120f, 60f)

        var xPosition = MARGIN + 5
        columns.forEachIndexed { index, text ->
            canvas.drawText(text, xPosition, y, paint)
            xPosition += columnWidths[index]
        }
    }

    private fun getOutputFile(fileName: String): File {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // For Android 10+
            File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
                fileName
            )
        } else {
            // For older versions
            File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                fileName
            )
        }
    }
}