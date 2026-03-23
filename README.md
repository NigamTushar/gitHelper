# Git Helper — Advanced Git Shortcuts for Android Studio & IntelliJ IDEA

A productivity plugin that turns complex multi-step Git operations into single-click actions with safety confirmations and clean UI.

## Features

| # | Feature | What it does |
|---|---------|-------------|
| 1 | **Undo Last Commit (Keep Changes)** | `git reset --soft HEAD~1` — removes the commit but keeps all changes staged |
| 2 | **Hard Undo Last Commit** | `git reset --hard HEAD~1` — permanently discards the last commit and all changes (requires typing `DELETE` to confirm) |
| 3 | **Squash Last N Commits** | Combines N recent commits into one with a custom message |
| 4 | **Edit Last Commit Message** | Amends the commit message with optional force push |
| 5 | **Move Changes to New Branch** | Creates a new branch and carries over all uncommitted changes |
| 6 | **Delete All Merged Branches** | Finds and deletes local branches already merged into the current branch (excludes `main`/`master`) |
| 7 | **Partial Stash (Selected Files)** | Stash only specific files instead of everything |
| 8 | **Multi-Commit Cherry-Pick** | Visual commit selector to cherry-pick multiple commits in order |
| 9 | **Remove File from Last Commit** | Unstages a file from the last commit, amends it, and optionally force pushes |

## Safety

- Confirmation dialogs before every destructive operation (force push, hard reset, branch deletion)
- Hard reset requires typing `DELETE` to proceed
- Force push uses `--force-with-lease` by default (configurable)
- All operations run in background threads with progress indicators

## Installation

### From Disk
1. Download the latest `githubActions-2.0.0.zip` from [Releases](../../releases)
2. In Android Studio / IntelliJ: **Settings → Plugins → ⚙️ → Install Plugin from Disk**
3. Select the zip file
4. Restart the IDE

### Build from Source
```bash
git clone https://github.com/your-username/git-helper-plugin.git
cd git-helper-plugin
./gradlew clean buildPlugin
```
The plugin zip will be at `build/distributions/githubActions-2.0.0.zip`.

## Usage

All actions are available in two places:

- **Right-click context menu** → Git Helper (in editor, editor tabs, project tree)
- **Top-level menu bar** → Git Helper

You can also find all actions via the command palette: `Cmd+Shift+A` (macOS) / `Ctrl+Shift+A` (Windows/Linux) and search for the action name.

## Settings

**Settings → Tools → Git Helper**

- Confirm before force push (default: on)
- Confirm before hard reset (default: on)
- Confirm before branch deletion (default: on)
- Use `--force-with-lease` instead of `--force` (default: on)
- Default squash commit count (default: 3)

## Compatibility

- IntelliJ IDEA 2023.3+
- Android Studio Iguana+
- Requires Git4Idea plugin (bundled with IDE)

## Tech Stack

- Kotlin
- IntelliJ Platform SDK
- Git4Idea API
- Gradle (Kotlin DSL)

## Project Structure

```
src/main/kotlin/org/example/githelper/
├── actions/          # AnAction classes for each feature
├── service/          # GitCommandService, NotificationService
├── settings/         # Persistent settings + configurable UI
└── ui/               # Custom dialogs (file picker, commit selector)
```

## License

MIT
