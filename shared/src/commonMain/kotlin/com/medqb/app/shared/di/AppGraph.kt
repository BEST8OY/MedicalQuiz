package com.medqb.app.shared.di

/**
 * Common application dependency graph facade composed from layered graph interfaces.
 * Platform-specific graphs (`AndroidAppGraph`, `DesktopAppGraph`) extend this and add `@DependencyGraph`.
 */
interface AppGraph : FeatureGraph
