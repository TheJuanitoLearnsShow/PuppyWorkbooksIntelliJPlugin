package com.puppyworkbooks.rider.xml;

import com.intellij.openapi.module.Module;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.psi.xml.XmlFile;
import com.intellij.xml.XmlSchemaProvider;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.URL;

public final class WorkbookXmlSchemaProvider extends XmlSchemaProvider {
    @Override
    public boolean isAvailable(@NotNull XmlFile file) {
        return WorkbookXmlSupport.hasWorkbookRoot(file);
    }

    @Override
    public @Nullable XmlFile getSchema(@NotNull String url, @Nullable Module module, @NotNull PsiFile baseFile) {
        if (!(baseFile instanceof XmlFile file) || !isAvailable(file) || !url.isEmpty()) {
            return null;
        }
        String resourcePath = WorkbookXmlSupport.schemaForRoot(file.getRootTag().getLocalName());
        URL resource = getClass().getResource(resourcePath);
        if (resource == null) {
            return null;
        }
        VirtualFile schemaVirtualFile = VfsUtil.findFileByURL(resource);
        if (schemaVirtualFile == null) {
            return null;
        }
        PsiFile schemaPsiFile = PsiManager.getInstance(file.getProject()).findFile(schemaVirtualFile);
        return schemaPsiFile instanceof XmlFile xmlSchema ? xmlSchema : null;
    }
}
