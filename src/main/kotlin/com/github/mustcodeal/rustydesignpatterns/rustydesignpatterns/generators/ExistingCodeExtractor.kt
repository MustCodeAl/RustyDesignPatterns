package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.generators

import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import org.rust.lang.core.psi.*

/**
 * Extracts context from the Rust PSI element at or near the caret,
 * and generates pattern code tailored to the existing code.
 */
object ExistingCodeExtractor {

    fun extractAtOffset(file: PsiFile, offset: Int): ExistingCodeContext? {
        val element = file.findElementAt(offset) ?: return null
        return extractFromElement(element)
    }

    fun extractFromElement(element: PsiElement): ExistingCodeContext? {
        val struct = PsiTreeUtil.getParentOfType(element, RsStructItem::class.java, false)
        if (struct != null) return extractFromStruct(struct)

        val enum = PsiTreeUtil.getParentOfType(element, RsEnumItem::class.java, false)
        if (enum != null) return extractFromEnum(enum)

        val trait = PsiTreeUtil.getParentOfType(element, RsTraitItem::class.java, false)
        if (trait != null) return extractFromTrait(trait)

        val fn = PsiTreeUtil.getParentOfType(element, RsFunction::class.java, false)
        if (fn != null) return ExistingCodeContext(functionName = fn.name)

        val typeAlias = PsiTreeUtil.getParentOfType(element, RsTypeAlias::class.java, false)
        if (typeAlias != null) return ExistingCodeContext(
            structName = typeAlias.name,
            innerType = typeAlias.typeReference?.text
        )

        return null
    }

    private fun extractFromStruct(struct: RsStructItem): ExistingCodeContext {
        val fields = struct.blockFields?.namedFieldDeclList?.map { field ->
            FieldInfo(
                name = field.name ?: "unknown",
                type = field.typeReference?.text ?: "Unknown",
                isPublic = field.vis != null
            )
        }
        val tupleFields = struct.tupleFields?.tupleFieldDeclList?.mapIndexed { idx, field ->
            FieldInfo(
                name = "field_$idx",
                type = field.typeReference?.text ?: "Unknown",
                isPublic = field.vis != null
            )
        }

        return ExistingCodeContext(
            structName = struct.name,
            fields = fields ?: tupleFields
        )
    }

    private fun extractFromEnum(enum: RsEnumItem): ExistingCodeContext {
        val variants = enum.enumBody?.enumVariantList?.mapNotNull { it.name }
        return ExistingCodeContext(
            enumName = enum.name,
            variants = variants
        )
    }

    private fun extractFromTrait(trait: RsTraitItem): ExistingCodeContext {
        val methods = trait.members?.let { members ->
            PsiTreeUtil.findChildrenOfType(members, RsFunction::class.java).mapNotNull { fn ->
                val params = fn.valueParameterList?.valueParameterList?.map { p ->
                    FieldInfo(
                        name = p.pat?.text ?: "_",
                        type = p.typeReference?.text ?: "Unknown",
                        isPublic = false
                    )
                } ?: emptyList()
                TraitMethodInfo(
                    name = fn.name ?: return@mapNotNull null,
                    params = params,
                    returnType = fn.retType?.typeReference?.text
                )
            }
        } ?: emptyList()

        return ExistingCodeContext(
            traitName = trait.name,
            traitMethods = methods
        )
    }

    // =========================================================================
    // Code generators — each produces code tailored to the existing context
    // =========================================================================

