package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns

import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.generators.ExistingCodeExtractor
import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.generators.GeneratedCodePreviewDialog
import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.generators.RustPatternTemplates
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.psi.PsiDocumentManager
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBList
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.content.ContentFactory
import java.awt.BorderLayout
import java.awt.Font
import javax.swing.*

class MyToolWindowFactory : ToolWindowFactory {
    override fun shouldBeAvailable(project: Project) = true

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = RustPatternsPanel(project)
        val content = ContentFactory.getInstance().createContent(panel, "Pattern Catalog", false)
        toolWindow.contentManager.addContent(content)
    }
}

private class RustPatternsPanel(private val project: Project) : JPanel(BorderLayout()) {

    private val patternList: JBList<RustPatternTemplates.PatternTemplate>
    private val previewArea: JTextArea
    private val descriptionLabel: JBLabel
    private val linkLabel: JBLabel
    private val generateButton: JButton

    init {
        val patterns = RustPatternTemplates.ALL_PATTERNS

        patternList = JBList(patterns).apply {
            cellRenderer = ListCellRenderer { _, value, _, isSelected, _ ->
                JBLabel("⚙ [${value.category}] ${value.name}").apply {
                    isOpaque = true
                    if (isSelected) {
                        background = UIManager.getColor("List.selectionBackground")
                        foreground = UIManager.getColor("List.selectionForeground")
                    }
                }
            }
        }

        descriptionLabel = JBLabel(" ").apply {
            border = BorderFactory.createEmptyBorder(8, 8, 4, 8)
        }
        linkLabel = JBLabel(" ").apply {
            border = BorderFactory.createEmptyBorder(0, 8, 8, 8)
            foreground = UIManager.getColor("link.foreground")
        }

        previewArea = JTextArea().apply {
            isEditable = false
            font = Font(Font.MONOSPACED, Font.PLAIN, 12)
            lineWrap = false
        }

        generateButton = JButton("Generate from Code at Caret").apply {
            addActionListener { generateFromExistingCode() }
        }

        patternList.addListSelectionListener {
            val selected = patternList.selectedValue ?: return@addListSelectionListener
            val target = selected.appliesTo.name.lowercase().replace('_', '/')
            descriptionLabel.text = "<html><b>${selected.name}</b> — ${selected.description}<br/>Generates from: <b>$target</b></html>"
            linkLabel.text = "<html><a href='${selected.url}'>${selected.url}</a></html>"
            previewArea.text = "This pattern is generated from your existing code.\n\n" +
                "Place your caret inside a $target " +
                "and click \"Generate from Code at Caret\"."
            previewArea.caretPosition = 0
            generateButton.isEnabled = true
        }

        val detailPanel = JPanel(BorderLayout()).apply {
            add(JPanel().apply {
                layout = BoxLayout(this, BoxLayout.Y_AXIS)
                add(descriptionLabel)
                add(linkLabel)
            }, BorderLayout.NORTH)
            add(JBScrollPane(previewArea), BorderLayout.CENTER)
            add(JPanel().apply {
                add(generateButton)
            }, BorderLayout.SOUTH)
        }

        val splitPane = JSplitPane(JSplitPane.HORIZONTAL_SPLIT, JBScrollPane(patternList), detailPanel).apply {
            dividerLocation = 260
        }

        add(splitPane, BorderLayout.CENTER)

        if (patterns.isNotEmpty()) {
            patternList.selectedIndex = 0
        }
    }

    private fun generateFromExistingCode() {
        val selected = patternList.selectedValue ?: return
        if (!selected.generatable) return

        val editor = FileEditorManager.getInstance(project).selectedTextEditor
        if (editor == null) {
            Messages.showInfoMessage(project, "Open a .rs file and place the caret inside a code element.", "No Editor")
            return
        }

        val doc = editor.document
        val psiFile = PsiDocumentManager.getInstance(project).getPsiFile(doc)
        if (psiFile == null || !psiFile.name.endsWith(".rs")) {
            Messages.showInfoMessage(project, "The active file is not a Rust file.", "Not a Rust File")
            return
        }

        val ctx = ExistingCodeExtractor.extractAtOffset(psiFile, editor.caretModel.offset)
        if (ctx == null) {
            Messages.showInfoMessage(
                project,
                "Place your caret inside a struct, enum, trait, or type alias.",
                "No Code Element Found"
            )
            return
        }

        val generated = ExistingCodeExtractor.generateForPattern(selected.name, ctx)
        if (generated == null) {
            val target = selected.appliesTo.name.lowercase().replace('_', '/')
            Messages.showInfoMessage(
                project,
                "'${selected.name}' requires a $target with the right structure. " +
                    "Check that the caret is inside the correct element.",
                "Cannot Generate"
            )
            return
        }

        val dialog = GeneratedCodePreviewDialog(project, selected.name, generated)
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