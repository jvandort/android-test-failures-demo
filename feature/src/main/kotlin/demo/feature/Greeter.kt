package demo.feature

class Greeter {
    // Bug: the name is not trimmed.
    fun greet(name: String): String = "Hello, $name!"
}
