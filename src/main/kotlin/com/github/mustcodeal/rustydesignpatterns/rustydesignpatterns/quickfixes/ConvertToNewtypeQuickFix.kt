package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.intellij.psi.util.PsiTreeUtil
import org.rust.lang.core.psi.RsPsiFactory
import org.rust.lang.core.psi.RsTypeAlias

/**
 * Converts a type alias into a newtype struct.
 * `type Foo = Bar;` → `pub struct Foo(pub Bar);`
 */
class ConvertToNewtypeQuickFix(
    private val aliasName: String,
    private val innerType: String
) : LocalQuickFix {

    override fun getName(): String = "Convert type alias '$aliasName' to a newtype struct"

    override fun getFamilyName(): String = "Convert to newtype"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val aliasElement = PsiTreeUtil.getParentOfType(descriptor.psiElement, RsTypeAlias::class.java) ?: return
        val factory = RsPsiFactory(project)

        val newtypeCode = "pub struct $aliasName(pub $innerType);"
        val file = factory.createFile(newtypeCode)
        val newStruct = file.firstChild ?: return

        aliasElement.replace(newStruct)
    }
}

