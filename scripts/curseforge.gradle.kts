import me.modmuss50.mpp.ModPublishExtension
import me.modmuss50.mpp.MppPlugin
import me.modmuss50.mpp.ReleaseType
import java.security.MessageDigest

buildscript {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies { classpath("me.modmuss50:mod-publish-plugin:2.1.1") }
}

val modVersion = property("mod.version").toString()
val modName = property("mod.name").toString()
val cfId = property("curseforge.projectId").toString()
val channel = property("curseforge.releaseType").toString()
val releaseType = when (channel) {
    "alpha" -> ReleaseType.ALPHA
    "beta" -> ReleaseType.BETA
    "release" -> ReleaseType.STABLE
    else -> error("Unknown curseforge.releaseType: $channel")
}
val flags = gradle.startParameter.projectProperties
val preview = flags["publish.dryRun"]?.toBooleanStrict() ?: true
val token = providers.environmentVariable("CURSEFORGE_TOKEN").orElse(providers.gradleProperty("curseforge.token"))
val notes = file("docs/curseforge/changelog-$modVersion.md").readText().trim()
val selected = subprojects.filter { flags["publish.node"] == null || it.name == flags["publish.node"] }.sortedBy { it.name }
require(selected.isNotEmpty()) { "No matching Stonecutter node" }
require(cfId.matches(Regex("[1-9][0-9]*")) &&
    notes.lineSequence().first() == "## $modName $modVersion" && notes.substringAfter('\n', "").isNotBlank()) {
    "Check project ID and changelog for $modVersion"
}
if (!preview) {
    require(flags["publish.confirm"] == "$cfId/$modVersion/$channel") { "Use scripts/publish.ps1 to confirm the release" }
    require(!token.orNull.isNullOrBlank()) { "Set CURSEFORGE_TOKEN or curseforge.token in your user Gradle home" }
}

// Even when resuming a partial upload, all nodes must pass their build and tests first.
val checkRelease = tasks.register("verifyAllVersions") {
    group = "verification"
    dependsOn(subprojects.map { "${it.path}:build" })
}
tasks.register("publishAllVersions") {
    group = "publishing"
    dependsOn(selected.map { "${it.path}:publishMods" })
}

val sums = file("build/curseforge/$modVersion/SHA256SUMS.txt")
val expected = if (sums.isFile) sums.readLines().filter { it.isNotBlank() }.associate {
    it.substringAfter("  jars/") to it.substringBefore("  ")
} else null

selected.forEachIndexed { index, node ->
    node.pluginManager.apply(MppPlugin::class.java)
    node.afterEvaluate {
        val mc = property("deps.minecraft").toString()
        val loader = name.substringAfterLast('-')
        require(name == "$mc-$loader" && loader in setOf("forge", "neoforge")) { "Invalid node $name" }
        val archive = tasks.named<AbstractArchiveTask>(if (loader == "forge") "remapJar" else "jar").flatMap { it.archiveFile }
        val jdk = extensions.getByType<JavaPluginExtension>().toolchain.languageVersion.get().asInt()
        val filename = "${property("mod.id")}-$loader-$modVersion+$mc.jar"
        checkRelease.configure {
            doLast {
                val jar = archive.get().asFile
                require(jar.isFile && jar.name == filename) { "Expected $filename, got $jar" }
                val hash = MessageDigest.getInstance("SHA-256").digest(jar.readBytes()).toHexString()
                require(expected == null || expected[filename] == hash) { "$filename does not match $sums" }
                logger.lifecycle("$filename  SHA-256 $hash")
            }
        }
        extensions.configure<ModPublishExtension> {
            file.set(archive)
            version.set("$modVersion+$mc")
            displayName.set("$modName $modVersion - MC $mc ($loader)")
            modLoaders.add(loader)
            type.set(releaseType)
            changelog.set(notes)
            dryRun.set(preview)
            curseforge {
                projectId.set(cfId)
                if (preview) accessToken.set("dry-run") else accessToken.set(token)
                minecraftVersions.add(mc)
                javaVersions.add(JavaVersion.toVersion(jdk))
                client.set(true)
                server.set(true)
                optional("jei", "jade", "applied-energistics-2")
                if (node.hasProperty("vers.optional.patchouli")) optional("patchouli")
                if (node.hasProperty("deps.mod.farmersdelight")) optional("farmers-delight")
                if (node.hasProperty("deps.opt.create")) optional("create")
                if (node.hasProperty("deps.dev.emi")) optional("emi")
            }
        }
        tasks.named("publishCurseforge") {
            dependsOn(checkRelease)
            if (index > 0) mustRunAfter("${selected[index - 1].path}:publishCurseforge")
        }
    }
}
