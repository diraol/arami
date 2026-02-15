package br.eng.diraol.arami

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

fun VersionCatalog.library(name: String) = findLibrary(name).get()
fun VersionCatalog.version(name: String) = findVersion(name).get().toString()
fun VersionCatalog.plugin(name: String) = findPlugin(name).get()
