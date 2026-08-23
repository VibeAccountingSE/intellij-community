// Copyright 2025 VibeAccountingSE contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.intellij.build

import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.plus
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
      // AI core
      "intellij.agent.workbench.plugin",
      "intellij.mcpserver",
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

    productLayout.skipUnresolvedContentModules = true
  }

  override val baseFileName: String
    get() = "vibe-accounting"

  override fun getProductContentDescriptor(): ProductModulesContentSpec =
    productModules {
      deprecatedInclude("intellij.platform.resources", "META-INF/PlatformLangPlugin.xml")
      deprecatedInclude("vibe.accounting.customization", "vibe-accounting-extras.xml")

      alias("com.intellij.modules.all")

      embeddedModule("intellij.platform.remoteServers.impl")

      module("intellij.platform.customization.min")
      module("intellij.idea.customization.base")

      moduleSet(CommunityModuleSets.ideCommon())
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

  override suspend fun getAdditionalPluginPaths(context: BuildContext): List<Path> = listOf(
    communityHomeDir.resolve("vibe-accounting/bundled-plugins/ide-workspace"),
  )
}
