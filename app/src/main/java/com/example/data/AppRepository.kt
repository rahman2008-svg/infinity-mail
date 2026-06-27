package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Calendar

class AppRepository(private val appDao: AppDao) {

    val accounts: Flow<List<AccountEntity>> = appDao.getAccounts()
    val allEmails: Flow<List<EmailEntity>> = appDao.getAllEmails()
    val contacts: Flow<List<ContactEntity>> = appDao.getContacts()
    val calendarEvents: Flow<List<CalendarEventEntity>> = appDao.getCalendarEvents()

    fun getEmailsForAccount(accountId: String): Flow<List<EmailEntity>> {
        return appDao.getEmailsForAccount(accountId)
    }

    fun getEmailsForFolder(accountId: String, folder: String): Flow<List<EmailEntity>> {
        return appDao.getEmailsForFolder(accountId, folder)
    }

    fun getEmailByIdFlow(id: Long): Flow<EmailEntity?> {
        return appDao.getEmailByIdFlow(id)
    }

    suspend fun getEmailById(id: Long): EmailEntity? {
        return appDao.getEmailById(id)
    }

    suspend fun insertEmail(email: EmailEntity): Long {
        return appDao.insertEmail(email)
    }

    suspend fun updateEmail(email: EmailEntity) {
        appDao.updateEmail(email)
    }

    suspend fun deleteEmailById(id: Long) {
        appDao.deleteEmailById(id)
    }

    suspend fun insertContact(contact: ContactEntity): Long {
        return appDao.insertContact(contact)
    }

    suspend fun insertCalendarEvent(event: CalendarEventEntity): Long {
        return appDao.insertCalendarEvent(event)
    }

    suspend fun deleteCalendarEvent(event: CalendarEventEntity) {
        appDao.deleteCalendarEvent(event)
    }

    suspend fun checkAndSeedDatabase() {
        val existingAccounts = appDao.getAccounts().first()
        if (existingAccounts.isEmpty()) {
            seedData()
        }
    }

