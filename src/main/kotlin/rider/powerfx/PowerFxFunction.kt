package rider.powerfx

@JvmRecord
data class PowerFxFunction(val name: String, val parameters: String, val description: String) {
    fun signature(): String {
        return "$name($parameters)"
    }
}
