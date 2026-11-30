package com.nexora.app.ai

/** Reusable, app-neutral offline assistant foundation. */
data class AiTaskRecord(val title: String, val time: String, val completed: Boolean)
data class AiWorkspaceSnapshot(val tasks: List<AiTaskRecord> = emptyList())
data class AiReply(val text: String, val source: ReplySource = ReplySource.LOCAL_RULE)
enum class ReplySource { LOCAL_RULE, ON_DEVICE_MODEL }

interface NexoraAssistant {
    fun reply(message: String, workspace: AiWorkspaceSnapshot): AiReply
}

/**
 * Initial deterministic assistant. It only uses the workspace snapshot passed by
 * the host app and performs no network access. It is not presented as an LLM.
 */
class OfflineNexoraAssistant : NexoraAssistant {
    override fun reply(message: String, workspace: AiWorkspaceSnapshot): AiReply {
        val query = message.trim().lowercase()
        if (query.isBlank()) return AiReply("پیامت خالیه. چیزی بپرس تا کمکت کنم.")
        val persian = query.any { it in '\u0600'..'\u06FF' }
        val tasks = workspace.tasks
        val completed = tasks.count { it.completed }
        val remaining = tasks.size - completed

        return when {
            containsAny(query, "سلام", "درود", "hello", "hi", "hey") ->
                AiReply(if (persian) "سلام! من دستیار آفلاین NEXORA هستم. فعلاً می‌تونم بر اساس اطلاعات ثبت‌شده در برنامه کمکت کنم." else "Hi! I'm NEXORA's offline assistant. I can help using information saved in the app.")
            containsAny(query, "راهنما", "چه کار", "کمک", "help", "what can you do") ->
                AiReply(if (persian) "می‌تونی درباره تعداد کارها، کارهای باقی‌مانده و کارهای انجام‌شده بپرسی. با تکمیل بخش‌های دیگر، اطلاعات اهداف، عادت‌ها و پروژه‌ها هم اضافه می‌شن." else "You can ask about task totals, completed tasks, and remaining tasks. Goals, habits, and projects will be added as those modules are implemented.")
            containsAny(query, "باقی", "مانده", "pending", "remaining", "left", "unfinished") ->
                if (tasks.isEmpty()) AiReply(if (persian) "هنوز کاری در NEXORA ثبت نشده؛ اول یک وظیفه اضافه کن." else "There are no tasks saved in NEXORA yet. Add a task first.")
                else AiReply(if (persian) "$remaining کار باقی مانده." else "$remaining task(s) remaining.")
            containsAny(query, "انجام", "تکمیل", "completed", "done", "finished") ->
                if (tasks.isEmpty()) AiReply(if (persian) "هنوز داده‌ای برای بررسی وجود نداره." else "There is no task data to review yet.")
                else AiReply(if (persian) "$completed کار از " + tasks.size + " کار ثبت‌شده انجام شده." else "$completed of " + tasks.size + " saved tasks are completed.")
            containsAny(query, "وظیفه", "کارها", "کارام", "تسک", "task", "tasks", "today", "امروز") ->
                if (tasks.isEmpty()) AiReply(if (persian) "هنوز هیچ وظیفه‌ای ثبت نکردی. از صفحه اصلی یک کار اضافه کن تا بتونم درباره‌اش راهنمایی‌ات کنم." else "You haven't saved any tasks yet. Add one on the home screen and I can help you review it.")
                else {
                    val summary = if (persian) "الان " + tasks.size + " کار ثبت شده: $completed انجام‌شده و $remaining باقی‌مانده." else "You have " + tasks.size + " saved tasks: $completed completed and $remaining remaining."
                    val pendingTitles = tasks.filterNot { it.completed }.take(3).joinToString("، ") { it.title }
                    AiReply(if (pendingTitles.isBlank()) summary else summary + "\n" + (if (persian) "کارهای باز" else "Open tasks") + ": " + pendingTitles)
                }
            else -> AiReply(if (persian) "فعلاً نسخه آفلاین اولیه‌ام فقط می‌تونه درباره وظایف ثبت‌شده و وضعیت انجام‌شدنشون پاسخ بده. سؤال رو درباره کارهات مطرح کن." else "My initial offline version can currently answer questions about saved tasks and their completion status. Ask me something about your tasks.")
        }
    }

    private fun containsAny(text: String, vararg terms: String): Boolean = terms.any { text.contains(it) }
}