    private suspend fun seedData() {
        // 1. Insert Default Accounts
        val primaryAccount = AccountEntity(
            email = "nexvoralabsofc@gmail.com",
            name = "Nexvora Labs",
            avatarColorHex = "#2196F3" // Blue
        )
        val secondaryAccount = AccountEntity(
            email = "work@infinity.plus",
            name = "Nexvora Corporate",
            avatarColorHex = "#9C27B0" // Purple
        )
        appDao.insertAccount(primaryAccount)
        appDao.insertAccount(secondaryAccount)

        // 2. Insert Default Contacts
        val defaultContacts = listOf(
            ContactEntity(name = "Bill Gates", email = "billg@microsoft.com", phone = "+1 (425) 882-8080", company = "Microsoft", avatarColorHex = "#00A4EF"),
            ContactEntity(name = "Satya Nadella", email = "satyan@microsoft.com", phone = "+1 (425) 555-0199", company = "Microsoft", avatarColorHex = "#7F3FBF"),
            ContactEntity(name = "Sundar Pichai", email = "sundar@google.com", phone = "+1 (650) 253-0000", company = "Google", avatarColorHex = "#34A853"),
            ContactEntity(name = "Sam Altman", email = "sam@openai.com", phone = "+1 (415) 555-2311", company = "OpenAI", avatarColorHex = "#00A29A"),
            ContactEntity(name = "Jensen Huang", email = "jensen@nvidia.com", phone = "+1 (408) 486-2000", company = "NVIDIA", avatarColorHex = "#76B900"),
            ContactEntity(name = "Elon Musk", email = "elon@spacex.com", phone = "+1 (310) 363-6000", company = "SpaceX", avatarColorHex = "#E01E3F"),
            ContactEntity(name = "Infinity AI Assistant", email = "ai@infinity.plus", phone = "N/A", company = "Infinity Mail+", avatarColorHex = "#673AB7")
        )
        appDao.insertContacts(defaultContacts)

        // 3. Insert Default Emails for primaryAccount
        val now = System.currentTimeMillis()
        val hour = 3600000L
        val day = 86400000L

        val defaultEmails = listOf(
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Satya Nadella",
                senderEmail = "satyan@microsoft.com",
                recipientEmail = "nexvoralabsofc@gmail.com",
                subject = "Weekly Performance Review & Collaboration Plans",
                body = "Hi team,\n\nI was reviewing the build results and visual layouts of the new Infinity Mail+ client. I must say, the Material Design 3 interface is stunning! The clean typography, edge-to-edge screens, and elegant transitions make it a true masterpiece.\n\nI would love to set up a quick sync today to discuss how we can integrate your customized layout directly with our enterprise protocols. Let me know if 11:00 AM works for you.\n\nKeep up the spectacular work!\n\nBest regards,\nSatya Nadella\nCEO, Microsoft",
                timestamp = now - 20 * 60 * 1000, // 20 mins ago
                isRead = false,
                isStarred = true,
                folder = "Inbox",
                isFocused = true
            ),
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Infinity AI Assistant",
                senderEmail = "ai@infinity.plus",
                recipientEmail = "nexvoralabsofc@gmail.com",
                subject = "Welcome to Infinity Mail+ (Your Intelligent Copilot)",
                body = "Welcome to your premium email client, Infinity Mail+!\n\nWe have built a fully featured clone of Microsoft Outlook with advanced AI enhancements. Here is what you can do:\n\n1. Swipe between Focus and Other Mailboxes seamlessly.\n2. Tap the blue Infinity AI button in the top bar or floating assistant to help you write emails, brainstorm ideas, or ask general questions.\n3. In any email detail view, tap 'Summarize Thread' to instantly digest long email communications.\n4. Use the bottom navigation to switch between Mail, Search, Calendar, and People.\n\nTo try out the AI features, make sure your Gemini API Key is entered in the Secrets panel in AI Studio.\n\nEnjoy a smarter, beautiful inbox experience!\n\nBest,\nYour Infinity AI Assistant",
                timestamp = now - 1 * hour,
                isRead = false,
                isStarred = true,
                folder = "Inbox",
                isFocused = true
            ),
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Bill Gates",
                senderEmail = "billg@microsoft.com",
                recipientEmail = "nexvoralabsofc@gmail.com",
                subject = "Important: Cloud Architecture Scaling Proposals",
                body = "Hello,\n\nI've been looking over your proposal for local offline caching using Room Database and Jetpack Compose. Choosing to return a Flow<List<T>> directly from Dao queries is exactly the reactive approach needed to prevent UI stagnation.\n\nFor server-side scaling, I highly recommend using Google Cloud Spanner coupled with direct gRPC connections for the write path. This ensures linear consistency while keeping read times extremely fast for search indexers.\n\nLet's catch up on this in our next regular briefing.\n\nBest,\nBill",
                timestamp = now - 3 * hour,
                isRead = true,
                isStarred = false,
                folder = "Inbox",
                isFocused = true
            ),
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Sam Altman",
                senderEmail = "sam@openai.com",
                recipientEmail = "nexvoralabsofc@gmail.com",
                subject = "Re: Next-gen AI Models & Android Integration",
                body = "Hi,\n\nI saw your query regarding optimizing LLM request payloads on mobile devices. Standardizing your local API calls with Kotlin Serialization and Retrofit is a great choice.\n\nFor local client-side assistants, we are seeing fantastic latency metrics. The key is strict system instructions and forcing structured JSON schemas (using GenerationConfig's responseFormat) so that the app parser doesn't choke on open-ended text.\n\nLet's get a lunch scheduled next time you are in San Francisco!\n\nBest,\nSam",
                timestamp = now - 5 * hour,
                isRead = true,
                isStarred = false,
                folder = "Inbox",
                isFocused = true
            ),
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Sundar Pichai",
                senderEmail = "sundar@google.com",
                recipientEmail = "nexvoralabsofc@gmail.com",
                subject = "Exclusive Invitation: Developer Keynote 2026",
                body = "Dear Developer,\n\nOn behalf of Google, I am thrilled to invite you to join our VIP Developer Keynote in Mountain View. We have been watching the rapid development of your adaptive, responsive layout libraries in Compose, and we are incredibly impressed.\n\nWe would love to feature 'Infinity Mail+' on stage as a prime example of outstanding large-screen layouts, supporting Foldables, Tablets, and ChromeOS via Window Size Classes and Canonical List-Detail Split screens.\n\nI hope you can make it!\n\nWarm regards,\nSundar Pichai",
                timestamp = now - 1 * day,
                isRead = true,
                isStarred = true,
                folder = "Inbox",
                isFocused = false // "Other" tab in Outlook!
            ),
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "TechCrunch Daily",
                senderEmail = "newsletter@techcrunch.com",
                recipientEmail = "nexvoralabsofc@gmail.com",
                subject = "Newsletter: Top Tech Trends this Week",
                body = "This week in Tech:\n\n- Kotlin Multiplatform goes 1.0 for iOS production workloads, seeing huge adoption across finance and retail apps.\n- AI-agent IDEs are fundamentally reshaping software engineering velocity, enabling developers to build full-scale clones of enterprise products like Outlook and Gmail in mere hours.\n- Material You dynamic color adoption hits 85% among top-tier Android apps.\n\nSubscribe to TC Premium for full access.",
                timestamp = now - 2 * day,
                isRead = true,
                isStarred = false,
                folder = "Inbox",
                isFocused = false // "Other" tab
            ),
            // Other folders
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Self Draft",
                senderEmail = "nexvoralabsofc@gmail.com",
                recipientEmail = "investor@venture.com",
                subject = "Draft: Brainstorming Infinity Mail Features",
                body = "Key focus areas for pitch:\n1. Instant client-side search across all accounts\n2. Real-time calendar synchronization with Material Design 3 datepickers\n3. One-click Gemini AI draft helper (extremely high user engagement!)\n4. Offline capability with SQLite/Room.",
                timestamp = now - 3 * hour,
                isRead = true,
                isStarred = false,
                folder = "Drafts",
                isFocused = true
            ),
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Nexvora Labs",
                senderEmail = "nexvoralabsofc@gmail.com",
                recipientEmail = "satyan@microsoft.com",
                subject = "Sent: Project Pitch Outline & Spec Sheets",
                body = "Dear Satya,\n\nFollowing up on our brief chat, here is the architectural specification sheet for Infinity Mail+.\n\nWe have built a completely secure system where the Gemini API keys are retrieved directly from the device's secure system BuildConfig or environment variables. This keeps user credentials entirely private.\n\nLooking forward to our sync at 11:00 AM!\n\nBest regards,\nNexvora Team",
                timestamp = now - 1 * hour,
                isRead = true,
                isStarred = false,
                folder = "Sent",
                isFocused = true
            ),
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Grand Casino Online",
                senderEmail = "lottery@spam.com",
                recipientEmail = "nexvoralabsofc@gmail.com",
                subject = "Spam: Win $1,000,000 Cash Instantly!",
                body = "CONGRATULATIONS!!! Your email has been randomly selected to win $1,000,000 in cold hard cash! Simply click this link and fill in your credit card details to claim your prize immediately!",
                timestamp = now - 4 * day,
                isRead = false,
                isStarred = false,
                folder = "Junk",
                isFocused = false
            ),
            EmailEntity(
                accountId = "nexvoralabsofc@gmail.com",
                senderName = "Google Play Support",
                senderEmail = "play-support@google.com",
                recipientEmail = "nexvoralabsofc@gmail.com",
                subject = "Archived: Welcome to your Google Play Console account",
                body = "Hello Developer,\n\nWelcome to your Google Play Developer Console. You can now publish, test, and scale your applications globally.\n\nBe sure to check out our pre-launch reports to detect crash loops before your app hits production.",
                timestamp = now - 10 * day,
                isRead = true,
                isStarred = false,
                folder = "Archive",
                isFocused = false
            )
        )
        appDao.insertEmails(defaultEmails)

        // 4. Insert Default Calendar Events
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 11)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        val event1Start = today.timeInMillis
        val event1End = event1Start + 1 * hour

        val tomorrow = Calendar.getInstance()
        tomorrow.add(Calendar.DAY_OF_YEAR, 1)
        tomorrow.set(Calendar.HOUR_OF_DAY, 15)
        tomorrow.set(Calendar.MINUTE, 0)
        tomorrow.set(Calendar.SECOND, 0)
        val event2Start = tomorrow.timeInMillis
        val event2End = event2Start + 2 * hour

        val twoDaysLater = Calendar.getInstance()
        twoDaysLater.add(Calendar.DAY_OF_YEAR, 2)
        twoDaysLater.set(Calendar.HOUR_OF_DAY, 10)
        twoDaysLater.set(Calendar.MINUTE, 0)
        twoDaysLater.set(Calendar.SECOND, 0)
        val event3Start = twoDaysLater.timeInMillis
        val event3End = event3Start + 1 * hour

        val defaultEvents = listOf(
            CalendarEventEntity(
                title = "Architecture Sync with Satya Nadella",
                description = "Discussion regarding local database Flow bindings and Microsoft Outlook API synchronization designs.",
                location = "Microsoft Teams Meeting",
                startTime = event1Start,
                endTime = event1End,
                isAllDay = false
            ),
            CalendarEventEntity(
                title = "Infinity Mail Launch Party",
                description = "Celebrate the release of our feature-complete Outlook clone on the Play Store!",
                location = "Nexvora Labs HQ & Virtual Stream",
                startTime = event2Start,
                endTime = event2End,
                isAllDay = false
            ),
            CalendarEventEntity(
                title = "Gemini 3.5 Model Briefing",
                description = "Understanding response format structured schemas and dynamic API keys handling in Android clients.",
                location = "Google Partner Portal",
                startTime = event3Start,
                endTime = event3End,
                isAllDay = false
            )
        )
        appDao.insertCalendarEvents(defaultEvents)
    }
}
