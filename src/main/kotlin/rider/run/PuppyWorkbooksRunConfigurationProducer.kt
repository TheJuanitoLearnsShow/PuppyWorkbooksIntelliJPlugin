package rider.run

import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.LazyRunConfigurationProducer
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.openapi.util.Ref
import com.intellij.psi.PsiElement
import java.nio.file.Path

class PuppyWorkbooksRunConfigurationProducer : LazyRunConfigurationProducer<PuppyWorkbooksRunConfiguration>() {
    override fun getConfigurationFactory(): ConfigurationFactory =
        PuppyWorkbooksConfigurationType.getInstance().configurationFactory

    override fun setupConfigurationFromContext(
        configuration: PuppyWorkbooksRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>
    ): Boolean {
        val file = sourceElement.get()?.containingFile ?: return false
        val kind = workbookKindForFile(file) ?: return false
        val virtualFile = file.virtualFile ?: return false
        configuration.workbookPath = virtualFile.path
        configuration.name = "${file.name} (${kind.name.lowercase()})"
        return true
    }

    override fun isConfigurationFromContext(
        configuration: PuppyWorkbooksRunConfiguration,
        context: ConfigurationContext
    ): Boolean {
        val file = context.psiLocation?.containingFile ?: return false
        if (workbookKindForFile(file) == null) return false
        val filePath = file.virtualFile?.path ?: return false
        val configuredPath = normalizedWorkbookPath(configuration.workbookPath) ?: return false
        return configuredPath == Path.of(filePath).toAbsolutePath().normalize()
    }
}
