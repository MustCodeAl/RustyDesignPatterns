package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.generators

/**
 * Catalog of Rust design pattern templates, sourced from:
 * https://rust-unofficial.github.io/patterns/
 *
 * Every pattern is generatable from existing code at the caret.
 * The plugin extracts context (struct fields, enum variants, trait methods)
 * and produces pattern code tailored to the user's actual code.
 */
object RustPatternTemplates {

    data class PatternTemplate(
        val name: String,
        val category: String,
        val description: String,
        val url: String,
        val template: String,
        val generatable: Boolean = false,
        val appliesTo: AppliesTo = AppliesTo.NONE
    )

    /** What kind of existing code element this pattern can be generated from. */
    enum class AppliesTo {
        NONE,
        STRUCT,
        ENUM,
        TRAIT,
        TYPE_ALIAS,
        STRUCT_OR_ENUM,
    }

    /** Patterns that can be generated from existing code at the caret. */
    val GENERATABLE_PATTERNS: List<PatternTemplate> get() = ALL_PATTERNS.filter { it.generatable }

    /** All patterns including reference-only ones. */
    val ALL_PATTERNS: List<PatternTemplate> = listOf(
        // =====================================================================
        // GENERATABLE PATTERNS — all applied to existing code at the caret
        // =====================================================================
        PatternTemplate(
            name = "Builder",
            category = "Creational",
            description = "Generate a Builder struct and fluent API for the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/creational/builder.html",
            template = "// Place your caret inside a struct with named fields, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Default Trait",
            category = "Idiom",
            description = "Generate a Default trait implementation for the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/default.html",
            template = "// Place your caret inside a struct with named fields, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Newtype",
            category = "Behavioural",
            description = "Generate a newtype wrapper for the type alias at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/newtype.html",
            template = "// Place your caret inside a type alias (type Foo = Bar;), then run this action.",
            generatable = true,
            appliesTo = AppliesTo.TYPE_ALIAS
        ),

        PatternTemplate(
            name = "TypeState",
            category = "Behavioural",
            description = "Wrap the struct at the caret with phantom-typed state markers.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/typestate.html",
            template = "// Place your caret inside a struct, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Visitor",
            category = "Behavioural",
            description = "Generate a Visitor trait with visit methods for each variant of the enum at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/visitor.html",
            template = "// Place your caret inside an enum, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.ENUM
        ),

        PatternTemplate(
            name = "Strategy (Trait Objects)",
            category = "Behavioural",
            description = "Generate a context wrapper that holds a Box<dyn Trait> for the trait at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/strategy.html",
            template = "// Place your caret inside a trait, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.TRAIT
        ),

        PatternTemplate(
            name = "RAII Guard",
            category = "Behavioural",
            description = "Wrap the struct at the caret in an RAII guard with Drop-based cleanup.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/RAII.html",
            template = "// Place your caret inside a struct, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Iterator",
            category = "Idiom",
            description = "Generate an Iterator impl for the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/iterators.html",
            template = "// Place your caret inside a struct, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Error Handling",
            category = "Idiom",
            description = "Generate Display, Error, and From impls for the error enum at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/result.html",
            template = "// Place your caret inside an enum, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.ENUM
        ),

        PatternTemplate(
            name = "State Machine",
            category = "Advanced",
            description = "Generate transition methods for each variant of the enum at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/typestate.html",
            template = "// Place your caret inside an enum, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.ENUM
        ),

        PatternTemplate(
            name = "Command",
            category = "Behavioural",
            description = "Generate a Command trait and history invoker for the trait at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/command.html",
            template = "// Place your caret inside a trait, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.TRAIT
        ),

        PatternTemplate(
            name = "Extension Trait",
            category = "Advanced",
            description = "Generate an extension trait skeleton for the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/newtype.html",
            template = "// Place your caret inside a struct, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Concatenation with format!",
            category = "Idiom",
            description = "Generate a Display impl using format! for the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/concat-format.html",
            template = "// Place your caret inside a struct with named fields, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "mem::replace",
            category = "Idiom",
            description = "Generate transition methods using mem::replace for the enum at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/mem-replace.html",
            template = "// Place your caret inside an enum with at least two variants, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.ENUM
        ),

        PatternTemplate(
            name = "Privacy for Extensibility",
            category = "Idiom",
            description = "Generate a #[non_exhaustive] annotation and constructor for the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/priv-extend.html",
            template = "// Place your caret inside a struct with named fields, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Finalisation in Destructors (RAII)",
            category = "Idiom",
            description = "Generate a Drop impl for cleanup when the struct at the caret goes out of scope.",
            url = "https://rust-unofficial.github.io/patterns/idioms/dtor-finally.html",
            template = "// Place your caret inside a struct, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "On-Stack Dynamic Dispatch",
            category = "Idiom",
            description = "Generate a function that uses &dyn Trait references on the stack for the trait at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/on-stack-dyn-dispatch.html",
            template = "// Place your caret inside a trait, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.TRAIT
        ),

        PatternTemplate(
            name = "Pass Variables to Closure",
            category = "Idiom",
            description = "Generate a clone-and-move closure pattern for the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/pass-var-to-closure.html",
            template = "// Place your caret inside a struct, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Fold",
            category = "Creational",
            description = "Generate a Folder trait with fold methods for each variant of the enum at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/creational/fold.html",
            template = "// Place your caret inside an enum, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.ENUM
        ),

        PatternTemplate(
            name = "Compose Structs",
            category = "Structural",
            description = "Generate a composite wrapper that delegates to the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/structural/compose-structs.html",
            template = "// Place your caret inside a struct with named fields, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Prefer Small Crates",
            category = "Structural",
            description = "Generate a trait interface that extracts the public API of the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/structural/small-crates.html",
            template = "// Place your caret inside a struct with named fields, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Contain Unsafety in Small Modules",
            category = "Structural",
            description = "Wrap the struct at the caret in a private module with a safe public API.",
            url = "https://rust-unofficial.github.io/patterns/patterns/structural/unsafe-mods.html",
            template = "// Place your caret inside a struct, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Strategy (Closures)",
            category = "Behavioural",
            description = "Generate a closure-parameterized processor for the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/strategy.html",
            template = "// Place your caret inside a struct, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Interpreter",
            category = "Behavioural",
            description = "Generate an eval method that interprets each variant of the enum at the caret.",
            url = "https://rust-unofficial.github.io/patterns/patterns/behavioural/interpreter.html",
            template = "// Place your caret inside an enum, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.ENUM
        ),

        PatternTemplate(
            name = "Closures as Generics (Static Dispatch)",
            category = "Functional",
            description = "Generate a generic helper function using impl Fn for the trait at the caret.",
            url = "https://rust-unofficial.github.io/patterns/functional/paradigms.html",
            template = "// Place your caret inside a trait, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.TRAIT
        ),

        PatternTemplate(
            name = "Closures as Trait Objects (Dynamic Dispatch)",
            category = "Functional",
            description = "Generate a pipeline that stores Box<dyn Trait> for the trait at the caret.",
            url = "https://rust-unofficial.github.io/patterns/functional/paradigms.html",
            template = "// Place your caret inside a trait, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.TRAIT
        ),

        PatternTemplate(
            name = "Lens Pattern",
            category = "Functional",
            description = "Generate composable Lens getters/setters for each field of the struct at the caret.",
            url = "https://rust-unofficial.github.io/patterns/functional/optics.html",
            template = "// Place your caret inside a struct with named fields, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.STRUCT
        ),

        PatternTemplate(
            name = "Type Erasure (Object Safety)",
            category = "Advanced",
            description = "Generate a heterogeneous container using Box<dyn Trait> for the trait at the caret.",
            url = "https://rust-unofficial.github.io/patterns/functional/optics.html",
            template = "// Place your caret inside a trait, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.TRAIT
        ),

        PatternTemplate(
            name = "Opaque Type (impl Trait in Return)",
            category = "Advanced",
            description = "Generate a factory function returning impl Trait for the trait at the caret.",
            url = "https://rust-unofficial.github.io/patterns/idioms/return-consumed-arg-on-error.html",
            template = "// Place your caret inside a trait, then run this action.",
            generatable = true,
            appliesTo = AppliesTo.TRAIT
        ),
    )
}
