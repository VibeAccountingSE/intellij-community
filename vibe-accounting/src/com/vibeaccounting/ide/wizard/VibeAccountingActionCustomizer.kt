// Copyright 2025 VibeAccountingSE contributors. Use of this source code is governed by the Apache 2.0 license.
package com.vibeaccounting.ide.wizard

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.actionSystem.impl.ActionConfigurationCustomizer

/**
 * Puts the VA New Project wizard behind `WelcomeScreen.CreateNewProject`.
 *
 * The bundled Java plugin registers its own action under that ID. Registering ours in XML as
 * well makes one of the two fail with a duplicate-ID error, so we replace the action once all
 * plugins have registered theirs.
 */
internal class VibeAccountingActionCustomizer : ActionConfigurationCustomizer,
                                                ActionConfigurationCustomizer.SyncHeavyCustomizeStrategy {
  override fun customize(actionManager: ActionManager) {
    val action = VibeAccountingNewProjectAction()
    action.templatePresentation.text = "New Project"
    if (actionManager.getAction(ACTION_ID) == null) {
      actionManager.registerAction(ACTION_ID, action)
    }
    else {
      actionManager.replaceAction(ACTION_ID, action)
    }
    val group = actionManager.getAction(GROUP_ID) as? DefaultActionGroup
    if (group != null && !group.containsAction(action)) {
      group.add(action, actionManager)
    }
  }

  private companion object {
    const val ACTION_ID = "WelcomeScreen.CreateNewProject"
    const val GROUP_ID = "NewProjectOrModuleGroup"
  }
}
