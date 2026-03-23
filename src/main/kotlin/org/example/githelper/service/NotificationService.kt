package org.example.githelper.service

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.Service
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project

@Service(Service.Level.PROJECT)
class NotificationService(private val project: Project) {

    companion object {
        private val LOG = Logger.getInstance(NotificationService::class.java)
        private const val GROUP_ID = "GitHelper.Notifications"

        fun getInstance(project: Project): NotificationService =
            project.getService(NotificationService::class.java)
    }

    fun info(content: String) = notify(content, NotificationType.INFORMATION)
    fun warn(content: String) = notify(content, NotificationType.WARNING)
    fun error(content: String) = notify(content, NotificationType.ERROR)

    private fun notify(content: String, type: NotificationType) {
        try {
            NotificationGroupManager.getInstance()
                .getNotificationGroup(GROUP_ID)
                .createNotification("Git Helper", content, type)
                .notify(project)
        } catch (e: Exception) {
            LOG.info("GitHelper: $content")
        }
    }
}
