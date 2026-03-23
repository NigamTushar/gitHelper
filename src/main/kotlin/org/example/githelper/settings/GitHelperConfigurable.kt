package org.example.githelper.settings

import com.intellij.openapi.options.Configurable
import javax.swing.*
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets

class GitHelperConfigurable : Configurable {

    private var confirmForcePush = JCheckBox("Confirm before force push")
    private var confirmHardReset = JCheckBox("Confirm before hard reset")
    private var confirmBranchDelete = JCheckBox("Confirm before branch deletion")
    private var useForcePushWithLease = JCheckBox("Use --force-with-lease (safer)")
    private var defaultSquashCount = JSpinner(SpinnerNumberModel(3, 2, 50, 1))

    override fun getDisplayName() = "Git Helper"

    override fun createComponent(): JComponent {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints().apply {
            anchor = GridBagConstraints.WEST
            insets = Insets(4, 4, 4, 4)
            gridx = 0; fill = GridBagConstraints.HORIZONTAL; weightx = 1.0
        }

        gbc.gridy = 0; panel.add(JLabel("Safety"), gbc)
        gbc.gridy = 1; panel.add(confirmForcePush, gbc)
        gbc.gridy = 2; panel.add(confirmHardReset, gbc)
        gbc.gridy = 3; panel.add(confirmBranchDelete, gbc)
        gbc.gridy = 4; panel.add(useForcePushWithLease, gbc)

        gbc.gridy = 5; panel.add(Box.createVerticalStrut(12), gbc)
        gbc.gridy = 6; panel.add(JLabel("Defaults"), gbc)

        val squashPanel = JPanel().apply {
            layout = BoxLayout(this, BoxLayout.X_AXIS)
            add(JLabel("Default squash commit count: "))
            add(defaultSquashCount)
        }
        gbc.gridy = 7; panel.add(squashPanel, gbc)

        gbc.gridy = 8; gbc.weighty = 1.0; panel.add(JPanel(), gbc)

        reset()
        return panel
    }

    override fun isModified(): Boolean {
        val s = GitHelperSettings.getInstance().state
        return confirmForcePush.isSelected != s.confirmForcePush ||
                confirmHardReset.isSelected != s.confirmHardReset ||
                confirmBranchDelete.isSelected != s.confirmBranchDelete ||
                useForcePushWithLease.isSelected != s.useForcePushWithLease ||
                (defaultSquashCount.value as Int) != s.defaultSquashCount
    }

    override fun apply() {
        val s = GitHelperSettings.getInstance().state
        s.confirmForcePush = confirmForcePush.isSelected
        s.confirmHardReset = confirmHardReset.isSelected
        s.confirmBranchDelete = confirmBranchDelete.isSelected
        s.useForcePushWithLease = useForcePushWithLease.isSelected
        s.defaultSquashCount = defaultSquashCount.value as Int
    }

    override fun reset() {
        val s = GitHelperSettings.getInstance().state
        confirmForcePush.isSelected = s.confirmForcePush
        confirmHardReset.isSelected = s.confirmHardReset
        confirmBranchDelete.isSelected = s.confirmBranchDelete
        useForcePushWithLease.isSelected = s.useForcePushWithLease
        defaultSquashCount.value = s.defaultSquashCount
    }
}
