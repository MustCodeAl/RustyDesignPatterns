package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.intellij.psi.util.PsiTreeUtil
import org.rust.lang.core.psi.RsNamedFieldDecl
import org.rust.lang.core.psi.RsPsiFactory
import org.rust.lang.core.psi.RsStructItem

/**
 * Generates a complete Builder pattern implementation after the current struct.
 */
class GenerateBuilderQuickFix(private val structName: String) : LocalQuickFix {

    override fun getName(): String = "Generate Builder pattern for '$structName'"

    override fun getFamilyName(): String = "Generate Rust design patterns"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val structElement = PsiTreeUtil.getParentOfType(descriptor.psiElement, RsStructItem::class.java) ?: return
        val fields = structElement.blockFields?.namedFieldDeclList ?: return

        val builderCode = generateBuilderCode(structName, fields)
        val factory = RsPsiFactory(project)

        val generatedItems = factory.createFile(builderCode)
        val parent = structElement.parent

        // Insert all generated items after the struct
        var anchor: com.intellij.psi.PsiElement = structElement
        for (child in generatedItems.children) {
            if (child.text.isBlank()) continue
            anchor = parent.addAfter(child, anchor)
        }
    }

    private fun generateBuilderCode(name: String, fields: List<RsNamedFieldDecl>): String {
        val builderName = "${name}Builder"

        val builderFields = fields.joinToString("\n    ") { field ->
            val fieldName = field.name ?: "unknown"
            val fieldType = field.typeReference?.text ?: "Unknown"
            "$fieldName: Option<$fieldType>,"
        }

        val builderDefaults = fields.joinToString("\n            ") { field ->
            val fieldName = field.name ?: "unknown"
            "$fieldName: None,"
        }

        val setterMethods = fields.joinToString("\n\n    ") { field ->
            val fieldName = field.name ?: "unknown"
            val fieldType = field.typeReference?.text ?: "Unknown"
            """pub fn $fieldName(mut self, $fieldName: $fieldType) -> Self {
        self.$fieldName = Some($fieldName);
        self
    }"""
        }

        val buildFields = fields.joinToString("\n            ") { field ->
            val fieldName = field.name ?: "unknown"
            """$fieldName: self.$fieldName.ok_or("$fieldName is required")??,"""
        }

        // Use simple unwrap-based build for non-Option fields
        val buildFieldsSimple = fields.joinToString("\n            ") { field ->
            val fieldName = field.name ?: "unknown"
            """$fieldName: self.$fieldName.expect("$fieldName must be set"),"""
        }

        return """

pub struct $builderName {
    $builderFields
}

impl $builderName {
    pub fn new() -> Self {
        Self {
            $builderDefaults
        }
    }

    $setterMethods

    pub fn build(self) -> $name {
        $name {
            $buildFieldsSimple
        }
    }
}

impl $name {
    pub fn builder() -> $builderName {
        ${builderName}::new()
    }
}
"""
    }
}


