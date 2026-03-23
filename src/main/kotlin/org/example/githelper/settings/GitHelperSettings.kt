package org.example.githelper.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(name = "GitHelperSettings", storages = [Storage("GitHelperSettings.xml")])
class GitHelperSettings : PersistentStateComponent<GitHelperSettings.State> {

    data class State(
        var confirmForcePush: Boolean = true,
        var confirmHardReset: Boolean = true,
        var confirmBranchDelete: Boolean = true,
        var useForcePushWithLease: Boolean = true,
        var defaultSquashCount: Int = 3
    )

    private var myState = State()

    override fun getState(): State = myState
    override fun loadState(state: State) { myState = state }

    companion object {
        fun getInstance(): GitHelperSettings =
            ApplicationManager.getApplication().getService(GitHelperSettings::class.java)
    }
}
