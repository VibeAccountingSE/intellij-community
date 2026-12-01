// Copyright 2025 VibeAccountingSE contributors. Use of this source code is governed by the Apache 2.0 license.
import org.jetbrains.intellij.build.BuildLifetime
import org.jetbrains.intellij.build.BuildOptions
import org.jetbrains.intellij.build.BuildPaths.Companion.COMMUNITY_ROOT
import org.jetbrains.intellij.build.VibeAccountingProperties
import org.jetbrains.intellij.build.impl.buildDistributions
import org.jetbrains.intellij.build.impl.createBuildContext

object VibeAccountingInstallersBuildTarget {
  @JvmStatic
  fun main(args: Array<String>) {
    BuildLifetime().use { lifetime ->
      val options = BuildOptions()
      options.buildStepsToSkip = options.buildStepsToSkip + setOf(
        BuildOptions.SEARCHABLE_OPTIONS_INDEX_STEP,
        BuildOptions.NON_BUNDLED_PLUGINS_STEP,
        BuildOptions.VALIDATE_PLUGINS_TO_BE_PUBLISHED,
      )
      options.setTargetOsAndArchToCurrent()
      val context = createBuildContext(
        projectHome = COMMUNITY_ROOT.communityRoot,
        productProperties = VibeAccountingProperties(COMMUNITY_ROOT.communityRoot),
        setupTracer = true,
        options = options,
        lifetime = lifetime,
      )
      context.compileModules(moduleNames = null)
      buildDistributions(context)
    }
  }
}
