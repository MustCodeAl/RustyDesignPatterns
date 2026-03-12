package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.intellij.psi.util.PsiTreeUtil
import org.rust.lang.core.psi.RsPsiFactory
import org.rust.lang.core.psi.RsStructItem

/**
 * Generates a `Default` trait implementation for a struct based on its `new()` constructor.
 */
class AddDefaultImplQuickFix(private val structName: String) : LocalQuickFix {

    override fun getName(): String = "Add Default impl for '$structName'"

    override fun getFamilyName(): String = "Add Default implementation"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val structElement = PsiTreeUtil.getParentOfType(descriptor.psiElement, RsStructItem::class.java) ?: return
        val factory = RsPsiFactory(project)

        val defaultImpl = """

impl Default for $structName {
    fn default() -> Self {
        Self::new()
    }
}
"""
        val file = factory.createFile(defaultImpl)
        val parent = structElement.parent

        // Find the last impl block for this struct, or insert after the struct itself
        var insertAfter: com.intellij.psi.PsiElement = structElement
        for (child in parent.children) {
            if (child is org.rust.lang.core.psi.RsImplItem) {
                val implTypeName = child.typeReference?.text
                if (implTypeName == structName) {
                    insertAfter = child
                }
            }
        }

        for (child in file.children) {
            if (child.text.isBlank()) continue
            parent.addAfter(child, insertAfter)
        }
    }
}

