package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.antipatterns

import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.psi.util.PsiTreeUtil
import org.rust.ide.inspections.RsLocalInspectionTool
import org.rust.ide.inspections.RsProblemsHolder
import org.rust.lang.core.psi.RsFunction
import org.rust.lang.core.psi.RsImplItem
import org.rust.lang.core.psi.RsVisitor

/**
 * Detects `Deref` / `DerefMut` trait implementations that may be abusing deref coercion
 * as a form of inheritance. This is an antipattern in Rust because it creates implicit
 * conversions that are confusing and fragile.
 * Based on https://rust-unofficial.github.io/patterns/anti_patterns/deref.html
 */
class DerefPolymorphismInspection : RsLocalInspectionTool() {

    override fun buildVisitor(holder: RsProblemsHolder, isOnTheFly: Boolean): RsVisitor {
        return object : RsVisitor() {
            override fun visitImplItem(impl: RsImplItem) {
                val traitName = impl.traitRef?.path?.identifier?.text ?: return

                if (traitName != "Deref" && traitName != "DerefMut") return

                val typeName = impl.typeReference?.text ?: "this type"

                // Heuristic: check if the target type in deref is a user-defined struct
                // (as opposed to smart pointer usage which is legitimate)
                val members = impl.members ?: return
                val functions = PsiTreeUtil.findChildrenOfType(members, RsFunction::class.java)
                val derefFn = functions.find { it.name == "deref" || it.name == "deref_mut" }
                val retTypeText = derefFn?.retType?.text ?: ""

                // If the return type references a standard smart pointer target, skip
                val legitimateTargets = listOf("str", "[", "Path", "OsStr", "CStr")
                if (legitimateTargets.any { retTypeText.contains(it) }) return

                holder.registerProblem(
                    impl.traitRef ?: impl,
                    "Implementing $traitName on '$typeName' may be Deref polymorphism — an antipattern. Prefer explicit conversion methods or traits.",
                    ProblemHighlightType.WARNING
                )
            }
        }
    }

    override fun getDisplayName(): String = "Deref polymorphism antipattern"
    override fun getStaticDescription(): String = """
        Detects implementations of <code>Deref</code> or <code>DerefMut</code> that may be
        misusing deref coercion as a form of inheritance. This creates implicit conversions
        that are confusing and fragile. Prefer composition and explicit conversion methods.
        <p>
        See: <a href="https://rust-unofficial.github.io/patterns/anti_patterns/deref.html">Rust Anti-patterns - Deref polymorphism</a>
    """.trimIndent()
}


