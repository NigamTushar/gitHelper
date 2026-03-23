package org.example.githelper.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import git4idea.GitUtil
import git4idea.commands.Git
import git4idea.commands.GitCommand
import git4idea.commands.GitCommandResult
import git4idea.commands.GitLineHandler
import git4idea.repo.GitRepository

@Service(Service.Level.PROJECT)
class GitCommandService(private val project: Project) {

    companion object {
        private val LOG = Logger.getInstance(GitCommandService::class.java)

        fun getInstance(project: Project): GitCommandService =
            project.getService(GitCommandService::class.java)
    }

    fun getRepository(): GitRepository? {
        val repos = GitUtil.getRepositoryManager(project).repositories
        return repos.firstOrNull()
    }

    fun getRepositoryForFile(file: com.intellij.openapi.vfs.VirtualFile): GitRepository? {
        return GitUtil.getRepositoryManager(project).getRepositoryForFile(file)
    }

    fun getCurrentBranch(repo: GitRepository): String? = repo.currentBranch?.name

    fun run(repo: GitRepository, command: GitCommand, vararg params: String): GitCommandResult {
        val handler = GitLineHandler(project, repo.root, command)
        params.forEach { handler.addParameters(it) }
        LOG.info("Running: git ${command.name()} ${params.joinToString(" ")}")
        val result = Git.getInstance().runCommand(handler)
        if (!result.success()) {
            LOG.warn("Failed: git ${command.name()} — ${result.errorOutputAsJoinedString}")
        }
        return result
    }

    fun hasParentCommit(repo: GitRepository): Boolean {
        return run(repo, GitCommand.REV_PARSE, "--verify", "HEAD~1").success()
    }

    fun getCommitLog(repo: GitRepository, count: Int): List<Pair<String, String>> {
        val result = run(repo, GitCommand.LOG, "--oneline", "--no-decorate", "-$count")
        if (!result.success()) return emptyList()
        return result.output.map { line ->
            val parts = line.split(" ", limit = 2)
            parts[0] to parts.getOrElse(1) { "" }
        }
    }

    fun getStashList(repo: GitRepository): List<Pair<String, String>> {
        val result = run(repo, GitCommand.STASH, "list")
        if (!result.success()) return emptyList()
        return result.output.mapIndexed { index, line ->
            "stash@{$index}" to line
        }
    }

    fun getMergedBranches(repo: GitRepository): List<String> {
        val result = run(repo, GitCommand.BRANCH, "--merged")
        if (!result.success()) return emptyList()
        val current = getCurrentBranch(repo)
        return result.output
            .map { it.trim() }
            .filter { !it.startsWith("*") && it != current && it != "main" && it != "master" }
    }

    fun getModifiedFiles(repo: GitRepository): List<String> {
        val result = run(repo, GitCommand.STATUS, "--porcelain")
        if (!result.success()) return emptyList()
        return result.output
            .filter { it.isNotBlank() }
            .map { it.substring(3).trim() }
    }

    fun getStashDiff(repo: GitRepository, stashRef: String): String {
        val result = run(repo, GitCommand.STASH, "show", "-p", stashRef)
        return if (result.success()) result.output.joinToString("\n") else "Could not load diff."
    }
}
