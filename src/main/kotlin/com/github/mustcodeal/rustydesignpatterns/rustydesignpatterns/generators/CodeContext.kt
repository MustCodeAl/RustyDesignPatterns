package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.generators

/**
 * Context extracted from the Rust code at the caret.
 * Used by [ExistingCodeExtractor] to generate pattern code tailored to existing code.
 */
data class ExistingCodeContext(
    val structName: String? = null,
    val fields: List<FieldInfo>? = null,
    val enumName: String? = null,
    val variants: List<String>? = null,
    val traitName: String? = null,
    val traitMethods: List<TraitMethodInfo>? = null,
    val functionName: String? = null,
    val innerType: String? = null
) {
    /** Determines what kind of code element this context represents. */
    val elementKind: RustPatternTemplates.AppliesTo get() = when {
        structName != null && fields != null -> RustPatternTemplates.AppliesTo.STRUCT
        enumName != null -> RustPatternTemplates.AppliesTo.ENUM
        traitName != null -> RustPatternTemplates.AppliesTo.TRAIT
        innerType != null && structName != null -> RustPatternTemplates.AppliesTo.TYPE_ALIAS
        else -> RustPatternTemplates.AppliesTo.NONE
    }
}

data class FieldInfo(
    val name: String,
    val type: String,
    val isPublic: Boolean
)

data class TraitMethodInfo(
    val name: String,
    val params: List<FieldInfo>,
    val returnType: String?
)

