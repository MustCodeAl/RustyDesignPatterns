package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.patterns

import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes.AddDefaultImplQuickFix
import com.intellij.codeInspection.ProblemHighlightType
import com.intellij.psi.util.PsiTreeUtil
import org.rust.ide.inspections.RsLocalInspectionTool
import org.rust.ide.inspections.RsProblemsHolder
import org.rust.lang.core.psi.RsFile
import org.rust.lang.core.psi.RsFunction
import org.rust.lang.core.psi.RsImplItem
import org.rust.lang.core.psi.RsStructItem
import org.rust.lang.core.psi.RsVisitor

/**
 * Detects structs that have a `fn new()` constructor but lack a `Default` trait implementation.
 * When `new()` takes no arguments, implementing `Default` is idiomatic and enables use with
 * `..Default::default()` struct update syntax.
 * Based on https://rust-unofficial.github.io/patterns/idioms/default.html
 */
class MissingDefaultImplInspection : RsLocalInspectionTool() {

    override fun buildVisitor(holder: RsProblemsHolder, isOnTheFly: Boolean): RsVisitor {
        return object : RsVisitor() {
            override fun visitStructItem(struct: RsStructItem) {
                val structName = struct.name ?: return
                val file = struct.containingFile as? RsFile ?: return

                val implBlocks = PsiTreeUtil.findChildrenOfType(file, RsImplItem::class.java)

                var hasNoArgNew = false
                var hasDefault = false

                for (impl in implBlocks) {
                    val implTypeName = impl.typeReference?.text ?: continue

                    if (implTypeName != structName) continue

                    // Check for Default trait impl
                    val traitName = impl.traitRef?.path?.identifier?.text
                    if (traitName == "Default") {
                        hasDefault = true
                        continue
                    }

                    // Check for derive(Default) on the struct
                    val structText = struct.text
                    if (structText.contains("derive") && structText.contains("Default")) {
                        hasDefault = true
                        continue
                    }

                    // Check for no-arg new() in inherent impl
                    if (impl.traitRef == null) {
                        val members = impl.members ?: continue
                        val functions = PsiTreeUtil.findChildrenOfType(members, RsFunction::class.java)
                        for (fn in functions) {
                            if (fn.name == "new") {
                                val params = fn.valueParameterList?.valueParameterList ?: emptyList()
                                if (params.isEmpty()) {
                                    hasNoArgNew = true
                                }
                            }
                        }
                    }
                }

                if (hasNoArgNew && !hasDefault) {
                    holder.registerProblem(
                        struct.identifier ?: return,
                        "Struct '$structName' has new() with no arguments but does not implement Default",
                        ProblemHighlightType.WEAK_WARNING,
                        AddDefaultImplQuickFix(structName)
                    )
                }
            }
        }
    }

    override fun getDisplayName(): String = "Missing Default impl for constructor"
    override fun getStaticDescription(): String = """
        Detects structs with a no-argument <code>new()</code> constructor that do not implement
        the <code>Default</code> trait. Implementing Default is idiomatic when a sensible default
        exists and enables <code>..Default::default()</code> syntax.
        <p>
        See: <a href="https://rust-unofficial.github.io/patterns/idioms/default.html">Rust Design Patterns - The Default Trait</a>
    """.trimIndent()
}



