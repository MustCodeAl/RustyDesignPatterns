package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.patterns

import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes.GenerateBuilderQuickFix
import com.intellij.codeInspection.ProblemHighlightType
import org.rust.ide.inspections.RsLocalInspectionTool
import org.rust.ide.inspections.RsProblemsHolder
import org.rust.lang.core.psi.RsStructItem
import org.rust.lang.core.psi.RsVisitor

/**
 * Detects structs with many fields (threshold: 4+) that could benefit from the Builder pattern.
 * Based on https://rust-unofficial.github.io/patterns/patterns/creational/builder.html
 */
class BuilderPatternInspection : RsLocalInspectionTool() {

    companion object {
        private const val FIELD_THRESHOLD = 4
    }

    override fun buildVisitor(holder: RsProblemsHolder, isOnTheFly: Boolean): RsVisitor {
        return object : RsVisitor() {
            override fun visitStructItem(struct: RsStructItem) {
                val fields = struct.blockFields?.namedFieldDeclList ?: return
                if (fields.size < FIELD_THRESHOLD) return

                val structName = struct.name ?: return

                // Skip if a Builder struct already exists nearby
                val containingFile = struct.containingFile ?: return
                val builderName = "${structName}Builder"
                val hasBuilder = containingFile.text.contains("struct $builderName")
                if (hasBuilder) return

                holder.registerProblem(
                    struct.identifier ?: return,
                    "Struct '$structName' has ${fields.size} fields — consider using the Builder pattern",
                    ProblemHighlightType.WEAK_WARNING,
                    GenerateBuilderQuickFix(structName)
                )
            }
        }
    }

    override fun getDisplayName(): String = "Builder pattern opportunity"
    override fun getStaticDescription(): String = """
        Detects structs with 4 or more named fields that may benefit from the Builder pattern.
        The Builder pattern provides a flexible, readable way to construct complex objects.
        <p>
        See: <a href="https://rust-unofficial.github.io/patterns/patterns/creational/builder.html">Rust Design Patterns - Builder</a>
    """.trimIndent()
}

