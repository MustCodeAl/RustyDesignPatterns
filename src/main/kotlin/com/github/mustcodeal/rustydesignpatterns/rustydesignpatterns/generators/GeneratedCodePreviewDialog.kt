package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.generators

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBLabel
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.Font
import javax.swing.BorderFactory
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea

/**
 * Dialog that shows a preview of generated pattern code before inserting it.
 * The code is editable so the user can make final adjustments.
 */
class GeneratedCodePreviewDialog(
    project: Project,
    patternName: String,
    private var code: String
) : DialogWrapper(project, true) {

    private val codeArea = JTextArea()

    init {
        title = "Generated: $patternName"
        setOKButtonText("Insert")
        init()
    }

    override fun createCenterPanel(): JComponent {
        val root = JPanel(BorderLayout(0, 8))
        root.preferredSize = Dimension(700, 500)

        val infoLabel = JBLabel("Review the generated code. You can edit it before inserting.").apply {
            border = BorderFactory.createEmptyBorder(4, 4, 4, 4)
        }

        codeArea.apply {
            text = code
            font = Font(Font.MONOSPACED, Font.PLAIN, 13)
            caretPosition = 0
            tabSize = 4
        }

        root.add(infoLabel, BorderLayout.NORTH)
        root.add(JScrollPane(codeArea), BorderLayout.CENTER)

        return root
    }

    fun getCode(): String = codeArea.text
}

