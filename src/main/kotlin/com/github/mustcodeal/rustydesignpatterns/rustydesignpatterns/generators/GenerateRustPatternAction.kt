package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.generators

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.ui.popup.PopupStep
import com.intellij.openapi.ui.popup.util.BaseListPopupStep

/**
 * Action that generates Rust design patterns from the existing code at the caret.
 *
 * Only patterns applicable to the code element under the caret (struct, enum, trait,
 * type alias) are shown. Each pattern is generated using the real names and fields
 * from the existing code — no generic templates are inserted.
 */
class GenerateRustPatternAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val file = e.getData(CommonDataKeys.PSI_FILE)
        val isRustFile = file?.name?.endsWith(".rs") == true
        e.presentation.isEnabledAndVisible = isRustFile && e.getData(CommonDataKeys.EDITOR) != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val project = e.project ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) ?: return

        val offset = editor.caretModel.offset
        val ctx = ExistingCodeExtractor.extractAtOffset(psiFile, offset)

        if (ctx == null) {
            Messages.showInfoMessage(
                project,
                "Place your caret inside a struct, enum, trait, or type alias to generate a pattern.",
                "No Code Element Found"
            )
            return
        }

        // Only show patterns that apply to the code element at the caret
        val applicable = RustPatternTemplates.GENERATABLE_PATTERNS.filter { pattern ->
            isApplicable(pattern, ctx)
        }

        if (applicable.isEmpty()) {
            val kind = ctx.elementKind.name.lowercase().replace('_', ' ')
            Messages.showInfoMessage(
                project,
                "No generatable patterns apply to this $kind.",
                "No Applicable Patterns"
            )
            return
        }

        val step = object : BaseListPopupStep<RustPatternTemplates.PatternTemplate>(
            "Generate Pattern from Existing Code",
            applicable
        ) {
            override fun getTextFor(value: RustPatternTemplates.PatternTemplate): String {
                return "[${value.category}] ${value.name}"
            }

            override fun onChosen(
                selectedValue: RustPatternTemplates.PatternTemplate,
                finalChoice: Boolean
            ): PopupStep<*>? {
                if (finalChoice) {
                    com.intellij.openapi.application.ApplicationManager.getApplication().invokeLater {
                        val generated = ExistingCodeExtractor.generateForPattern(selectedValue.name, ctx)

                        if (generated == null) {
                            Messages.showErrorDialog(
                                project,
                                "Could not generate '${selectedValue.name}' for this code element. " +
                                    "Make sure the element has the required structure (e.g., named fields for Builder).",
                                "Generation Failed"
                            )
                            return@invokeLater
                        }

                        // Show preview dialog before inserting
                        val dialog = GeneratedCodePreviewDialog(project, selectedValue.name, generated)
                        if (dialog.showAndGet()) {
                            val code = dialog.getCode()
                            WriteCommandAction.runWriteCommandAction(project) {
                                val caret = editor.caretModel.offset
                                val text = "\n\n$code\n"
                                editor.document.insertString(caret, text)
                                editor.caretModel.moveToOffset(caret + text.length)
                            }
                        }
                    }
                }
                return FINAL_CHOICE
            }
        }

        val popup = JBPopupFactory.getInstance().createListPopup(step)
        popup.showInBestPositionFor(editor)
    }

    private fun isApplicable(
        pattern: RustPatternTemplates.PatternTemplate,
        ctx: ExistingCodeContext
    ): Boolean {
        return when (pattern.appliesTo) {
            RustPatternTemplates.AppliesTo.STRUCT -> ctx.structName != null && ctx.fields != null
            RustPatternTemplates.AppliesTo.ENUM -> ctx.enumName != null && ctx.variants != null
            RustPatternTemplates.AppliesTo.TRAIT -> ctx.traitName != null
            RustPatternTemplates.AppliesTo.TYPE_ALIAS -> ctx.innerType != null && ctx.structName != null
            RustPatternTemplates.AppliesTo.STRUCT_OR_ENUM ->
                (ctx.structName != null && ctx.fields != null) || (ctx.enumName != null && ctx.variants != null)
            RustPatternTemplates.AppliesTo.NONE -> false
        }
    }
}
