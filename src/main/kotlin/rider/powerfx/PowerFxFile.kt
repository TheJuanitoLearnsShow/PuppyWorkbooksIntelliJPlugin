package rider.powerfx

import com.intellij.extapi.psi.PsiFileBase
import com.intellij.psi.FileViewProvider

class PowerFxFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, PowerFxLanguage) {
    override fun getFileType(): PowerFxFileType {
        return PowerFxFileType.INSTANCE
    }
}
