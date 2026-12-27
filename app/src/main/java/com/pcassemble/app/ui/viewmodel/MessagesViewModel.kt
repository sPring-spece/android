package com.pcassemble.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pcassemble.app.data.ConversationOut
import com.pcassemble.app.data.MessageOut
import com.pcassemble.app.data.Network
import com.pcassemble.app.data.Repository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** 消息模块：会话列表与会话内消息。 */
class MessagesViewModel(private val repo: Repository) : ViewModel() {

    private val _conversations = MutableStateFlow<List<ConversationOut>>(emptyList())
    val conversations = _conversations.asStateFlow()

    private val _messages = MutableStateFlow<List<MessageOut>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun loadConversations() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _conversations.value = repo.conversations()
            } catch (e: Exception) {
                _error.value = Network.errorMessage(e)
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadMessages(conversationId: Int) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _messages.value = repo.messages(conversationId)
            } catch (e: Exception) {
                _error.value = Network.errorMessage(e)
            } finally {
                _loading.value = false
            }
        }
    }

    /** 发消息：成功后刷新消息列表，回调用于清空输入框。 */
    fun send(conversationId: Int, content: String, onSent: () -> Unit) {
        viewModelScope.launch {
            try {
                repo.sendMessage(conversationId, content)
                _messages.value = repo.messages(conversationId)
                onSent()
            } catch (e: Exception) {
                _error.value = Network.errorMessage(e)
            }
        }
    }

    fun markRead(conversationId: Int) {
        viewModelScope.launch {
            try {
                repo.markConversationRead(conversationId)
            } catch (_: Exception) {
                // 标记已读失败不影响阅读，下次进入会再试
            }
        }
    }
}
