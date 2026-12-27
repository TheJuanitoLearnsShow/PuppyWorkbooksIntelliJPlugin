package rider.xml

import com.intellij.psi.PsiFile
import com.intellij.psi.xml.XmlFile
import com.intellij.psi.xml.XmlTag

object WorkbookXmlSupport {
    @JvmStatic
    fun schemaForRoot(rootName: String?): String? {
        if ("Integration" == rootName) {
            return "/Schemas/Integration.xsd"
        }
        if ("WorkSheet" == rootName) {
            return "/Schemas/WorkSheet.xsd"
        }
        return null
    }

    @JvmStatic
    fun isPowerFxContentTag(tag: XmlTag?): Boolean {
        if (tag == null || !hasWorkbookRoot(tag.getContainingFile())) {
            return false
        }
        val localName = tag.getLocalName()
        if ("Formula" == localName) {
            return hasWorksheetAncestor(tag)
        }
        if ("Value" != localName) {
            return false
        }

        val parent = tag.getParent()
        if (parent !is XmlTag || "Variable" != parent.getLocalName()) {
            return false
        }
        return hasWorksheetAncestor(parent)
    }

    @JvmStatic
    fun hasWorkbookRoot(file: PsiFile?): Boolean {
        if (file !is XmlFile || file.getRootTag() == null) {
            return false
        }
        return schemaForRoot(file.getRootTag()!!.getLocalName()) != null
    }

    private fun hasWorksheetAncestor(tag: XmlTag): Boolean {
        var current: XmlTag? = tag
        while (current != null) {
            if ("WorkSheet" == current.getLocalName() || "Worksheet" == current.getLocalName()) {
                return true
            }
            current = parentTag(current)
        }
        return false
    }

    private fun parentTag(tag: XmlTag): XmlTag? {
        val parent = tag.getParent()
        return if (parent is XmlTag) parent else null
    }
}
