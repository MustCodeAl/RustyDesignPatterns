package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.patterns

import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes.BorrowedTypeQuickFix
import com.intellij.codeInspection.ProblemHighlightType
import org.rust.ide.inspections.RsLocalInspectionTool
import org.rust.ide.inspections.RsProblemsHolder
import org.rust.lang.core.psi.RsRefLikeType
import org.rust.lang.core.psi.RsPathType
import org.rust.lang.core.psi.RsValueParameter
import org.rust.lang.core.psi.RsVisitor

/**
 * Detects function parameters using owned types behind references where borrowed types
 * would be more idiomatic. Based on the "Use borrowed types for arguments" idiom from
 * https://rust-unofficial.github.io/patterns/idioms/coercion-arguments.html
 *
 * Examples:
 *   &String → &str
 *   &Vec<T> → &[T]
 *   &Box<T> → &T
 */
class BorrowedTypesInspection : RsLocalInspectionTool() {

    companion object {
        private val REPLACEMENTS = mapOf(
            "String" to "&str",
            "Vec" to "&[T]",
            "Box" to "&T"
        )
    }

    override fun buildVisitor(holder: RsProblemsHolder, isOnTheFly: Boolean): RsVisitor {
        return object : RsVisitor() {
            override fun visitValueParameter(param: RsValueParameter) {
                val typeRef = param.typeReference ?: return
                val refType = typeRef as? RsRefLikeType ?: return

                // Only check reference types (&T), skip raw pointers (*const T / *mut T)
                if (refType.and == null) return

                val innerType = refType.typeReference as? RsPathType ?: return
                val path = innerType.path ?: return
                val typeName = path.identifier?.text ?: return

                val suggestion = REPLACEMENTS[typeName] ?: return

                holder.registerProblem(
                    param,
                    "Use borrowed type '$suggestion' instead of '&$typeName' for function arguments",
                    ProblemHighlightType.WEAK_WARNING,
                    BorrowedTypeQuickFix(typeName, suggestion)
                )
            }
        }
    }

    override fun getDisplayName(): String = "Use borrowed types for arguments"
    override fun getStaticDescription(): String = """
        Detects function parameters that use '&String', '&Vec<T>', or '&Box<T>' where the more
        idiomatic borrowed types '&str', '&[T]', or '&T' should be used instead.
        <p>
        Using borrowed types as function arguments enables implicit coercion and makes APIs
        more flexible. See: <a href="https://rust-unofficial.github.io/patterns/idioms/coercion-arguments.html">Rust Design Patterns - Use borrowed types for arguments</a>
    """.trimIndent()
}


