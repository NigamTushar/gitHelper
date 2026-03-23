package org.example.githelper.actions

import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.ui.Messages
import git4idea.commands.GitCommand
import org.example.githelper.ui.CommitSelectionDialog

class MultiCherryPickAction : BaseGitAction(
    "Multi-Commit Cherry-Pick",
    "Cherry-pick multiple commits from history"
) {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val repo = git(project).getRepository() ?: run {
            notify(project).error("No Git repository found.")
            return
        }

        runInBackground(project, "Loading commit history...") {
            val commits = git(project).getCommitLog(repo, 30)
            if (commits.isEmpty()) {
                notify(project).error("No commits found.")
                return@runInBackground
            }
            ApplicationManager.getApplication().invokeLater {
                val dialog = CommitSelectionDialog(project, commits, "Select Commits to Cherry-Pick")
                if (!dialog.showAndGet()) return@invokeLater
                val selected = dialog.getSelectedCommits()
                if (selected.isEmpty()) {
                    notify(project).warn("No commits selected.")
                    return@invokeLater
                }
                val preview = selected.joinToString("\n") { "${it.first} ${it.second}" }
                if (Messages.showYesNoDialog(
                        project, "Cherry-pick these ${selected.size} commits?\n\n$preview",
                        "Confirm Cherry-Pick", Messages.getQuestionIcon()
                    ) != Messages.YES
                ) return@invokeLater

                runInBackground(project, "Cherry-picking...") { indicator ->
                    var success = 0
                    for (commit in selected.reversed()) {
                        indicator.text = "Cherry-picking ${commit.first}..."
                        val result = git(project).run(repo, GitCommand.CHERRY_PICK, commit.first)
                        if (result.success()) success++
                        else {
                            val err = result.errorOutputAsJoinedString
                            if (err.contains("conflict", ignoreCase = true)) {
                                notify(project).warn("Conflict on ${commit.first}. $success applied.\nResolve then: git cherry-pick --continue")
                            } else {
                                notify(project).error("Failed on ${commit.first}: $err")
                            }
                            repo.update()
                            return@runInBackground
                        }
                    }
                    notify(project).info("Cherry-picked $success commits.")
                    repo.update()
                }
            }
        }
    }
}
