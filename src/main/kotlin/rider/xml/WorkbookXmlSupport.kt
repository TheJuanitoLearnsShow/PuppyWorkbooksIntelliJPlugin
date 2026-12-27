package com.puppyworkbooks.rider.xml;

import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;

public final class WorkbookXmlSupport {
    private WorkbookXmlSupport() {
    }

    public static String schemaForRoot(String rootName) {
        if ("Integration".equals(rootName)) {
            return "/Schemas/Integration.xsd";
        }
        if ("WorkSheet".equals(rootName)) {
            return "/Schemas/WorkSheet.xsd";
        }
        return null;
    }

    public static boolean isPowerFxContentTag(XmlTag tag) {
        if (tag == null || !hasWorkbookRoot(tag.getContainingFile())) {
            return false;
        }
        String localName = tag.getLocalName();
        if ("Formula".equals(localName)) {
            return hasWorksheetAncestor(tag);
        }
        if (!"Value".equals(localName)) {
            return false;
        }

        PsiElement parent = tag.getParent();
        if (!(parent instanceof XmlTag variable) || !"Variable".equals(variable.getLocalName())) {
            return false;
        }
        return hasWorksheetAncestor(variable);
    }

    public static boolean hasWorkbookRoot(PsiFile file) {
        if (!(file instanceof XmlFile xmlFile) || xmlFile.getRootTag() == null) {
            return false;
        }
        return schemaForRoot(xmlFile.getRootTag().getLocalName()) != null;
    }

    private static boolean hasWorksheetAncestor(XmlTag tag) {
        for (XmlTag current = tag; current != null; current = parentTag(current)) {
            if ("WorkSheet".equals(current.getLocalName()) || "Worksheet".equals(current.getLocalName())) {
                return true;
            }
        }
        return false;
    }

    private static XmlTag parentTag(XmlTag tag) {
        PsiElement parent = tag.getParent();
        return parent instanceof XmlTag parentTag ? parentTag : null;
    }
}
