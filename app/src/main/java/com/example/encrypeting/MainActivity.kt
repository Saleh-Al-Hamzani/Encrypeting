package com.example.encrypeting

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {

    private lateinit var button1: Button
    private lateinit var copybutton: Button
    private lateinit var textView1: TextView
    private lateinit var editText1: EditText
    private lateinit var editText2: EditText
    private lateinit var EncryptionBox: CheckBox
    private lateinit var DecryptionBox: CheckBox
    private lateinit var PlayFairbox: CheckBox
    private lateinit var Caesarbox: CheckBox
    private lateinit var playfair_Matrix: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Keep system icons bright and readable on a deep navy system bar.
        window.statusBarColor = Color.parseColor("#00131B")
        window.navigationBarColor = Color.parseColor("#00131B")
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        // Reserve the status/navigation bar areas so app content does not
        // draw underneath the clock, battery, or gesture/navigation area.
        val contentRoot = findViewById<ViewGroup>(android.R.id.content).getChildAt(0)
        val baseLeft = contentRoot.paddingLeft
        val baseTop = contentRoot.paddingTop
        val baseRight = contentRoot.paddingRight
        val baseBottom = contentRoot.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(contentRoot) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                baseLeft + bars.left,
                baseTop + bars.top,
                baseRight + bars.right,
                baseBottom + bars.bottom
            )
            insets
        }
        ViewCompat.requestApplyInsets(contentRoot)

        // Keep the existing view IDs from activity_main.xml.
        button1 = findViewById(R.id.button)
        copybutton = findViewById(R.id.copy_button)
        textView1 = findViewById(R.id.textView)
        editText1 = findViewById(R.id.editTextText)
        editText2 = findViewById(R.id.editTextText2)
        EncryptionBox = findViewById(R.id.EncryptionBox)
        DecryptionBox = findViewById(R.id.DecryptionBox)
        PlayFairbox = findViewById(R.id.PlayFairbox)
        Caesarbox = findViewById(R.id.Caesarbox)
        playfair_Matrix = findViewById(R.id.textView2)

        // Initial selections.
        EncryptionBox.isChecked = true
        DecryptionBox.isChecked = false
        Caesarbox.isChecked = true
        PlayFairbox.isChecked = false

        // Encryption and decryption are mutually exclusive.
        EncryptionBox.setOnCheckedChangeListener { _, checked ->
            if (checked) DecryptionBox.isChecked = false
            else if (!DecryptionBox.isChecked) EncryptionBox.isChecked = true
        }

        DecryptionBox.setOnCheckedChangeListener { _, checked ->
            if (checked) EncryptionBox.isChecked = false
            else if (!EncryptionBox.isChecked) DecryptionBox.isChecked = true
        }

        // Caesar and Playfair are mutually exclusive.
        Caesarbox.setOnCheckedChangeListener { _, checked ->
            if (checked) PlayFairbox.isChecked = false
            else if (!PlayFairbox.isChecked) Caesarbox.isChecked = true
        }

        PlayFairbox.setOnCheckedChangeListener { _, checked ->
            if (checked) Caesarbox.isChecked = false
            else if (!Caesarbox.isChecked) PlayFairbox.isChecked = true
        }

        button1.setOnClickListener {
            processInput()
        }

        copybutton.setOnClickListener {
            val result = textView1.text.toString()
            if (result.isBlank()) {
                showMessage("لا يوجد نص لنسخه")
            } else {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Result", result))
                showMessage("تم نسخ النص")
            }
        }
    }

    private fun processInput() {
        val input = editText1.text.toString()
        val key = editText2.text.toString()

        if (input.isBlank()) {
            showMessage("أدخل النص أولاً")
            editText1.requestFocus()
            return
        }

        if (!EncryptionBox.isChecked && !DecryptionBox.isChecked) {
            showMessage("اختر التشفير أو فك التشفير")
            return
        }

        if (!Caesarbox.isChecked && !PlayFairbox.isChecked) {
            showMessage("اختر Caesar أو Playfair")
            return
        }

        try {
            val result = when {
                Caesarbox.isChecked -> {
                    val shift = key.trim().toIntOrNull()
                    if (shift == null) {
                        showMessage("أدخل مفتاح Caesar كرقم صحيح")
                        return
                    }

                    if (EncryptionBox.isChecked) {
                        StringEncrpting(input, shift)
                    } else {
                        StringDecrpting(input, shift)
                    }
                }

                PlayFairbox.isChecked -> {
                    val matrix = MatrixCreate(key)
                    playfair_Matrix.text = formatMatrix(matrix)

                    if (EncryptionBox.isChecked) {
                        val prepared = PreparePlaintext(input)
                        playfairTransform(prepared, matrix, encrypt = true)
                    } else {
                        val ciphertext = normalizePlayfairText(input)
                        if (ciphertext.isEmpty()) {
                            showMessage("أدخل نصاً إنجليزياً صالحاً لفك التشفير")
                            return
                        }
                        if (ciphertext.length % 2 != 0) {
                            showMessage("نص Playfair المشفر يجب أن يحتوي على عدد زوجي من الأحرف")
                            return
                        }
                        playfairTransform(ciphertext, matrix, encrypt = false)
                    }
                }

                else -> {
                    showMessage("اختر طريقة التشفير")
                    return
                }
            }

            textView1.text = result
        } catch (exception: Exception) {
            // Prevent malformed input from crashing the Activity.
            showMessage("تعذر تنفيذ العملية: ${exception.localizedMessage ?: "تحقق من المدخلات"}")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun formatMatrix(matrix: Array<Array<Char?>>): String {
        return buildString {
            append("Key Matrix:")
            for (row in matrix) {
                append('\n')
                append(row.joinToString(" ") { it?.toString() ?: "" })
            }
        }
    }

    /**
     * Playfair preprocessing:
     * - keeps English letters only
     * - converts J to I
     * - splits repeated letters into separate pairs using X (or Q when needed)
     * - pads a final single character
     */
    fun PreparePlaintext(input: String): String {
        val cleaned = normalizePlayfairText(input)
        if (cleaned.isEmpty()) return ""

        val prepared = StringBuilder()
        var index = 0

        while (index < cleaned.length) {
            val first = cleaned[index]
            val second = cleaned.getOrNull(index + 1)

            if (second == null) {
                prepared.append(first)
                prepared.append(if (first == 'x') 'q' else 'x')
                index++
            } else if (first == second) {
                prepared.append(first)
                prepared.append(if (first == 'x') 'q' else 'x')
                index++
            } else {
                prepared.append(first)
                prepared.append(second)
                index += 2
            }
        }

        return prepared.toString()
    }

    private fun normalizePlayfairText(input: String): String {
        return input.lowercase()
            .filter { it in 'a'..'z' }
            .replace('j', 'i')
    }

    fun removeDuplicateLetters(input: String): String {
        return normalizePlayfairText(input).toList().distinct().joinToString("")
    }

    fun MatrixCreate(Key: String): Array<Array<Char?>> {
        val alphabet = "abcdefghiklmnopqrstuvwxyz" // I/J share one cell.
        val key = removeDuplicateLetters(Key)
        val sequence = (key + alphabet).toList().distinct().filter { it in alphabet }

        return Array(5) { row ->
            Array<Char?>(5) { column ->
                sequence[row * 5 + column]
            }
        }
    }

    private fun findPosition(
        matrix: Array<Array<Char?>>,
        character: Char
    ): Pair<Int, Int>? {
        for (row in matrix.indices) {
            for (column in matrix[row].indices) {
                if (matrix[row][column] == character) {
                    return row to column
                }
            }
        }
        return null
    }

    fun arraysearchencryption(
        arr2d: Array<Array<Char?>>,
        ciphertext: String
    ): String? {
        if (ciphertext.length != 2) return null

        val first = findPosition(arr2d, ciphertext[0]) ?: return null
        val second = findPosition(arr2d, ciphertext[1]) ?: return null

        val (firstRow, firstColumn) = first
        val (secondRow, secondColumn) = second

        return when {
            firstRow == secondRow -> buildString {
                append(arr2d[firstRow][(firstColumn + 1) % 5])
                append(arr2d[secondRow][(secondColumn + 1) % 5])
            }

            firstColumn == secondColumn -> buildString {
                append(arr2d[(firstRow + 1) % 5][firstColumn])
                append(arr2d[(secondRow + 1) % 5][secondColumn])
            }

            else -> buildString {
                append(arr2d[firstRow][secondColumn])
                append(arr2d[secondRow][firstColumn])
            }
        }
    }

    fun arraySearchDecryption(
        arr2d: Array<Array<Char?>>,
        ciphertext: String
    ): String? {
        if (ciphertext.length != 2) return null

        val first = findPosition(arr2d, ciphertext[0]) ?: return null
        val second = findPosition(arr2d, ciphertext[1]) ?: return null

        val (firstRow, firstColumn) = first
        val (secondRow, secondColumn) = second

        return when {
            firstRow == secondRow -> buildString {
                append(arr2d[firstRow][(firstColumn + 4) % 5])
                append(arr2d[secondRow][(secondColumn + 4) % 5])
            }

            firstColumn == secondColumn -> buildString {
                append(arr2d[(firstRow + 4) % 5][firstColumn])
                append(arr2d[(secondRow + 4) % 5][secondColumn])
            }

            else -> buildString {
                append(arr2d[firstRow][secondColumn])
                append(arr2d[secondRow][firstColumn])
            }
        }
    }

    private fun playfairTransform(
        text: String,
        matrix: Array<Array<Char?>>,
        encrypt: Boolean
    ): String {
        if (text.length % 2 != 0) {
            throw IllegalArgumentException("Playfair text length must be even")
        }

        val output = StringBuilder(text.length)
        for (index in text.indices step 2) {
            val pair = text.substring(index, index + 2)
            val transformed = if (encrypt) {
                arraysearchencryption(matrix, pair)
            } else {
                arraySearchDecryption(matrix, pair)
            } ?: throw IllegalArgumentException("حرف غير موجود في مصفوفة Playfair")

            output.append(transformed)
        }
        return output.toString()
    }

    fun LetterIndex(letter: Char): Int {
        val normalized = letter.lowercaseChar().let { if (it == 'j') 'i' else it }
        return "abcdefghiklmnopqrstuvwxyz".indexOf(normalized)
    }

    fun StringEncrpting(text: String, shifNumber: Int): String {
        return caesarTransform(text, shifNumber)
    }

    fun StringDecrpting(text: String, shifNumber: Int): String {
        return caesarTransform(text, -shifNumber)
    }

    private fun caesarTransform(text: String, shift: Int): String {
        val normalizedShift = ((shift % 26) + 26) % 26
        return buildString(text.length) {
            for (character in text) {
                when (character) {
                    in 'a'..'z' -> append(
                        'a' + ((character - 'a' + normalizedShift) % 26)
                    )
                    in 'A'..'Z' -> append(
                        'A' + ((character - 'A' + normalizedShift) % 26)
                    )
                    else -> append(character)
                }
            }
        }
    }

    fun CharEncrpting(chr: Char, shifNumber: Int): Char {
        return caesarTransform(chr.toString(), shifNumber).first()
    }

    fun CharDecrpting(chr: Char, shifNumber: Int): Char {
        return caesarTransform(chr.toString(), -shifNumber).first()
    }

    fun CharToNumber(chr: Char): Int {
        return when (chr.lowercaseChar()) {
            in 'a'..'z' -> chr.lowercaseChar() - 'a'
            else -> -1
        }
    }

    fun NumberToChar(Num: Int): Char {
        return 'a' + (((Num % 26) + 26) % 26)
    }
}
