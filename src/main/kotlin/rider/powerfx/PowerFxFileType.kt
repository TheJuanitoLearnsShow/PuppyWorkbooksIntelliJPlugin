package rider.powerfx

import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

class PowerFxFileType private constructor() : LanguageFileType(PowerFxLanguage.INSTANCE) {
    override fun getName(): String {
        return "Power Fx"
    }

    override fun getDescription(): String {
        return "Power Fx expression"
    }

    override fun getDefaultExtension(): String {
        return "powerfx"
    }

    override fun getIcon(): Icon? {
        return null
    }

    companion object {
        @JvmField
        val INSTANCE: PowerFxFileType = PowerFxFileType()
    }
}
