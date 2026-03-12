package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.patterns

import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes.ConvertToNewtypeQuickFix
import com.intellij.codeInspection.ProblemHighlightType
import org.rust.ide.inspections.RsLocalInspectionTool
import org.rust.ide.inspections.RsProblemsHolder
import org.rust.lang.core.psi.RsTypeAlias
import org.rust.lang.core.psi.RsVisitor

/**
 * Detects type aliases (`type Foo = Bar`) that would be better expressed as newtypes
 * (`struct Foo(Bar)`). Newtypes provide type-safety guarantees that aliases cannot.
 * Based on https://rust-unofficial.github.io/patterns/patterns/behavioural/newtype.html
 */
class NewtypeInspection : RsLocalInspectionTool() {

    override fun buildVisitor(holder: RsProblemsHolder, isOnTheFly: Boolean): RsVisitor {
        return object : RsVisitor() {
            override fun visitTypeAlias(alias: RsTypeAlias) {
                val aliasName = alias.name ?: return
                val typeRef = alias.typeReference ?: return

                if (alias.typeParameterList != null) return

                val parent = alias.parent
                if (parent != null && parent.javaClass.simpleName.contains("Members")) return

                holder.registerProblem(
                    alias.identifier,
                    "Type alias '$aliasName' could be a newtype for stronger type safety",
                    ProblemHighlightType.WEAK_WARNING,
                    ConvertToNewtypeQuickFix(aliasName, typeRef.text)
                )
            }
        }
    }

    override fun getDisplayName(): String = "Newtype pattern opportunity"
    override fun getStaticDescription(): String = """
        Detects type aliases that could be replaced with the Newtype pattern for stronger type safety.
        A newtype wraps an existing type in a single-field tuple struct, preventing accidental misuse.
        <p>
        See: <a href="https://rust-unofficial.github.io/patterns/patterns/behavioural/newtype.html">Rust Design Patterns - Newtype</a>
    """.trimIndent()
}


