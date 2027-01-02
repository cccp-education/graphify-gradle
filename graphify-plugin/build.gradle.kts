
import build.workspace.WorkspaceCatalogCoordinates

plugins {
    `java-library`
    alias(libs.plugins.publish)
    // CNV-27 — ergonomic components facade: gradle-plugin, publishing, quality,
    // lint, kover and hygiene composed from the conventions source tree.
    id("education.cccp.build.components.plugin")
    id("education.cccp.build.functional-test")
    id("education.cccp.build.cucumber")
}

// CNV-HYG-3 — `graphify-plugin/` is the Gradle build directory while the git
// repository root holds `.github/` and `CHANGELOG.md`.
hygieneConventions {
    actionsPinned {
        enabled = true
        rootDir = rootProject.projectDir.parentFile
    }
    changelog {
        enabled = true
        file = "../CHANGELOG.md"
    }
    evals {
        enabled = true
    }
}

group = "education.cccp"
version =
    ws.versions.graphify.plugin
        .get()

// PINS-BOM-5 — channel-aware workspace-bom platform derived from the `ws` catalogue.
val workspaceBomPlatform: String =
    WorkspaceCatalogCoordinates.workspaceBomNotation(
        providers.gradleProperty("channel").getOrElse("central"),
        ws.versions.workspace.bom
            .get(),
    )

dependencies {
    compileOnly(platform(workspaceBomPlatform))
    testImplementation(platform(workspaceBomPlatform))

    // Issue #5 (rollout) — a Gradle plugin/library must not force a Kotlin line
    // onto the consumer's buildscript classpath. `implementation` published
    // `kotlin-stdlib-jdk8:2.5.0`, which collided with the Kotlin embedded in
    // Gradle 9.9.4 (2.4.21). The stdlib is provided by the Gradle runtime.
    compileOnly(kotlin("stdlib-jdk8"))
    api(libs.bundles.jackson)

    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.slf4j.api)
    testRuntimeOnly(libs.logback.classic)
    testImplementation(libs.assertj)
    // N0 contract — the section-scoped version catalog reader (MEMPHIS
    // catalog-contracts), consumed only by the publication hygiene guard.
    testImplementation(ws.catalog.contracts)
    testImplementation(gradleTestKit())
}

tasks.withType<Test> {
    outputs.cacheIf { true }

    // D5R-2 — inject the *published* workspace catalog version resolved by Gradle
    // (from the published catalog pin). The publication hygiene guard must never
    // read a neighbour repository's working tree: that is racy between sessions.
    systemProperty(
        "graphify.publishedCatalog.graphifyVersion",
        ws.versions.graphify.plugin
            .get(),
    )
}

// Exclude the Cucumber runner + step glue from the unit `test` task.
// The convention plugin excludes `*.scenarios.*` by default, but this project
// uses the `graphify.steps` package, so we add a matching filter.
tasks.named<Test>("test") {
    filter {
        excludeTestsMatching("graphify.steps.**")
    }
}

gradlePlugin {
    plugins {
        create("graphify") {
            id = "education.cccp.graphify"
            implementationClass = "graphify.GraphifyPlugin"
            displayName = "Graphify Plugin"
            description = "Gradle plugin for knowledge graph extraction across a workspace."
            tags.set(listOf("knowledge-graph", "workspace", "dependency-analysis", "graphify"))
        }
    }
    website = "https://cccp.education/"
    vcsUrl = "https://github.com/cccp-education/graphify-gradle.git"
}

publishingConventions {
    publicationType = "PLUGIN"
    // CNV-20.7 — published-pin guard from conventions; the expected version is
    // injected from the published workspace catalogue.
    publishedPinArtifact = "graphify-plugin"
    publishedPinExpectedVersion =
        ws.versions.graphify.plugin
            .get()
    publishedPinPluginId = "education.cccp.graphify"
    // Sonatype 130791 — the POM url/scm must point to the exact public
    // repository, never to the organization root (classified "unreachable_repo").
    website = "https://github.com/cccp-education/graphify-gradle"
    vcsUrl = "https://github.com/cccp-education/graphify-gradle.git"
    pomName = "Graphify Gradle Plugin"
    pomDescription = "Gradle plugin for knowledge graph extraction across a workspace."
}