    /**
     * Attempts to generate code for the given pattern using the existing context.
     * Returns null if the context is incompatible with the pattern.
     */
    fun generateForPattern(patternName: String, ctx: ExistingCodeContext): String? {
        return when (patternName) {
            "Builder" -> generateBuilderForStruct(ctx)
            "Default Trait" -> generateDefaultForStruct(ctx)
            "Newtype" -> generateNewtypeForContext(ctx)
            "TypeState" -> generateTypeStateForStruct(ctx)
            "Visitor" -> generateVisitorForEnum(ctx)
            "Strategy (Trait Objects)" -> generateStrategyForTrait(ctx)
            "RAII Guard" -> generateRaiiGuardForStruct(ctx)
            "Iterator" -> generateIteratorForStruct(ctx)
            "Error Handling" -> generateErrorHandlingForEnum(ctx)
            "State Machine" -> generateStateMachineForEnum(ctx)
            "Command" -> generateCommandForTrait(ctx)
            "Extension Trait" -> generateExtensionTraitForStruct(ctx)
            "Concatenation with format!" -> generateConcatFormatForStruct(ctx)
            "mem::replace" -> generateMemReplaceForEnum(ctx)
            "Privacy for Extensibility" -> generatePrivacyExtensibilityForStruct(ctx)
            "Finalisation in Destructors (RAII)" -> generateDropForStruct(ctx)
            "On-Stack Dynamic Dispatch" -> generateOnStackDispatchForTrait(ctx)
            "Pass Variables to Closure" -> generatePassVarToClosureForStruct(ctx)
            "Fold" -> generateFoldForEnum(ctx)
            "Compose Structs" -> generateComposeForStruct(ctx)
            "Prefer Small Crates" -> generateTraitInterfaceForStruct(ctx)
            "Contain Unsafety in Small Modules" -> generateUnsafeModuleForStruct(ctx)
            "Strategy (Closures)" -> generateClosureStrategyForStruct(ctx)
            "Interpreter" -> generateInterpreterForEnum(ctx)
            "Closures as Generics (Static Dispatch)" -> generateClosureGenericForTrait(ctx)
            "Closures as Trait Objects (Dynamic Dispatch)" -> generateClosureDynForTrait(ctx)
            "Lens Pattern" -> generateLensForStruct(ctx)
            "Type Erasure (Object Safety)" -> generateTypeErasureForTrait(ctx)
            "Opaque Type (impl Trait in Return)" -> generateOpaqueTypeForTrait(ctx)
            else -> null
        }
    }

    /**
     * Generates a Builder pattern tailored to an existing struct's fields.
     */
    fun generateBuilderForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null
        val fields = ctx.fields ?: return null
        if (fields.isEmpty()) return null

        val builderName = "${name}Builder"

        val builderFields = fields.joinToString("\n    ") { f ->
            "${f.name}: Option<${f.type}>,"
        }
        val defaults = fields.joinToString("\n            ") { f ->
            "${f.name}: None,"
        }
        val setters = fields.joinToString("\n\n    ") { f ->
            """pub fn ${f.name}(mut self, ${f.name}: ${f.type}) -> Self {
        self.${f.name} = Some(${f.name});
        self
    }"""
        }
        val buildFields = fields.joinToString("\n            ") { f ->
            """${f.name}: self.${f.name}.expect("${f.name} must be set"),"""
        }

