package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project

/**
 * Replaces `#[deny(warnings)]` with `#[warn(warnings)]` as a safer alternative.
 */
class ReplaceDenyWarningsQuickFix : LocalQuickFix {

    override fun getName(): String = "Replace #[deny(warnings)] with #[warn(warnings)]"

    override fun getFamilyName(): String = "Fix deny(warnings) antipattern"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement ?: return
        val factory = org.rust.lang.core.psi.RsPsiFactory(project)

        val originalText = element.text
        val replacementText = originalText
            .replace("deny(warnings)", "warn(warnings)")

        // Create a file with the replacement attribute to get valid PSI
        val isInner = originalText.startsWith("#!")
        val dummyCode = if (isInner) {
            "$replacementText\nfn _dummy() {}"
        } else {
            "$replacementText\nfn _dummy() {}"
        }

        val file = factory.createFile(dummyCode)
        val newAttr = file.firstChild ?: return
        element.replace(newAttr)
    }
}

