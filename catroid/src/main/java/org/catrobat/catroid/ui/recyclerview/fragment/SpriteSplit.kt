package org.catrobat.catroid.ui.recyclerview.fragment

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.text.InputType
import android.view.Menu
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import org.catrobat.catroid.common.LookData
import java.io.File

fun addSplitOption(menu: Menu, context: Context, item: LookData?, onFrame: (LookData) -> Unit) {
    menu.add("Dividir em quadros").setOnMenuItemClickListener {
        fun field(label: String) = EditText(context).apply {
            hint = label
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val columns = field("Colunas")
        val rows = field("Linhas")
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(columns)
            addView(rows)
        }
        AlertDialog.Builder(context)
            .setTitle("Dividir em quadros")
            .setView(layout)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Dividir") { _, _ ->
                try {
                    val look = item!!
                    val source: File = look.file!!
                    val sheet = BitmapFactory.decodeFile(source.absolutePath)!!
                    val c = columns.text.toString().toInt()
                    val r = rows.text.toString().toInt()
                    val w = sheet.width / c
                    val h = sheet.height / r
                    require(c * r <= 256 && w > 0 && h > 0)
                    val stamp = System.currentTimeMillis()
                    for (n in 0 until c * r) {
                        val frame = Bitmap.createBitmap(sheet, (n % c) * w, (n / c) * h, w, h)
                        val file = File(source.parentFile, "quadro_${stamp}_$n.png")
                        file.outputStream().use { frame.compress(Bitmap.CompressFormat.PNG, 100, it) }
                        onFrame(LookData("${look.name}_${n + 1}", file))
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Não deu para dividir a imagem", Toast.LENGTH_LONG).show()
                }
            }
            .show()
        true
    }
}
