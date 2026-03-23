package org.example.githelper.ui

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.CheckBoxList
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.JComponent
import javax.swing.JPanel

class CommitSelectionDialog(
    project: Project,
    private val commits: List<Pair<String, String>>,
    dialogTitle: String
) : DialogWrapper(project, true) {

    private val checkBoxList = CheckBoxList<Pair<String, String>>()

    init {
        title = dialogTitle
        init()
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(BorderLayout(0, 8))
        panel.preferredSize = Dimension(600, 400)
        panel.add(JBLabel("Select commits (newest first):"), BorderLayout.NORTH)

        commits.forEach { commit ->
            checkBoxList.addItem(commit, "${commit.first}  ${commit.second}", false)
        }
        panel.add(JBScrollPane(checkBoxList), BorderLayout.CENTER)

        return panel
    }

    fun getSelectedCommits(): List<Pair<String, String>> {
        val selected = mutableListOf<Pair<String, String>>()
        for (i in 0 until checkBoxList.itemsCount) {
            if (checkBoxList.isItemSelected(i)) {
                checkBoxList.getItemAt(i)?.let { selected.add(it) }
            }
        }
        return selected
    }
}
