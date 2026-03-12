package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project

/**
 * Quick fix that reminds the user to replace `&String` / `&Vec<T>` / `&Box<T>` with the
 * corresponding borrowed type. Full automated replacement requires type inference,
 * so we provide a descriptive message and highlight the parameter.
 */
class BorrowedTypeQuickFix(
    private val originalType: String,
    private val suggestedType: String
) : LocalQuickFix {

    override fun getName(): String = "Replace '&$originalType' with '$suggestedType'"

    override fun getFamilyName(): String = "Use borrowed types for arguments"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement ?: return
        val paramText = element.text

        val replacement = when (originalType) {
            "String" -> paramText.replace("&String", "&str").replace("& String", "& str")
            "Vec" -> {
                // &Vec<T> → &[T] requires extracting the generic parameter
                paramText.replace(Regex("&\\s*(mut\\s+)?Vec<(.+)>")) { match ->
                    val mutPart = match.groupValues[1]
                    val inner = match.groupValues[2]
                    "&${mutPart}[$inner]"
                }
            }
            "Box" -> {
                // &Box<T> → &T
                paramText.replace(Regex("&\\s*(mut\\s+)?Box<(.+)>")) { match ->
                    val mutPart = match.groupValues[1]
                    val inner = match.groupValues[2]
                    "&${mutPart}$inner"
                }
            }
            else -> return
        }

        if (replacement == paramText) return

        val factory = org.rust.lang.core.psi.RsPsiFactory(project)
        val dummyFn = factory.createFunction("fn _dummy($replacement) {}")
        val newParam = dummyFn.valueParameterList?.valueParameterList?.firstOrNull() ?: return
        element.replace(newParam)
    }
}

