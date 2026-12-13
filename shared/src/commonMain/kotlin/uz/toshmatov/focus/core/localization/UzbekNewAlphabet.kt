package uz.toshmatov.focus.core.localization

/**
 * Converts current official Uzbek Latin orthography into the proposed improved alphabet.
 *
 * oʻ -> ö, gʻ -> ğ, sh -> ş, ch -> ç (case follows the first letter, so "SH"/"Sh" -> Ş).
 * "ng" and the tutuq belgisi (ʼ, U+02BC) are unchanged. `{placeholder}` spans are copied verbatim.
 * Only meant for Uzbek text; never apply it to Russian/English or user-entered data.
 */
fun String.toNewUzbekAlphabet(): String {
    if (isEmpty()) return this
    val out = StringBuilder(length)
    var i = 0
    while (i < length) {
        val c = this[i]
        val next = if (i + 1 < length) this[i + 1] else '\u0000'
        when {
            c == '{' -> {
                val end = indexOf('}', i)
                if (end == -1) {
                    out.append(c)
                    i++
                } else {
                    out.append(this, i, end + 1)
                    i = end + 1
                }
            }
            (c == 'o' || c == 'O' || c == 'g' || c == 'G') && (next == TURNED_COMMA || next == LEFT_QUOTE) -> {
                out.append(
                    when (c) {
                        'o' -> 'ö'
                        'O' -> 'Ö'
                        'g' -> 'ğ'
                        else -> 'Ğ'
                    }
                )
                i += 2
            }
            (c == 's' || c == 'S') && (next == 'h' || next == 'H') -> {
                out.append(if (c == 's') 'ş' else 'Ş')
                i += 2
            }
            (c == 'c' || c == 'C') && (next == 'h' || next == 'H') -> {
                out.append(if (c == 'c') 'ç' else 'Ç')
                i += 2
            }
            else -> {
                out.append(c)
                i++
            }
        }
    }
    return out.toString()
}

private const val TURNED_COMMA = 'ʻ' // ʻ used in oʻ / gʻ
private const val LEFT_QUOTE = '‘'   // tolerated typographic variant of the same sign
