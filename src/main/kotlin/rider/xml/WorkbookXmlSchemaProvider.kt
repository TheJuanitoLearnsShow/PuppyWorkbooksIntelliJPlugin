package rider.xml

import com.intellij.openapi.module.Module
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiManager
import com.intellij.psi.xml.XmlFile
import com.intellij.xml.XmlSchemaProvider

class WorkbookXmlSchemaProvider : XmlSchemaProvider() {
    override fun isAvailable(file: XmlFile): Boolean {
        return WorkbookXmlSupport.hasWorkbookRoot(file)
    }

    override fun getSchema(url: String, module: Module?, baseFile: PsiFile): XmlFile? {
        if ((baseFile !is XmlFile) || !isAvailable(baseFile) || !url.isEmpty()) {
            return null
        }
        val resourcePath = WorkbookXmlSupport.schemaForRoot(baseFile.getRootTag()!!.getLocalName())
        val resource = javaClass.getResource(resourcePath)
        if (resource == null) {
            return null
        }
        val schemaVirtualFile = VfsUtil.findFileByURL(resource)
        if (schemaVirtualFile == null) {
            return null
        }
        val schemaPsiFile = PsiManager.getInstance(baseFile.getProject()).findFile(schemaVirtualFile)
        return if (schemaPsiFile is XmlFile) schemaPsiFile else null
    }
}
