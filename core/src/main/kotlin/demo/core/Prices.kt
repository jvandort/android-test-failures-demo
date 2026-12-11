package demo.core

object Prices {
    fun format(cents: Int): String = "$" + (cents / 100) + "." + (cents % 100).toString().padStart(2, '0')
}
