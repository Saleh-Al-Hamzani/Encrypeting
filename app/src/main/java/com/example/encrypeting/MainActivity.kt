package com.example.encrypeting

import android.R.attr.label
import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge


class MainActivity : ComponentActivity() {
    @SuppressLint("SuspiciousIndentation", "MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        var button1: Button = findViewById(R.id.button)
        var copybutton: Button = findViewById(R.id.copy_button)
        var textView1: TextView = findViewById(R.id.textView)
        var editText1: EditText = findViewById(R.id.editTextText)
        var editText2: EditText = findViewById(R.id.editTextText2)
        var EncryptionBox: CheckBox = findViewById(R.id.EncryptionBox)
        var DecryptionBox: CheckBox = findViewById(R.id.DecryptionBox)
        var PlayFairbox: CheckBox = findViewById(R.id.PlayFairbox)
        var Caesarbox: CheckBox = findViewById(R.id.Caesarbox)
        var playfair_Matrix: TextView = findViewById(R.id.textView2)
        var PreparedPlaintext: String = ""
        var keyMatrix = Array(5) { arrayOfNulls<Char>(5) } // Initialize 5x5 array


        EncryptionBox.setChecked(true)
        EncryptionBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked)
                DecryptionBox.isChecked = false
        }

        DecryptionBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked)
                EncryptionBox.isChecked = false

        }
        DecryptionBox.setOnCheckedChangeListener() { _, isChecked ->
            if (isChecked)
                EncryptionBox.isChecked = false


        }
        Caesarbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked)
                PlayFairbox.isChecked = false

        }
        PlayFairbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked)
                Caesarbox.isChecked = false

        }
        button1.setOnClickListener {
            var text: String = editText1.text.toString().replace(" ", "")
            var FullyEncrpted: String = ""

            if (EncryptionBox.isChecked && Caesarbox.isChecked) {
                //Encryption
                FullyEncrpted = StringEncrpting(text, editText2.text.toString().toInt())
            } else if (DecryptionBox.isChecked && Caesarbox.isChecked) {
                //decryption
                FullyEncrpted = StringDecrpting(text, editText2.text.toString().toInt())
            }
            if (PlayFairbox.isChecked) {
                var key: String = removeDuplicateLetters(editText2.text.toString())  //key
                 keyMatrix = MatrixCreate(key)   //create matrix

                // to show MatrixCreate
                var s: String = "Key Matrix :"
                for (i in 0..4) {
                    s += "\n"
                    for (j in 0..4) {
                        s += " " + keyMatrix[i][j].toString()
                    }
                }
                playfair_Matrix.text = s

                PreparedPlaintext = PreparePlaintext(editText1.text.toString())
             }
            if (EncryptionBox.isChecked && PlayFairbox.isChecked) {
                for (i in 0 .. PreparedPlaintext.length step 2) {
                    if(i<=PreparedPlaintext.length-2) {
                        val digraph = PreparedPlaintext.substring(i, i + 2) // Extract digraph
                        FullyEncrpted += arraysearchencryption(
                            keyMatrix,
                            digraph
                        ).toString() // Encrypt and append
                    }
                }
            } else if (DecryptionBox.isChecked && PlayFairbox.isChecked)
                for (i in 0 until PreparedPlaintext.length step 2) {
                    if(i<=PreparedPlaintext.length-2) {
                        val digraph = PreparedPlaintext.substring(i, i + 2) // Extract digraph
                        FullyEncrpted += arraySearchDecryption(
                            keyMatrix,
                            digraph
                        ).toString() // Decrypt and append
                    }
                }




            textView1.text = FullyEncrpted
        }
        copybutton.setOnClickListener {
            val clipboard: ClipboardManager =
                getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val getstring: String = textView1.getText().toString()
            val clip = ClipData.newPlainText(label.toString(), getstring)
            clipboard.setPrimaryClip(clip)

        }
        //play fair encryption


    }

    fun PreparePlaintext(input: String): String {
        var preparedText: String = ""
        // Prepare the plaintext
        var i = 0
        while (i < input.length) {
            if (i < input.length - 1) {
                if (input[i] == input[i + 1]) {
                    preparedText += input[i] + "x"
                    i++
                } else {
                    preparedText += input[i]
                    preparedText += input[i + 1]
                    i += 2
                }
            } else if (i == input.length - 1) {
                preparedText += input[i] + "x"
                i++
            }
        }
        return preparedText
    }

    fun removeDuplicateLetters(input: String): String {
        var result = ""
        var inputArr = input.toCharArray()

        for (i in input.indices) {
            if (inputArr[i] != '!') {
                result += inputArr[i]
                for (j in i + 1 until input.length) {
                    if (inputArr[j] == inputArr[i]) {
                        inputArr[j] = '!'
                    }
                }
            }
        }

        return result
    }

    fun MatrixCreate(Key: String): Array<Array<Char?>> {
        var letterarray: Array<Char?> = arrayOf(
            'a',
            'b',
            'c',
            'd',
            'e',
            'f',
            'g',
            'h',
            'i',
            'k',
            'l',
            'm',
            'n',
            'o',
            'p',
            'q',
            'r',
            's',
            't',
            'u',
            'v',
            'w',
            'x',
            'y',
            'z'
        )
        val keymartitc = Array(5) { arrayOfNulls<Char>(5) } // Initialize 5x5 array
        var key = Key.lowercase()

        var c = 0
        var b = 0
        for (i in 0..4) { // Iterate through rows (0 and 4)
            for (j in 0..4) { // Iterate through columns (0 to 4)

                if (c < key.length) {
                    if (letterarray[LetterIndex(key[c])] != '!') {
                        keymartitc[i][j] = key.toCharArray()[c]
                        letterarray[LetterIndex(key[c])] = '!'
                    }
                    c++
                } else {
                    c++
                    while (b < letterarray.size && letterarray[b] == '!') {
                        b++
                    }
                    if (b < letterarray.size) {
                        keymartitc[i][j] = letterarray[b]
                        letterarray[b] = '!'
                        b++
                    }
                }
            }
        }
        return keymartitc
    }

    fun arraysearchencryption(arr2d: Array<Array<Char?>>, ciphertext: String): String? {
        var firstElementRow = -1
        var secElementRow = -1
        var firstElementColumn = -1
        var secElementColumn = -1
        var plaintext = ""

        for (i in 0..4) {
            for (j in 0..4) {
                if (arr2d[i][j] == ciphertext[0]) {
                    firstElementRow = i
                    firstElementColumn = j
                } else if (arr2d[i][j] == ciphertext[1]) {
                    secElementRow = i
                    secElementColumn = j
                }
            }
        }

        // Same row
        if (firstElementRow == secElementRow) {
            plaintext += arr2d[firstElementRow][(firstElementColumn + 1) % 5] // Wrap around using modulo
            plaintext += arr2d[secElementRow][(secElementColumn + 1) % 5] // Wrap around using modulo
        } else if (firstElementColumn == secElementColumn) { // Same column
            plaintext += arr2d[(firstElementRow + 1) % 5][firstElementColumn] // Wrap around using modulo
            plaintext += arr2d[(secElementRow + 1) % 5][secElementColumn] // Wrap around using modulo
        } else { // Handle rectangle
            plaintext += arr2d[firstElementRow][secElementColumn]
            plaintext += arr2d[secElementRow][firstElementColumn]
        }

        return plaintext
    }

    fun arraySearchDecryption(arr2d: Array<Array<Char?>>, ciphertext: String): String? {
        var plaintext = ""

        for (i in 0 until ciphertext.length step 2) {
            val firstChar = ciphertext[i]
            val secChar = ciphertext[i + 1]

            var firstElementRow = -1
            var secElementRow = -1
            var firstElementColumn = -1
            var secElementColumn = -1

            // Find positions of the characters in the 2D array
            for (row in arr2d.indices) {
                for (col in arr2d[row].indices) {
                    if (arr2d[row][col] == firstChar) {
                        firstElementRow = row
                        firstElementColumn = col
                    }
                    if (arr2d[row][col] == secChar) {
                        secElementRow = row
                        secElementColumn = col
                    }
                }
            }

            // Decrypt based on Playfair cipher rules
            if (firstElementRow == secElementRow) {
                plaintext += arr2d[firstElementRow][(firstElementColumn + 4) % 5]
                plaintext += arr2d[secElementRow][(secElementColumn + 4) % 5]
            } else if (firstElementColumn == secElementColumn) {
                plaintext += arr2d[(firstElementRow + 4) % 5][firstElementColumn]
                plaintext += arr2d[(secElementRow + 4) % 5][secElementColumn]
            } else {
                plaintext += arr2d[firstElementRow][secElementColumn]
                plaintext += arr2d[secElementRow][firstElementColumn]
            }
        }

        return plaintext
    }

    fun LetterIndex(letter: Char): Int {
        var CharNumber: Int = 0
        if (letter == 'A' || letter == 'a') {
            CharNumber = 0
        } else if (letter == 'B' || letter == 'b') {
            CharNumber = 1
        } else if (letter == 'C' || letter == 'c') {
            CharNumber = 2
        } else if (letter == 'D' || letter == 'd') {
            CharNumber = 3
        } else if (letter == 'E' || letter == 'e') {
            CharNumber = 4
        } else if (letter == 'F' || letter == 'f') {
            CharNumber = 5
        } else if (letter == 'G' || letter == 'g') {
            CharNumber = 6
        } else if (letter == 'H' || letter == 'h') {
            CharNumber = 7
        } else if (letter == 'I' || letter == 'i') {
            CharNumber = 8
        }/*else if (letter=='J'||letter=='j'){
            CharNumber=9
        }*/ else if (letter == 'K' || letter == 'k') {
            CharNumber = 9
        } else if (letter == 'L' || letter == 'l') {
            CharNumber = 10
        } else if (letter == 'M' || letter == 'm') {
            CharNumber = 11
        } else if (letter == 'N' || letter == 'n') {
            CharNumber = 12
        } else if (letter == 'O' || letter == 'o') {
            CharNumber = 13
        } else if (letter == 'P' || letter == 'p') {
            CharNumber = 14
        } else if (letter == 'Q' || letter == 'q') {
            CharNumber = 15
        } else if (letter == 'R' || letter == 'r') {
            CharNumber = 16
        } else if (letter == 'S' || letter == 's') {
            CharNumber = 17
        } else if (letter == 'T' || letter == 't') {
            CharNumber = 18
        } else if (letter == 'U' || letter == 'u') {
            CharNumber = 19
        } else if (letter == 'V' || letter == 'v') {
            CharNumber = 20
        } else if (letter == 'W' || letter == 'w') {
            CharNumber = 21
        } else if (letter == 'X' || letter == 'x') {
            CharNumber = 22
        } else if (letter == 'Y' || letter == 'y') {
            CharNumber = 23
        } else if (letter == 'Z' || letter == 'z') {
            CharNumber = 24
        } else {
            CharNumber = -1
        }
        return CharNumber

    }

    fun StringEncrpting(text: String, shifNumber: Int): String {
        var encryptionWord = ""
        val key = shifNumber % 26  // Ensure key is within 0-25
        for (i in text.indices) {
            val encryptedChar = CharEncrpting(text[i], key)
            encryptionWord += encryptedChar
        }
        return encryptionWord
    }

    fun StringDecrpting(text: String, shifNumber: Int): String {
        var encryptionWord = ""
        val key = shifNumber % 26  // Ensure key is within 0-25
        for (i in text.indices) {
            val decryptedChar = CharDecrpting(text[i], key)
            encryptionWord += decryptedChar
        }
        return encryptionWord
    }

    fun CharEncrpting(chr: Char, shifNumber: Int): Char {
        var CharNumber: Int
        CharNumber = CharToNumber(chr)
        return NumberToChar((CharNumber + shifNumber + 26) % 26)

    }

    fun CharDecrpting(chr: Char, shifNumber: Int): Char {
        var CharNumber: Int
        CharNumber = CharToNumber(chr)

        return NumberToChar((CharNumber - shifNumber + 26) % 26)

    }

    fun CharToNumber(chr: Char): Int {
        var CharNumber: Int = 0
        if (chr == 'A' || chr == 'a') {
            CharNumber = 0
        } else if (chr == 'B' || chr == 'b') {
            CharNumber = 1
        } else if (chr == 'C' || chr == 'c') {
            CharNumber = 2
        } else if (chr == 'D' || chr == 'd') {
            CharNumber = 3
        } else if (chr == 'E' || chr == 'e') {
            CharNumber = 4
        } else if (chr == 'F' || chr == 'f') {
            CharNumber = 5
        } else if (chr == 'G' || chr == 'g') {
            CharNumber = 6
        } else if (chr == 'H' || chr == 'h') {
            CharNumber = 7
        } else if (chr == 'I' || chr == 'i') {
            CharNumber = 8
        } else if (chr == 'J' || chr == 'j') {
            CharNumber = 9
        } else if (chr == 'K' || chr == 'k') {
            CharNumber = 10
        } else if (chr == 'L' || chr == 'l') {
            CharNumber = 11
        } else if (chr == 'M' || chr == 'm') {
            CharNumber = 12
        } else if (chr == 'N' || chr == 'n') {
            CharNumber = 13
        } else if (chr == 'O' || chr == 'o') {
            CharNumber = 14
        } else if (chr == 'P' || chr == 'p') {
            CharNumber = 15
        } else if (chr == 'Q' || chr == 'q') {
            CharNumber = 16
        } else if (chr == 'R' || chr == 'r') {
            CharNumber = 17
        } else if (chr == 'S' || chr == 's') {
            CharNumber = 18
        } else if (chr == 'T' || chr == 't') {
            CharNumber = 19
        } else if (chr == 'U' || chr == 'u') {
            CharNumber = 20
        } else if (chr == 'V' || chr == 'v') {
            CharNumber = 21
        } else if (chr == 'W' || chr == 'w') {
            CharNumber = 22
        } else if (chr == 'X' || chr == 'x') {
            CharNumber = 23
        } else if (chr == 'Y' || chr == 'y') {
            CharNumber = 24
        } else if (chr == 'Z' || chr == 'z') {
            CharNumber = 25
        } else {
            CharNumber = -9999999
        }
        return CharNumber
    }

    fun NumberToChar(Num: Int): Char {
        var NumberChar: Char = ' '
        if (Num == 0) {
            NumberChar = 'a'
        } else if (Num == 1 || Num == -1) {
            NumberChar = 'b'
        } else if (Num == 2 || Num == -2) {
            NumberChar = 'c'
        } else if (Num == 3 || Num == -3) {
            NumberChar = 'd'
        } else if (Num == 4 || Num == -4) {
            NumberChar = 'e'
        } else if (Num == 5 || Num == -5) {
            NumberChar = 'f'
        } else if (Num == 6 || Num == -6) {
            NumberChar = 'g'
        } else if (Num == 7 || Num == -7) {
            NumberChar = 'h'
        } else if (Num == 8 || Num == -8) {
            NumberChar = 'i'
        } else if (Num == 9 || Num == -9) {
            NumberChar = 'j'
        } else if (Num == 10 || Num == -10) {
            NumberChar = 'k'
        } else if (Num == 11 || Num == -11) {
            NumberChar = 'l'
        } else if (Num == 12 || Num == -12) {
            NumberChar = 'm'
        } else if (Num == 13 || Num == -13) {
            NumberChar = 'n'
        } else if (Num == 14 || Num == -14) {
            NumberChar = 'o'
        } else if (Num == 15 || Num == -15) {
            NumberChar = 'p'
        } else if (Num == 16 || Num == -16) {
            NumberChar = 'q'
        } else if (Num == 17 || Num == -17) {
            NumberChar = 'r'
        } else if (Num == 18 || Num == -18) {
            NumberChar = 's'
        } else if (Num == 19 || Num == -19) {
            NumberChar = 't'
        } else if (Num == 20 || Num == -20) {
            NumberChar = 'u'
        } else if (Num == 21 || Num == -21) {
            NumberChar = 'v'
        } else if (Num == 22 || Num == -22) {
            NumberChar = 'w'
        } else if (Num == 23 || Num == -23) {
            NumberChar = 'x'
        } else if (Num == 24 || Num == -24) {
            NumberChar = 'y'
        } else if (Num == 25 || Num == -25) {
            NumberChar = 'z'
        }
        return NumberChar
    }
}





