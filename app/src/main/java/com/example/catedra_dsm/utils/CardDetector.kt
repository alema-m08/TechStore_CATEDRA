package com.example.catedra_dsm.utils

object CardDetector {

    enum class CardType(
        val displayName: String,
        val maxLength: Int,
        val cvvLength: Int,
        val icon: Int,
        val color: Int
    ) {
        VISA("Visa", 16, 3,
            com.example.catedra_dsm.R.drawable.ic_visa,
            0xFF1434CB.toInt()),

        MASTERCARD("Mastercard", 16, 3,
            com.example.catedra_dsm.R.drawable.ic_mastercard,
            0xFFFF5F00.toInt()),

        AMEX("American Express", 15, 4,
            com.example.catedra_dsm.R.drawable.ic_amex,
            0xFF006FCF.toInt()),

        DISCOVER("Discover", 16, 3,
            com.example.catedra_dsm.R.drawable.ic_discover,
            0xFFFF6000.toInt()),

        UNKNOWN("Tarjeta", 16, 3,
            com.example.catedra_dsm.R.drawable.ic_card_unknown,
            0xFF757575.toInt())
    }

    /**
     * Detecta el tipo de tarjeta basado en los primeros dígitos
     */
    fun detectCardType(cardNumber: String): CardType {
        val cleaned = cardNumber.replace(" ", "").replace("-", "")

        if (cleaned.isEmpty()) {
            return CardType.UNKNOWN
        }

        return when {
            // Visa: empieza con 4
            cleaned.startsWith("4") -> CardType.VISA

            // Mastercard: 51-55 o 2221-2720
            cleaned.matches(Regex("^5[1-5].*")) -> CardType.MASTERCARD
            cleaned.matches(Regex("^2(22[1-9]|2[3-9][0-9]|[3-6][0-9]{2}|7[0-1][0-9]|720).*")) -> CardType.MASTERCARD

            // American Express: 34 o 37
            cleaned.matches(Regex("^3[47].*")) -> CardType.AMEX

            // Discover: 6011, 622126-622925, 644-649, 65
            cleaned.matches(Regex("^6011.*")) -> CardType.DISCOVER
            cleaned.matches(Regex("^62212[6-9].*")) -> CardType.DISCOVER
            cleaned.matches(Regex("^6229[01][0-9].*")) -> CardType.DISCOVER
            cleaned.matches(Regex("^622[2-8][0-9]{2}.*")) -> CardType.DISCOVER
            cleaned.matches(Regex("^6229[2][0-5].*")) -> CardType.DISCOVER
            cleaned.matches(Regex("^64[4-9].*")) -> CardType.DISCOVER
            cleaned.matches(Regex("^65.*")) -> CardType.DISCOVER

            else -> CardType.UNKNOWN
        }
    }

    /**
     * Formatea el número de tarjeta según el tipo
     */
    fun formatCardNumber(cardNumber: String, cardType: CardType): String {
        val cleaned = cardNumber.replace(" ", "")

        return when (cardType) {
            CardType.AMEX -> {
                // Formato Amex: XXXX XXXXXX XXXXX
                val formatted = StringBuilder()
                for (i in cleaned.indices) {
                    if (i == 4 || i == 10) {
                        formatted.append(" ")
                    }
                    formatted.append(cleaned[i])
                }
                formatted.toString().take(17) // 15 dígitos + 2 espacios
            }
            else -> {
                // Formato estándar: XXXX XXXX XXXX XXXX
                val formatted = StringBuilder()
                for (i in cleaned.indices) {
                    if (i > 0 && i % 4 == 0) {
                        formatted.append(" ")
                    }
                    formatted.append(cleaned[i])
                }
                formatted.toString().take(19) // 16 dígitos + 3 espacios
            }
        }
    }

    /**
     * Valida el número de tarjeta usando el algoritmo de Luhn
     */
    fun isValidCardNumber(cardNumber: String): Boolean {
        val cleaned = cardNumber.replace(" ", "").replace("-", "")

        if (cleaned.isEmpty() || !cleaned.all { it.isDigit() }) {
            return false
        }

        val cardType = detectCardType(cleaned)
        if (cleaned.length != cardType.maxLength) {
            return false
        }

        // Algoritmo de Luhn
        var sum = 0
        var alternate = false

        for (i in cleaned.length - 1 downTo 0) {
            var digit = cleaned[i].toString().toInt()

            if (alternate) {
                digit *= 2
                if (digit > 9) {
                    digit -= 9
                }
            }

            sum += digit
            alternate = !alternate
        }

        return sum % 10 == 0
    }

    /**
     * Obtiene el nombre legible del tipo de tarjeta
     */
    fun getCardTypeName(cardNumber: String): String {
        return detectCardType(cardNumber).displayName
    }
}