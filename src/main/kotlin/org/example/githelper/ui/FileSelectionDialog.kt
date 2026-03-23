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

class FileSelectionDialog(
    project: Project,
    private val files: List<String>,
    dialogTitle: String
) : DialogWrapper(project, true) {

    private val checkBoxList = CheckBoxList<String>()

    init {
        title = dialogTitle
        init()
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(BorderLayout(0, 8))
        panel.preferredSize = Dimension(500, 350)
        panel.add(JBLabel("Select files:"), BorderLayout.NORTH)

        files.forEach { checkBoxList.addItem(it, it, false) }
        panel.add(JBScrollPane(checkBoxList), BorderLayout.CENTER)

        return panel
    }

    fun getSelectedFiles(): List<String> {
        val selected = mutableListOf<String>()
        for (i in 0 until checkBoxList.itemsCount) {
            if (checkBoxList.isItemSelected(i)) {
                checkBoxList.getItemAt(i)?.let { selected.add(it) }
            }
        }
        return selected
    }
}
