package rider.powerfx

@JvmRecord
data class PowerFxFunction(val name: String?, @JvmField val parameters: String?, val description: String?) {
    fun signature(): String {
        return name + "(" + parameters + ")"
    }
}
