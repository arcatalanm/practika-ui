package com.example.practika.core.validation

data class ChileanRun(val number: Int, val digit: Char) {
    companion object {
        fun parse(value: String): ChileanRun {
            val compact=value.trim().replace(".", "").replace(Regex("\\s+"), "").uppercase()
            requireForUser(compact.matches(Regex("[0-9]{1,8}-?[0-9K]"))) { "Ingresa un RUN completo válido." }
            val normalized=compact.replace("-", "")
            val number=normalized.dropLast(1).toIntOrNull()
            requireForUser(number!=null && number in 1..99_999_999) { "Ingresa un RUN válido." }
            val digit=normalized.last()
            requireForUser(checkDigit(number)==digit) { "El dígito verificador del RUN no es válido." }
            return ChileanRun(number,digit)
        }

        fun checkDigit(number: Int): Char {
            var remaining=number;var multiplier=2;var sum=0
            while(remaining>0) { sum+=(remaining%10)*multiplier;remaining/=10;multiplier=if(multiplier==7)2 else multiplier+1 }
            return when(val result=11-sum%11) { 11->'0';10->'K';else->('0'.code+result).toChar() }
        }
    }
}
