package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.antipatterns

import org.rust.ide.inspections.RsLocalInspectionTool
import org.rust.ide.inspections.RsProblemsHolder
import org.rust.lang.core.psi.RsMethodCallExpr
import org.rust.lang.core.psi.RsVisitor

/**
 * Detects potentially unnecessary `.clone()` calls that may indicate using clone
 * just to satisfy the borrow checker — a common Rust antipattern.
 * Based on https://rust-unofficial.github.io/patterns/anti_patterns/borrow_clone.html
 */
class CloneAbuseInspection : RsLocalInspectionTool() {

    override fun buildVisitor(holder: RsProblemsHolder, isOnTheFly: Boolean): RsVisitor {
        return object : RsVisitor() {
            override fun visitMethodCallExpr(expr: RsMethodCallExpr) {
                val methodName = expr.methodCall.identifier.text
                if (methodName != "clone") return

                // Flag .clone() calls as informational — full borrow analysis
                // requires the compiler, so we surface these for manual review
                holder.registerProblem(
                    expr.methodCall,
                    "Review this .clone() — it may be unnecessary if ownership or lifetimes can be restructured"
                )
            }
        }
    }

    override fun getDisplayName(): String = "Potential clone() to satisfy borrow checker"
    override fun getStaticDescription(): String = """
        Flags <code>.clone()</code> calls for review. Cloning to satisfy the borrow checker is a
        common antipattern in Rust. Consider restructuring ownership or using references instead.
        <p>
        See: <a href="https://rust-unofficial.github.io/patterns/anti_patterns/borrow_clone.html">Rust Anti-patterns - Clone to satisfy the borrow checker</a>
    """.trimIndent()
}



