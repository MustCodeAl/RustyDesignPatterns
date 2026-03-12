package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.antipatterns

import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes.ReplaceDenyWarningsQuickFix
import com.intellij.codeInspection.ProblemHighlightType
import org.rust.ide.inspections.RsLocalInspectionTool
import org.rust.ide.inspections.RsProblemsHolder
import org.rust.lang.core.psi.RsInnerAttr
import org.rust.lang.core.psi.RsOuterAttr
import org.rust.lang.core.psi.RsVisitor

/**
 * Detects the `#[deny(warnings)]` / `#![deny(warnings)]` antipattern.
 * This attribute makes builds fragile because new compiler warnings in future Rust
 * versions will break the build. Use specific lint names or `#[warn(…)]` instead.
 * Based on https://rust-unofficial.github.io/patterns/anti_patterns/deny-warnings.html
 */
class DenyWarningsInspection : RsLocalInspectionTool() {

    override fun buildVisitor(holder: RsProblemsHolder, isOnTheFly: Boolean): RsVisitor {
        return object : RsVisitor() {
            override fun visitOuterAttr(attr: RsOuterAttr) {
                checkAttr(attr.metaItem?.path?.identifier?.text, attr.metaItem?.metaItemArgs, attr, holder)
            }

            override fun visitInnerAttr(attr: RsInnerAttr) {
                checkAttr(attr.metaItem?.path?.identifier?.text, attr.metaItem?.metaItemArgs, attr, holder)
            }
        }
    }

    private fun checkAttr(
        attrName: String?,
        args: com.intellij.psi.PsiElement?,
        element: com.intellij.psi.PsiElement,
        holder: RsProblemsHolder
    ) {
        if (attrName != "deny") return
        val argsText = args?.text ?: return
        if (argsText.contains("warnings")) {
            holder.registerProblem(
                element,
                "#[deny(warnings)] is an antipattern — it makes builds fragile across Rust versions. Deny specific lints instead.",
                ProblemHighlightType.WARNING,
                ReplaceDenyWarningsQuickFix()
            )
        }
    }

    override fun getDisplayName(): String = "#[deny(warnings)] antipattern"
    override fun getStaticDescription(): String = """
        Detects usage of <code>#[deny(warnings)]</code> which is an antipattern.
        New compiler warnings in future Rust versions will break the build.
        Use specific lint names with <code>#[deny(specific_lint)]</code> instead.
        <p>
        See: <a href="https://rust-unofficial.github.io/patterns/anti_patterns/deny-warnings.html">Rust Anti-patterns - #[deny(warnings)]</a>
    """.trimIndent()
}


