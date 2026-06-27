package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.service.GeminiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    // --- State Flows for UI ---
    val accounts: StateFlow<List<AccountEntity>>
    
    private val _selectedAccountEmail = MutableStateFlow("")
    val selectedAccountEmail: StateFlow<String> = _selectedAccountEmail.asStateFlow()

    private val _selectedFolder = MutableStateFlow("Inbox")
    val selectedFolder: StateFlow<String> = _selectedFolder.asStateFlow()

    private val _isFocusedInbox = MutableStateFlow(true)
    val isFocusedInbox: StateFlow<Boolean> = _isFocusedInbox.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Combined/Filtered email state
    private val _filteredEmails = MutableStateFlow<List<EmailEntity>>(emptyList())
    val filteredEmails: StateFlow<List<EmailEntity>> = _filteredEmails.asStateFlow()

    val allEmails: StateFlow<List<EmailEntity>>
    val contacts: StateFlow<List<ContactEntity>>
    val calendarEvents: StateFlow<List<CalendarEventEntity>>

    // Selected active email for details view
    private val _activeEmail = MutableStateFlow<EmailEntity?>(null)
    val activeEmail: StateFlow<EmailEntity?> = _activeEmail.asStateFlow()

    // AI states
    private val _aiResponse = MutableStateFlow("")
    val aiResponse: StateFlow<String> = _aiResponse.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.appDao())

        // Setup flows
        accounts = repository.accounts
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allEmails = repository.allEmails
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        contacts = repository.contacts
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        calendarEvents = repository.calendarEvents
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Automatically initialize and seed if empty, and set the first account as active
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
            
            // Set default active account once accounts are populated
            accounts.filter { it.isNotEmpty() }.first().let { list ->
                if (_selectedAccountEmail.value.isEmpty()) {
                    _selectedAccountEmail.value = list.first().email
                }
            }
        }

        // Combine logic to automatically filter and update emails based on selected options
        viewModelScope.launch {
            combine(
                repository.allEmails,
                _selectedAccountEmail,
                _selectedFolder,
                _isFocusedInbox,
                _searchQuery
            ) { emails, accountEmail, folder, isFocused, query ->
                var list = emails.filter { it.accountId == accountEmail }
                
                // Filter by folder
                list = list.filter { it.folder.equals(folder, ignoreCase = true) }

                // If folder is Inbox, Outlook distinguishes between Focused and Other!
                if (folder.equals("Inbox", ignoreCase = true)) {
                    list = list.filter { it.isFocused == isFocused }
                }

                // Filter by Search Query
                if (query.isNotEmpty()) {
                    list = list.filter {
                        it.subject.contains(query, ignoreCase = true) ||
                        it.senderName.contains(query, ignoreCase = true) ||
                        it.senderEmail.contains(query, ignoreCase = true) ||
                        it.body.contains(query, ignoreCase = true)
                    }
                }
                list
            }.collect {
                _filteredEmails.value = it
            }
        }
    }

    // --- Actions ---

    fun selectAccount(email: String) {
        _selectedAccountEmail.value = email
        _activeEmail.value = null // Clear detail view when switching accounts
    }

    fun selectFolder(folder: String) {
        _selectedFolder.value = folder
        _activeEmail.value = null
    }

    fun setFocusedInbox(isFocused: Boolean) {
        _isFocusedInbox.value = isFocused
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectEmail(email: EmailEntity?) {
        _activeEmail.value = email
        if (email != null && !email.isRead) {
            markEmailAsRead(email.id, true)
        }
    }

    fun markEmailAsRead(id: Long, isRead: Boolean) {
        viewModelScope.launch {
            repository.getEmailById(id)?.let { email ->
                repository.updateEmail(email.copy(isRead = isRead))
                // Update activeEmail if currently showing
                if (_activeEmail.value?.id == id) {
                    _activeEmail.value = _activeEmail.value?.copy(isRead = isRead)
                }
            }
        }
    }

    fun toggleEmailStarred(id: Long) {
        viewModelScope.launch {
            repository.getEmailById(id)?.let { email ->
                val updated = email.copy(isStarred = !email.isStarred)
                repository.updateEmail(updated)
                if (_activeEmail.value?.id == id) {
                    _activeEmail.value = updated
                }
            }
        }
    }

    fun moveEmailToFolder(id: Long, folder: String) {
        viewModelScope.launch {
            repository.getEmailById(id)?.let { email ->
                val updated = email.copy(folder = folder)
                repository.updateEmail(updated)
                if (_activeEmail.value?.id == id) {
                    _activeEmail.value = null // Clear detail view if moved out
                }
            }
        }
    }

    fun deleteEmail(id: Long) {
        viewModelScope.launch {
            repository.getEmailById(id)?.let { email ->
                if (email.folder == "Deleted") {
                    // Permanently delete
                    repository.deleteEmailById(id)
                } else {
                    // Move to Deleted folder
                    repository.updateEmail(email.copy(folder = "Deleted"))
                }
                if (_activeEmail.value?.id == id) {
                    _activeEmail.value = null
                }
            }
        }
    }

    fun composeEmail(to: String, subject: String, body: String) {
        viewModelScope.launch {
            val email = EmailEntity(
                accountId = _selectedAccountEmail.value,
                senderName = "Nexvora Labs", // Self name
                senderEmail = _selectedAccountEmail.value,
                recipientEmail = to,
                subject = subject,
                body = body,
                timestamp = System.currentTimeMillis(),
                isRead = true,
                folder = "Sent",
                isFocused = true
            )
            repository.insertEmail(email)
        }
    }

    fun createCalendarEvent(title: String, description: String, location: String, startTime: Long, endTime: Long, isAllDay: Boolean) {
        viewModelScope.launch {
            val event = CalendarEventEntity(
                title = title,
                description = description,
                location = location,
                startTime = startTime,
                endTime = endTime,
                isAllDay = isAllDay
            )
            repository.insertCalendarEvent(event)
        }
    }

    fun deleteCalendarEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            repository.deleteCalendarEvent(event)
        }
    }

    fun addContact(name: String, email: String, phone: String, company: String) {
        viewModelScope.launch {
            // Pick a random hex color for the avatar
            val colors = listOf("#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5", "#2196F3", "#00BCD4", "#009688", "#4CAF50", "#FF9800")
            val randomColor = colors.random()
            val contact = ContactEntity(
                name = name,
                email = email,
                phone = phone,
                company = company,
                avatarColorHex = randomColor
            )
            repository.insertContact(contact)
        }
    }

    // --- Infinity AI Assistant Integration ---

    fun clearAiResponse() {
        _aiResponse.value = ""
    }

    fun askAI(question: String) {
        if (question.isBlank()) return
        _isAiLoading.value = true
        _aiResponse.value = "Thinking..."

        viewModelScope.launch(Dispatchers.IO) {
            val systemPrompt = "You are Infinity AI, an intelligent, professional copilot assistant built inside the 'Infinity Mail+' app (an advanced Microsoft Outlook clone). Help the user write emails, schedule events, answer questions, or manage calendars. Keep answers concise, actionable, and formatted beautifully."
            val result = GeminiService.generateText(question, systemPrompt)
            withContext(Dispatchers.Main) {
                _aiResponse.value = result
                _isAiLoading.value = false
            }
        }
    }

    fun summarizeEmail(emailId: Long, onResult: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val email = repository.getEmailById(emailId)
            if (email == null) {
                withContext(Dispatchers.Main) { onResult("Error: Email not found.") }
                return@launch
            }

            withContext(Dispatchers.Main) { _isAiLoading.value = true }

            val prompt = """
                Please summarize the following email thread concisely. Provide key takeaways, action items, and any deadlines mentioned.
                
                From: ${email.senderName} (${email.senderEmail})
                Subject: ${email.subject}
                Body:
                ${email.body}
            """.trimIndent()

            val systemPrompt = "You are Infinity AI, an assistant specializing in email thread analysis. Summarize long communications into high-impact bullet points. Be extremely concise and clear."
            val result = GeminiService.generateText(prompt, systemPrompt)
            
            withContext(Dispatchers.Main) {
                _isAiLoading.value = false
                onResult(result)
            }
        }
    }

    fun generateEmailDraft(prompt: String, onResult: (String) -> Unit) {
        if (prompt.isBlank()) return
        _isAiLoading.value = true

        viewModelScope.launch(Dispatchers.IO) {
            val finalPrompt = "Write a complete professional email draft based on this request: $prompt. Return only the subject line (prefixed with 'Subject: ') and the email body, formatted cleanly. Do not include any other commentary."
            val systemPrompt = "You are Infinity AI, an expert professional email copywriter. Draft clear, polite, structured emails."
            val result = GeminiService.generateText(finalPrompt, systemPrompt)
            withContext(Dispatchers.Main) {
                _isAiLoading.value = false
                onResult(result)
            }
        }
    }

    fun generateEmailReply(emailId: Long, tone: String, onResult: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val email = repository.getEmailById(emailId)
            if (email == null) {
                withContext(Dispatchers.Main) { onResult("Error: Email not found.") }
                return@launch
            }

            withContext(Dispatchers.Main) { _isAiLoading.value = true }

            val prompt = """
                Generate a $tone email response replying to this email:
                From: ${email.senderName}
                Subject: ${email.subject}
                Body:
                ${email.body}
                
                Provide only the email reply body. Do not include any placeholders, greeting commentary, or subject line.
            """.trimIndent()

            val systemPrompt = "You are Infinity AI, drafting standard contextual email replies. Ensure proper sign-offs and structure."
            val result = GeminiService.generateText(prompt, systemPrompt)

            withContext(Dispatchers.Main) {
                _isAiLoading.value = false
                onResult(result)
            }
        }
    }
}
