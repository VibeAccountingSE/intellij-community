// Copyright 2025 VibeAccountingSE contributors. Use of this source code is governed by the Apache 2.0 license.
package com.vibeaccounting.ide.wizard

import com.intellij.ide.impl.OpenProjectTask
import com.intellij.ide.impl.TrustedPaths
import com.intellij.ide.util.projectWizard.WizardContext
import com.intellij.ide.wizard.GeneratorNewProjectWizard
import com.intellij.ide.wizard.NewProjectWizardStepPanel
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.project.ex.ProjectManagerEx
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.wm.impl.welcomeScreen.AbstractActionWithPanel
import com.intellij.openapi.wm.impl.welcomeScreen.ActionGroupPanelWrapper
import com.intellij.openapi.wm.impl.welcomeScreen.FlatWelcomeFrame
import com.intellij.ui.ScrollingUtil
import com.intellij.ui.components.JBList
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.update.UiNotifyConnector
import java.awt.BorderLayout
import java.nio.file.Files
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel

private val LOG = Logger.getInstance("com.vibeaccounting.ide.wizard")

/**
 * Action registered as `WelcomeScreen.CreateNewProject` to provide the full
 * New Project wizard with left-side generator selection for Vibe Accounting.
 *
 * Without the Java plugin, the default welcome screen falls back to a
 * simplified "Create Project" dialog that lacks generator selection.
 * This action replaces that fallback with a proper dialog that collects
 * all [GeneratorNewProjectWizard] extensions and presents them in a
 * split-panel UI (list on the left, wizard UI on the right).
 */
class VibeAccountingNewProjectAction : AnAction(), DumbAware {
  override fun actionPerformed(e: AnActionEvent) {
    VibeAccountingNewProjectDialog().show()
  }

  override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
}

private class VibeAccountingNewProjectDialog : DialogWrapper(ProjectManager.getInstance().defaultProject) {
  private var myPair: com.intellij.openapi.util.Pair<JPanel, JBList<AnAction>>? = null

  init {
    title = "New Project"
    init()
  }

  override fun createCenterPanel(): JComponent {
    val wizardContext = WizardContext(null, disposable)

    val generators = GeneratorNewProjectWizard.EP_NAME.extensionList
      .filter { it.isEnabled() }
      .sortedBy { it.ordinal }

    val actions: List<AnAction> = generators.map { generator ->
      GeneratorWizardAction(generator, wizardContext).also {
        Disposer.register(disposable, it)
      }
    }

    if (actions.isEmpty()) {
      return JPanel()
    }

    val pair = ActionGroupPanelWrapper.createActionGroupPanel(actions, null, disposable)
    myPair = pair

    UiNotifyConnector.doWhenFirstShown(pair.second) {
      ScrollingUtil.ensureSelectionExists(pair.second)
    }
    ActionGroupPanelWrapper.installQuickSearch(pair.second)

    val root = pair.first
    root.minimumSize = JBUI.size(FlatWelcomeFrame.MAX_DEFAULT_WIDTH, FlatWelcomeFrame.DEFAULT_HEIGHT)
    root.preferredSize = JBUI.size(FlatWelcomeFrame.MAX_DEFAULT_WIDTH, FlatWelcomeFrame.DEFAULT_HEIGHT)
    return root
  }

  override fun getPreferredFocusedComponent(): JComponent? {
    val pair = myPair ?: return null
    return FlatWelcomeFrame.getPreferredFocusedComponent(
      com.intellij.openapi.util.Pair.create(pair.first as JPanel?, pair.second as JBList<AnAction?>?)
    )
  }

  override fun createSouthPanel(): JComponent? = null

  override fun getStyle(): DialogStyle = DialogStyle.COMPACT

  override fun createActions(): Array<out javax.swing.Action> = emptyArray()
}

/**
 * Wraps a [GeneratorNewProjectWizard] as an [AbstractActionWithPanel] so it
 * can be displayed in [ActionGroupPanelWrapper]'s split-panel UI.
 */
private class GeneratorWizardAction(
  private val wizard: GeneratorNewProjectWizard,
  private val wizardContext: WizardContext,
) : AbstractActionWithPanel() {

  private var stepPanel: NewProjectWizardStepPanel? = null
  private val createButton = JButton("Create")

  init {
    templatePresentation.text = wizard.name
    templatePresentation.icon = wizard.icon

    createButton.addActionListener {
      onCreateClicked()
    }
  }

  override fun createPanel(): JPanel {
    val step = wizard.createStep(wizardContext)
    val panel = NewProjectWizardStepPanel(step)
    stepPanel = panel

    val wrapper = JPanel(BorderLayout())
    wrapper.add(panel.component as JComponent, BorderLayout.NORTH as Any)
    return wrapper
  }

  override fun getActionButton(): JButton = createButton

  override fun actionPerformed(e: AnActionEvent) {
    // Not used; the panel-based flow handles interaction via createPanel().
  }

  private fun onCreateClicked() {
    val panel = stepPanel ?: return

    if (!panel.validate()) return
    panel.apply()

    val projectPath = wizardContext.projectDirectory
    try {
      Files.createDirectories(projectPath)
    }
    catch (ex: Exception) {
      LOG.warn("Failed to create project directory: $projectPath", ex)
      return
    }

    TrustedPaths.getInstance().setProjectPathTrusted(projectPath, true)

    val options = OpenProjectTask(isNewProject = true)
    val project = ProjectManagerEx.getInstanceEx().openProject(projectPath, options)

    if (project != null) {
      panel.step.setupProject(project)
    }

    // Close the dialog.
    val dialog = DialogWrapper.findInstance(createButton)
    dialog?.close(DialogWrapper.OK_EXIT_CODE)
  }

  override fun dispose() {
    stepPanel = null
  }
}
