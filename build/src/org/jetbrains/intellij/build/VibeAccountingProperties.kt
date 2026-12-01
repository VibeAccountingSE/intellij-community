// Copyright 2025 VibeAccountingSE contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.intellij.build

import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.plus
import org.jetbrains.intellij.build.productLayout.CommunityProductFragments
import org.jetbrains.intellij.build.productLayout.CommunityModuleSets
import org.jetbrains.intellij.build.productLayout.DEFAULT_BUNDLED_PLUGINS
import org.jetbrains.intellij.build.productLayout.ProductModulesContentSpec
import org.jetbrains.intellij.build.productLayout.productModules
import java.nio.file.Path

open class VibeAccountingProperties(
  private val communityHomeDir: Path,
) : JetBrainsProductProperties() {
  init {
    platformPrefix = "VibeAccounting"
    applicationInfoModule = "vibe.accounting.customization"
    scrambleMainJar = false
    useSplash = true
    buildCrossPlatformDistribution = true
    buildSourcesArchive = false

    productLayout.productImplementationModules = listOf(
      "intellij.platform.starter",
      "vibe.accounting.customization",
    )

    productLayout.bundledPluginModules = DEFAULT_BUNDLED_PLUGINS + persistentListOf(
      // Java: required by Multi-Project Workspace 263.x (intellij.java.backend)
      "intellij.java.plugin",
      // AI core
      "intellij.mcpserver.plugin",
      // File editing support
      "intellij.json",
      "intellij.yaml",
      "intellij.markdown",
      "intellij.properties",
      "intellij.editorconfig.plugin",
      "intellij.toml",
      // Version control
      "intellij.vcs.git",
      "intellij.vcs.git.commit.modal",
      "intellij.vcs.github",
      // IDE essentials
      "intellij.terminal",
      "intellij.grazie",
      "intellij.sh.plugin",
    )

    productLayout.pluginLayouts = lazy {
      getCommunityRepositoryPlugins() + persistentListOf(JavaPluginLayout.javaPlugin())
    }

    productLayout.skipUnresolvedContentModules = true
  }

  override val baseFileName: String
    get() = "vibe-accounting"

  override fun getProductContentDescriptor(): ProductModulesContentSpec =
    productModules {
      // Java IDE base (platform core, remote servers, Java IDE resources): the bundled Java plugin needs it
      include(CommunityProductFragments.javaIdeBaseFragment())
      deprecatedInclude("vibe.accounting.customization", "vibe-accounting-extras.xml")

      // Multi-Project Workspace 263.x requires com.intellij.modules.idea and the Java plugin
      alias("com.intellij.modules.idea")
      alias("com.intellij.modules.java-capable")

      module("intellij.platform.customization.min")
      module("intellij.idea.customization.base")

      moduleSet(CommunityModuleSets.ideCommon())
      // the bundled Compose plugin needs the Compose runtime
      moduleSet(CommunityModuleSets.composeRuntime())
      moduleSet(CommunityModuleSets.platformResourceDefaults())
      moduleSet(CommunityModuleSets.rdCommon())
    }

  override fun createWindowsCustomizer(projectHome: Path) =
    windowsCustomizer(projectHome) {
      fullName { "Vibe Accounting" }
      installDirNameHandler { "VibeAccounting" }
    }

  override fun createLinuxCustomizer(projectHome: Path) =
    linuxCustomizer(projectHome) {
      rootDirectoryName { _, _ -> "vibe-accounting" }
    }

  override fun createMacCustomizer(projectHome: Path) =
    macCustomizer(projectHome) {
      bundleIdentifier = "com.vibeaccounting.ide"
      rootDirectoryName { _, _ -> "Vibe Accounting.app" }
    }

  override fun getSystemSelector(
    appInfo: ApplicationInfoProperties,
    buildNumber: String,
  ): String = "VibeAccounting0.1"

  override fun getBaseArtifactName(
    appInfo: ApplicationInfoProperties,
    buildNumber: String,
  ): String = "vibe-accounting-${appInfo.fullVersion}"

  override fun getOutputDirectoryName(
    appInfo: ApplicationInfoProperties,
  ): String = "vibe-accounting"

  override fun getAdditionalPluginPaths(context: BuildContext): List<Path> = listOf(
    communityHomeDir.resolve("vibe-accounting/bundled-plugins/ide-workspace"),
  )
}
