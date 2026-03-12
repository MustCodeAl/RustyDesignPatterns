# Rusty Design Patterns — IntelliJ Plugin

An IntelliJ IDEA plugin for Rust developers that scans code using inspections to detect refactoring opportunities into idiomatic [Rust Design Patterns](https://rust-unofficial.github.io/patterns/), flags common anti-patterns, and provides one-click generation of pattern boilerplate.

## Features

### 🔍 Pattern Inspections

Detects code that can be improved using established Rust design patterns:

| Inspection | Description | Reference |
|---|---|---|
| **Use borrowed types** | Flags `&String`, `&Vec<T>`, `&Box<T>` parameters — suggests `&str`, `&[T]`, `&T` | [Idiom](https://rust-unofficial.github.io/patterns/idioms/coercion-arguments.html) |
| **Builder pattern** | Suggests Builder for structs with 4+ named fields | [Pattern](https://rust-unofficial.github.io/patterns/patterns/creational/builder.html) |
| **Newtype** | Flags type aliases that could be newtypes for type safety | [Pattern](https://rust-unofficial.github.io/patterns/patterns/behavioural/newtype.html) |
| **Missing Default impl** | Detects structs with no-arg `new()` but no `Default` | [Idiom](https://rust-unofficial.github.io/patterns/idioms/default.html) |

### ⚠️ Anti-pattern Inspections

Flags known Rust anti-patterns with explanations and quick fixes:

| Inspection | Description | Reference |
|---|---|---|
| **`#[deny(warnings)]`** | Fragile attribute that breaks builds on Rust upgrades | [Anti-pattern](https://rust-unofficial.github.io/patterns/anti_patterns/deny-warnings.html) |
| **Clone abuse** | Flags `.clone()` calls for review (may be hiding borrow issues) | [Anti-pattern](https://rust-unofficial.github.io/patterns/anti_patterns/borrow_clone.html) |
| **Deref polymorphism** | Detects `Deref`/`DerefMut` impls used as fake inheritance | [Anti-pattern](https://rust-unofficial.github.io/patterns/anti_patterns/deref.html) |

### 🛠️ Quick Fixes

- **Replace borrowed type** — Automatically converts `&String` → `&str`, etc.
- **Generate Builder** — Creates a full Builder struct + impl after your struct
- **Convert to Newtype** — Rewrites `type Foo = Bar;` to `pub struct Foo(pub Bar);`
- **Add Default impl** — Generates `impl Default` delegating to `Self::new()`
- **Replace deny(warnings)** — Converts to `#[warn(warnings)]`

### 📋 Pattern Generation

Insert any of 11 design pattern templates via:

- **Code → Generate Rust Pattern…** menu action
- **Alt+Insert** (Generate popup) in a `.rs` file
- **Rust Patterns tool window** — browse, preview, and insert

Available patterns: **Builder**, **Newtype**, **TypeState**, **Strategy (Closures)**, **Strategy (Trait Objects)**, **Command**, **RAII Guard**, **Visitor**, **Fold**, **Compose Structs**, **Interpreter**

## Requirements

- IntelliJ IDEA 2025.2+
- [Rust plugin](https://plugins.jetbrains.com/plugin/22407-rust) (`com.jetbrains.rust`)

## Installation

1. Build with `./gradlew buildPlugin`
2. Install from **Settings → Plugins → ⚙️ → Install Plugin from Disk…**
3. Select `build/distributions/RustyDesignPatterns-*.zip`

## Project Structure

```
src/main/kotlin/.../rustydesignpatterns/
├── inspections/
│   ├── patterns/              # Pattern detection inspections
│   │   ├── BorrowedTypesInspection.kt
│   │   ├── BuilderPatternInspection.kt
│   │   ├── MissingDefaultImplInspection.kt
│   │   └── NewtypeInspection.kt
│   ├── antipatterns/          # Anti-pattern detection inspections
│   │   ├── CloneAbuseInspection.kt
│   │   ├── DenyWarningsInspection.kt
│   │   └── DerefPolymorphismInspection.kt
│   └── RustPatternsInspectionProvider.kt
├── quickfixes/                # Automated code fixes
│   ├── AddDefaultImplQuickFix.kt
│   ├── BorrowedTypeQuickFix.kt
│   ├── ConvertToNewtypeQuickFix.kt
│   ├── GenerateBuilderQuickFix.kt
│   └── ReplaceDenyWarningsQuickFix.kt
├── generators/                # Pattern template generation
│   ├── GenerateRustPatternAction.kt
│   └── RustPatternTemplates.kt
├── MyToolWindow.kt            # Pattern catalog tool window
└── MyMessageBundle.kt
```

## References

- [Rust Design Patterns](https://rust-unofficial.github.io/patterns/) — the book this plugin is based on
- [IntelliJ Platform SDK](https://plugins.jetbrains.com/docs/intellij/welcome.html)
