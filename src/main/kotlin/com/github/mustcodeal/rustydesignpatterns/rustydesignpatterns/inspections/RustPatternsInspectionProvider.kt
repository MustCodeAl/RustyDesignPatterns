package com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections

import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.antipatterns.CloneAbuseInspection
import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.antipatterns.DenyWarningsInspection
import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.antipatterns.DerefPolymorphismInspection
import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.patterns.BorrowedTypesInspection
import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.patterns.BuilderPatternInspection
import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.patterns.MissingDefaultImplInspection
import com.github.mustcodeal.rustydesignpatterns.rustydesignpatterns.inspections.patterns.NewtypeInspection
import com.intellij.codeInspection.InspectionToolProvider
import com.intellij.codeInspection.LocalInspectionTool

/**
 * Provides all Rust design pattern and antipattern inspections to the IntelliJ platform.
 */
class RustPatternsInspectionProvider : InspectionToolProvider {

    override fun getInspectionClasses(): Array<Class<out LocalInspectionTool>> = arrayOf(
        // Pattern inspections
        BorrowedTypesInspection::class.java,
        BuilderPatternInspection::class.java,
        NewtypeInspection::class.java,
        MissingDefaultImplInspection::class.java,
        // Antipattern inspections
        DenyWarningsInspection::class.java,
        CloneAbuseInspection::class.java,
        DerefPolymorphismInspection::class.java,
    )
}