        return """
pub struct $builderName {
    $builderFields
}

impl $builderName {
    pub fn new() -> Self {
        Self {
            $defaults
        }
    }

    $setters

    pub fn build(self) -> $name {
        $name {
            $buildFields
        }
    }
}

impl $name {
    pub fn builder() -> $builderName {
        ${builderName}::new()
    }
}
""".trimIndent()
    }

    /**
     * Generates a Default impl for an existing struct.
     */
    fun generateDefaultForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null
        val fields = ctx.fields ?: return null
        if (fields.isEmpty()) return null

        val defaults = fields.joinToString("\n            ") { f ->
            "${f.name}: Default::default(),"
        }

        return """
impl Default for $name {
    fn default() -> Self {
        Self {
            $defaults
        }
    }
}
""".trimIndent()
    }

    /**
     * Generates a Newtype wrapper for an existing type alias or struct.
     */
    fun generateNewtypeForContext(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null
        val inner = ctx.innerType ?: return null

        return """
use std::fmt;

pub struct $name(pub $inner);

impl $name {
    pub fn new(value: $inner) -> Self {
        Self(value)
    }

    pub fn into_inner(self) -> $inner {
        self.0
    }
}

impl fmt::Display for $name {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(f, "{}", self.0)
    }
}

impl AsRef<$inner> for $name {
    fn as_ref(&self) -> &$inner {
        &self.0
    }
}
""".trimIndent()
    }

    /**
     * Generates a TypeState wrapper around an existing struct.
     */
    fun generateTypeStateForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null

        return """
pub struct Initial;
pub struct Ready;
pub struct Complete;

pub struct ${name}State<State> {
    inner: $name,
    _state: std::marker::PhantomData<State>,
}

impl ${name}State<Initial> {
    pub fn new(inner: $name) -> Self {
        Self { inner, _state: std::marker::PhantomData }
    }

    pub fn initialize(self) -> ${name}State<Ready> {
        ${name}State { inner: self.inner, _state: std::marker::PhantomData }
    }
}

impl ${name}State<Ready> {
    pub fn process(&self) {
        // TODO: implement processing logic
    }

    pub fn complete(self) -> ${name}State<Complete> {
        ${name}State { inner: self.inner, _state: std::marker::PhantomData }
    }
}

impl ${name}State<Complete> {
    pub fn into_inner(self) -> $name {
        self.inner
    }
}
""".trimIndent()
    }

    /**
     * Generates a Visitor pattern tailored to an existing enum's variants.
     */
    fun generateVisitorForEnum(ctx: ExistingCodeContext): String? {
        val enumName = ctx.enumName ?: return null
        val variants = ctx.variants ?: return null
        if (variants.isEmpty()) return null

        val visitMethods = variants.joinToString("\n    ") { v ->
            val lower = v.replaceFirstChar { it.lowercase() }
            "fn visit_${lower}(&self, node: &${enumName});"
        }
        val matchArms = variants.joinToString("\n            ") { v ->
            val lower = v.replaceFirstChar { it.lowercase() }
            "${enumName}::$v { .. } | ${enumName}::$v(..) | ${enumName}::$v => visitor.visit_${lower}(self),"
        }

        return """
pub trait ${enumName}Visitor {
    $visitMethods
}

impl $enumName {
    pub fn accept(&self, visitor: &dyn ${enumName}Visitor) {
        match self {
            $matchArms
        }
    }
}
""".trimIndent()
    }

    /**
     * Generates a Strategy pattern around an existing trait.
     */
    fun generateStrategyForTrait(ctx: ExistingCodeContext): String? {
        val traitName = ctx.traitName ?: return null

        val delegatedMethods = ctx.traitMethods?.joinToString("\n\n    ") { m ->
            val params = m.params.joinToString(", ") { p -> "${p.name}: ${p.type}" }
            val args = m.params.joinToString(", ") { p -> p.name }
            val ret = if (m.returnType != null) " -> ${m.returnType}" else ""
            val selfParam = if (params.isEmpty()) "&self" else "&self, $params"
            """pub fn ${m.name}($selfParam)$ret {
        self.strategy.${m.name}($args)
    }"""
        } ?: ""

        return """
pub struct ${traitName}Context {
    strategy: Box<dyn $traitName>,
}

impl ${traitName}Context {
    pub fn new(strategy: Box<dyn $traitName>) -> Self {
        Self { strategy }
    }

    pub fn set_strategy(&mut self, strategy: Box<dyn $traitName>) {
        self.strategy = strategy;
    }

    $delegatedMethods
}
""".trimIndent()
    }

    /**
     * Generates a RAII Guard pattern for an existing struct.
     */
    fun generateRaiiGuardForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null

        return """
pub struct ${name}Guard {
    inner: $name,
}

impl ${name}Guard {
    pub fn new(inner: $name) -> Self {
        Self { inner }
    }

    pub fn inner(&self) -> &$name {
        &self.inner
    }

    pub fn inner_mut(&mut self) -> &mut $name {
        &mut self.inner
    }
}

impl Drop for ${name}Guard {
    fn drop(&mut self) {
        // TODO: implement cleanup logic for $name
    }
}

impl std::ops::Deref for ${name}Guard {
    type Target = $name;
    fn deref(&self) -> &$name {
        &self.inner
    }
}

impl std::ops::DerefMut for ${name}Guard {
    fn deref_mut(&mut self) -> &mut $name {
        &mut self.inner
    }
}
""".trimIndent()
    }

    /**
     * Generates an Iterator implementation for an existing struct.
     */
    fun generateIteratorForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null

        return """
impl Iterator for $name {
    type Item = (); // TODO: set the item type produced by this iterator

    fn next(&mut self) -> Option<Self::Item> {
        // TODO: implement iteration logic
        None
    }
}
""".trimIndent()
    }

    /**
     * Generates error handling code for an existing enum.
     */
    fun generateErrorHandlingForEnum(ctx: ExistingCodeContext): String? {
        val enumName = ctx.enumName ?: return null
        val variants = ctx.variants ?: return null
        if (variants.isEmpty()) return null

        val displayArms = variants.joinToString("\n            ") { v ->
            """${enumName}::$v => write!(f, "${v}"),"""
        }

        val fromImpls = variants.joinToString("\n\n") { v ->
            """impl From<${v}Error> for $enumName {
    fn from(e: ${v}Error) -> Self {
        ${enumName}::$v
    }
}"""
        }

        return """
impl std::fmt::Display for $enumName {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self {
            $displayArms
        }
    }
}

impl std::error::Error for $enumName {}

// TODO: Uncomment and adjust From impls for the actual source error types
// $fromImpls

pub type Result<T> = std::result::Result<T, $enumName>;
""".trimIndent()
    }

    /**
     * Generates a State Machine pattern for an existing enum.
     */
    fun generateStateMachineForEnum(ctx: ExistingCodeContext): String? {
        val enumName = ctx.enumName ?: return null
        val variants = ctx.variants ?: return null
        if (variants.size < 2) return null

        val wrapperName = "${enumName}Machine"

        val transitions = variants.zipWithNext().joinToString("\n\n    ") { (from, to) ->
            val fnName = to.replaceFirstChar { it.lowercase() }
            """/// Transitions from $from → $to.
    pub fn $fnName(&mut self) -> bool {
        if matches!(self.state, ${enumName}::$from${if (from == variants.first()) "" else " { .. } | ${enumName}::$from(..) | ${enumName}::$from"}) {
            self.state = ${enumName}::$to;
            true
        } else {
            false
        }
    }"""
        }

        return """
pub struct $wrapperName {
    state: $enumName,
}

impl $wrapperName {
    pub fn new() -> Self {
        Self { state: ${enumName}::${variants.first()} }
    }

    pub fn state(&self) -> &$enumName {
        &self.state
    }

    $transitions
}
""".trimIndent()
    }

    /**
     * Generates a Command pattern for an existing trait.
     */
    fun generateCommandForTrait(ctx: ExistingCodeContext): String? {
        val traitName = ctx.traitName ?: return null

        return """
pub struct ${traitName}History {
    history: Vec<Box<dyn $traitName>>,
    undo_stack: Vec<Box<dyn $traitName>>,
}

impl ${traitName}History {
    pub fn new() -> Self {
        Self {
            history: Vec::new(),
            undo_stack: Vec::new(),
        }
    }

    pub fn execute(&mut self, mut command: Box<dyn $traitName>) {
        // TODO: call the appropriate method on command
        self.undo_stack.clear();
        self.history.push(command);
    }

    pub fn undo(&mut self) {
        if let Some(command) = self.history.pop() {
            // TODO: call the undo/reverse method on command
            self.undo_stack.push(command);
        }
    }

    pub fn redo(&mut self) {
        if let Some(command) = self.undo_stack.pop() {
            // TODO: call the appropriate method on command
            self.history.push(command);
        }
    }
}
""".trimIndent()
    }

    /**
     * Generates an Extension Trait for an existing struct.
     */
    fun generateExtensionTraitForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null

        return """
pub trait ${name}Ext {
    // TODO: add extension methods
    fn describe(&self) -> String;
}

impl ${name}Ext for $name {
    fn describe(&self) -> String {
        format!("$name instance") // TODO: implement
    }
}
""".trimIndent()
    }

    // =========================================================================
    // Generators for patterns converted from reference-only to generatable
    // =========================================================================

    /**
     * Generates a Display impl using format! for the struct's fields.
     */
    fun generateConcatFormatForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null
        val fields = ctx.fields ?: return null
        if (fields.isEmpty()) return null

        val formatPairs = fields.joinToString(", ") { f -> "${f.name}: {}" }
        val formatArgs = fields.joinToString(", ") { f -> "self.${f.name}" }

        return """
impl std::fmt::Display for $name {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        write!(f, "$name {{ $formatPairs }}", $formatArgs)
    }
}
""".trimIndent()
    }

    /**
     * Generates transition methods using mem::replace for the enum's variants.
     */
    fun generateMemReplaceForEnum(ctx: ExistingCodeContext): String? {
        val enumName = ctx.enumName ?: return null
        val variants = ctx.variants ?: return null
        if (variants.size < 2) return null

        val first = variants.first()
        val transitions = variants.zipWithNext().joinToString("\n\n    ") { (from, to) ->
            val fnName = "transition_to_${to.replaceFirstChar { it.lowercase() }}"
            """/// Transitions from $from → $to using mem::replace.
    pub fn $fnName(&mut self) {
        let prev = std::mem::replace(self, ${enumName}::$first);
        *self = match prev {
            ${enumName}::$from => ${enumName}::$to,
            other => other,
        };
    }"""
        }

        return """
use std::mem;

impl $enumName {
    $transitions
}
""".trimIndent()
    }

    /**
     * Generates a #[non_exhaustive] constructor and Default for extensibility.
     */
    fun generatePrivacyExtensibilityForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null
        val fields = ctx.fields ?: return null
        if (fields.isEmpty()) return null

        val params = fields.joinToString(", ") { f -> "${f.name}: ${f.type}" }
        val assignments = fields.joinToString("\n            ") { f -> "${f.name}," }
        val defaults = fields.joinToString("\n            ") { f -> "${f.name}: Default::default()," }

        return """
// Add #[non_exhaustive] to the struct definition to prevent
// external code from constructing it directly:
//
// #[non_exhaustive]
// pub struct $name { ... }

impl $name {
    pub fn new($params) -> Self {
        Self {
            $assignments
        }
    }
}

impl Default for $name {
    fn default() -> Self {
        Self {
            $defaults
        }
    }
}
""".trimIndent()
    }

    /**
     * Generates a Drop impl for deterministic cleanup.
     */
    fun generateDropForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null

        val fieldCleanup = ctx.fields?.joinToString("\n        ") { f ->
            "// TODO: clean up self.${f.name}"
        } ?: "// TODO: implement cleanup logic"

        return """
impl Drop for $name {
    fn drop(&mut self) {
        $fieldCleanup
    }
}
""".trimIndent()
    }

    /**
     * Generates a function using on-stack &dyn Trait references.
     */
    fun generateOnStackDispatchForTrait(ctx: ExistingCodeContext): String? {
        val traitName = ctx.traitName ?: return null

        val firstMethod = ctx.traitMethods?.firstOrNull()
        val methodCall = if (firstMethod != null) {
            val args = firstMethod.params.joinToString(", ") { "todo!()" }
            "target.${firstMethod.name}($args)"
        } else {
            "// TODO: call methods on target"
        }
        val retType = firstMethod?.returnType?.let { " -> $it" } ?: ""

        return """
/// Uses on-stack dynamic dispatch to avoid heap allocation.
/// Each branch binds a concrete type; the shared reference
/// lets the compiler keep everything on the stack.
pub fn use_${traitName.replaceFirstChar { it.lowercase() }}_on_stack(use_first: bool)$retType {
    let mut first_impl;
    let mut second_impl;

    let target: &mut dyn $traitName = if use_first {
        first_impl = todo!("construct first $traitName impl");
        &mut first_impl
    } else {
        second_impl = todo!("construct second $traitName impl");
        &mut second_impl
    };

    $methodCall
}
""".trimIndent()
    }

    /**
     * Generates a clone-and-move closure pattern for the struct.
     */
    fun generatePassVarToClosureForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null

        return """
use std::rc::Rc;

/// Demonstrates rebinding before closure capture.
/// Clone or wrap in Rc/Arc so both the closure and
/// the caller can use the value.
pub fn pass_${name.replaceFirstChar { it.lowercase() }}_to_closure(value: $name) {
    let shared = Rc::new(value);

    let shared_for_closure = Rc::clone(&shared);
    let handle = std::thread::spawn(move || {
        // The closure owns its own Rc handle
        let _ = &shared_for_closure;
        // TODO: use shared_for_closure here
    });

    // The original Rc is still usable here
    let _ = &shared;
    // TODO: use shared here

    handle.join().expect("thread panicked");
}
""".trimIndent()
    }

    /**
     * Generates a Folder trait with fold methods for each enum variant.
     */
    fun generateFoldForEnum(ctx: ExistingCodeContext): String? {
        val enumName = ctx.enumName ?: return null
        val variants = ctx.variants ?: return null
        if (variants.isEmpty()) return null

        val foldMethods = variants.joinToString("\n    ") { v ->
            val lower = v.replaceFirstChar { it.lowercase() }
            "fn fold_${lower}(&mut self, node: &${enumName}) -> ${enumName} { node.clone() }"
        }
        val matchArms = variants.joinToString("\n            ") { v ->
            val lower = v.replaceFirstChar { it.lowercase() }
            "${enumName}::$v { .. } | ${enumName}::$v(..) | ${enumName}::$v => self.fold_${lower}(node),"
        }

        return """
pub trait ${enumName}Folder {
    $foldMethods

    fn fold(&mut self, node: &${enumName}) -> ${enumName} {
        match node {
            $matchArms
        }
    }
}

pub struct Default${enumName}Folder;
impl ${enumName}Folder for Default${enumName}Folder {}
""".trimIndent()
    }

    /**
     * Generates a composite wrapper that delegates to the struct's fields.
     */
    fun generateComposeForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null
        val fields = ctx.fields ?: return null
        if (fields.isEmpty()) return null

        val wrapperFields = fields.joinToString("\n    ") { f ->
            "pub ${f.name}: ${f.type},"
        }
        val delegateMethods = fields.joinToString("\n\n    ") { f ->
            """pub fn ${f.name}(&self) -> &${f.type} {
        &self.${f.name}
    }"""
        }

        return """
/// Composes $name's functionality into a higher-level wrapper.
pub struct ${name}Composite {
    $wrapperFields
}

impl ${name}Composite {
    pub fn new(inner: $name) -> Self {
        Self {
            ${fields.joinToString("\n            ") { f -> "${f.name}: inner.${f.name}," }}
        }
    }

    $delegateMethods
}
""".trimIndent()
    }

    /**
     * Generates a trait interface that extracts the struct's public API.
     */
    fun generateTraitInterfaceForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null
        val fields = ctx.fields ?: return null
        if (fields.isEmpty()) return null

        val traitMethods = fields.joinToString("\n    ") { f ->
            "fn ${f.name}(&self) -> &${f.type};"
        }
        val implMethods = fields.joinToString("\n\n    ") { f ->
            """fn ${f.name}(&self) -> &${f.type} {
        &self.${f.name}
    }"""
        }

        return """
/// Trait extracted from $name's fields for crate boundary abstraction.
pub trait ${name}Api {
    $traitMethods
}

impl ${name}Api for $name {
    $implMethods
}
""".trimIndent()
    }

    /**
     * Wraps the struct in a private module with a safe public API.
     */
    fun generateUnsafeModuleForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null

        val accessors = ctx.fields?.joinToString("\n\n        ") { f ->
            """pub fn ${f.name}(&self) -> &${f.type} {
            &self.inner.${f.name}
        }"""
        } ?: ""

        return """
mod ${name.replaceFirstChar { it.lowercase() }}_inner {
    use super::*;

    /// Private wrapper that isolates unsafe operations.
    pub struct Safe$name {
        inner: $name,
    }

    impl Safe$name {
        pub fn new(inner: $name) -> Self {
            Self { inner }
        }

        $accessors

        // TODO: add safe methods that encapsulate any unsafe operations
    }
}

pub use ${name.replaceFirstChar { it.lowercase() }}_inner::Safe$name;
""".trimIndent()
    }

    /**
     * Generates a closure-parameterized strategy processor for the struct.
     */
    fun generateClosureStrategyForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null

        return """
pub struct ${name}Processor<F: Fn(&$name) -> $name> {
    strategy: F,
}

impl<F: Fn(&$name) -> $name> ${name}Processor<F> {
    pub fn new(strategy: F) -> Self {
        Self { strategy }
    }

    pub fn process(&self, value: &$name) -> $name {
        (self.strategy)(value)
    }
}
""".trimIndent()
    }

    /**
     * Generates an eval method that interprets each variant of the enum.
     */
    fun generateInterpreterForEnum(ctx: ExistingCodeContext): String? {
        val enumName = ctx.enumName ?: return null
        val variants = ctx.variants ?: return null
        if (variants.isEmpty()) return null

        val matchArms = variants.joinToString("\n            ") { v ->
            "${enumName}::$v { .. } | ${enumName}::$v(..) | ${enumName}::$v => todo!(\"interpret $v\"),"
        }

        return """
impl $enumName {
    /// Recursively evaluates this $enumName node.
    pub fn eval(&self) -> f64 {
        match self {
            $matchArms
        }
    }
}
""".trimIndent()
    }

    /**
     * Generates a generic helper function using impl Fn (static dispatch)
     * for the trait at the caret.
     */
    fun generateClosureGenericForTrait(ctx: ExistingCodeContext): String? {
        val traitName = ctx.traitName ?: return null

        val firstMethod = ctx.traitMethods?.firstOrNull()
        val paramType = if (firstMethod != null) {
            val inputTypes = firstMethod.params.joinToString(", ") { it.type }
            val retType = firstMethod.returnType ?: "()"
            "Fn($inputTypes) -> $retType"
        } else {
            "Fn() -> ()"
        }

        return """
/// Accepts any closure matching the $traitName contract via static dispatch.
/// Monomorphized at compile time — zero-cost abstraction.
pub fn apply_${traitName.replaceFirstChar { it.lowercase() }}<F: $paramType>(f: F, input: todo!("input type")) {
    let result = f(input);
    // TODO: use result
}

/// Returns a closure that implements the $traitName contract.
pub fn make_${traitName.replaceFirstChar { it.lowercase() }}() -> impl $paramType {
    |input| {
        todo!("implement $traitName logic")
    }
}
""".trimIndent()
    }

    /**
     * Generates a pipeline that stores Box<dyn Trait> (dynamic dispatch)
     * for the trait at the caret.
     */
    fun generateClosureDynForTrait(ctx: ExistingCodeContext): String? {
        val traitName = ctx.traitName ?: return null

        return """
pub struct ${traitName}Pipeline {
    steps: Vec<Box<dyn $traitName>>,
}

impl ${traitName}Pipeline {
    pub fn new() -> Self {
        Self { steps: Vec::new() }
    }

    pub fn add_step(&mut self, step: impl $traitName + 'static) {
        self.steps.push(Box::new(step));
    }

    pub fn execute_all(&self) {
        for step in &self.steps {
            // TODO: call the appropriate method on each step
        }
    }
}
""".trimIndent()
    }

    /**
     * Generates composable Lens getters/setters for each struct field.
     */
    fun generateLensForStruct(ctx: ExistingCodeContext): String? {
        val name = ctx.structName ?: return null
        val fields = ctx.fields ?: return null
        if (fields.isEmpty()) return null

        val lenses = fields.joinToString("\n\n") { f ->
            """    /// Lens focusing on the `${f.name}` field of $name.
    pub fn ${f.name}() -> Lens<$name, ${f.type}> {
        Lens {
            get: Box::new(|outer| &outer.${f.name}),
            set: Box::new(|outer, value| outer.${f.name} = value),
        }
    }"""
        }

        return """
pub struct Lens<Outer, Inner> {
    get: Box<dyn Fn(&Outer) -> &Inner>,
    set: Box<dyn Fn(&mut Outer, Inner)>,
}

impl<Outer, Inner> Lens<Outer, Inner> {
    pub fn view<'a>(&self, outer: &'a Outer) -> &'a Inner {
        (self.get)(outer)
    }

    pub fn set(&self, outer: &mut Outer, value: Inner) {
        (self.set)(outer, value);
    }
}

/// Lenses for $name fields.
impl $name {
$lenses
}
""".trimIndent()
    }

    /**
     * Generates a heterogeneous container using Box<dyn Trait>.
     */
    fun generateTypeErasureForTrait(ctx: ExistingCodeContext): String? {
        val traitName = ctx.traitName ?: return null

        val delegatedMethods = ctx.traitMethods?.joinToString("\n\n    ") { m ->
            val params = m.params.joinToString(", ") { p -> "${p.name}: ${p.type}" }
            val args = m.params.joinToString(", ") { p -> p.name }
            val ret = if (m.returnType != null) " -> Vec<${m.returnType}>" else ""
            val selfParam = if (params.isEmpty()) "&self" else "&self, $params"
            """pub fn ${m.name}_all($selfParam)$ret {
        self.items.iter().map(|item| item.${m.name}($args)).collect()
    }"""
        } ?: ""

        return """
/// Holds a heterogeneous collection of $traitName implementors,
/// erasing their concrete types behind Box<dyn $traitName>.
pub struct ${traitName}Collection {
    items: Vec<Box<dyn $traitName>>,
}

impl ${traitName}Collection {
    pub fn new() -> Self {
        Self { items: Vec::new() }
    }

    pub fn add(&mut self, item: impl $traitName + 'static) {
        self.items.push(Box::new(item));
    }

    pub fn len(&self) -> usize {
        self.items.len()
    }

    $delegatedMethods
}
""".trimIndent()
    }

    /**
     * Generates a factory function returning impl Trait (opaque return type).
     */
    fun generateOpaqueTypeForTrait(ctx: ExistingCodeContext): String? {
        val traitName = ctx.traitName ?: return null

        return """
/// Private concrete implementation — callers only see impl $traitName.
struct Default${traitName}Impl;

impl $traitName for Default${traitName}Impl {
    ${ctx.traitMethods?.joinToString("\n    ") { m ->
            val params = m.params.joinToString(", ") { p -> "${p.name}: ${p.type}" }
            val selfParam = if (params.isEmpty()) "&self" else "&self, $params"
            val ret = if (m.returnType != null) " -> ${m.returnType}" else ""
            """fn ${m.name}($selfParam)$ret {
        todo!("implement ${m.name}")
    }"""
        } ?: "// TODO: implement trait methods"}
}

/// Factory function — hides the concrete type behind impl $traitName.
/// Callers get static dispatch without knowing the implementation.
pub fn create_${traitName.replaceFirstChar { it.lowercase() }}() -> impl $traitName {
    Default${traitName}Impl
}
""".trimIndent()
    }
}

