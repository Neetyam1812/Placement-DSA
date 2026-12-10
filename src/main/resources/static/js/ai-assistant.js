(function () {
    'use strict';

    const rootEl = document.getElementById('aiStudioRoot');
    if (!rootEl) return;

    const maxChars = parseInt(rootEl.getAttribute('data-max-chars') || '120000', 10);
    const chunkThreshold = parseInt(rootEl.getAttribute('data-chunk-threshold') || '10000', 10);

    const conversationListEl = document.getElementById('conversationList');
    const messagesContainerEl = document.getElementById('chatMessagesContainer');
    const welcomeBlockEl = document.getElementById('welcomeBlock');
    const activeTitleEl = document.getElementById('activeConvTitle');
    const activeSubtitleEl = document.getElementById('activeConvSubtitle');
    const summaryLengthSelect = document.getElementById('summaryLengthSelect');
    const webSearchSelect = document.getElementById('webSearchSelect');
    const promptInput = document.getElementById('chatPromptInput');
    const charCountLabel = document.getElementById('charCountLabel');
    const chunkHintBadge = document.getElementById('chunkHintBadge');
    const sendBtn = document.getElementById('sendPromptBtn');
    const newChatBtn = document.getElementById('newChatBtn');
    const clearChatBtn = document.getElementById('clearChatBtn');
    const composerForm = document.getElementById('chatComposerForm');
    const typingIndicatorEl = document.getElementById('typingIndicator');
    const typingStatusTextEl = document.getElementById('typingStatusText');
    const errorBannerEl = document.getElementById('chatErrorBanner');
    const errorTextEl = document.getElementById('chatErrorText');
    const dismissErrorBtn = document.getElementById('dismissErrorBtn');

    let activeConversationId = null;
    let isSubmitting = false;

    function escapeHtml(raw) {
        return String(raw == null ? '' : raw)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function formatInlineMarkdown(escapedText) {
        let out = escapedText;
        out = out.replace(/`([^`]+)`/g, '<code>$1</code>');
        out = out.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>');
        out = out.replace(/(^|[^*])\*([^*]+)\*(?!\*)/g, '$1<em>$2</em>');
        return out;
    }

    /**
     * Safe XSS-escaped Markdown renderer supporting headings, bullet/numbered lists,
     * fenced code blocks, blockquotes, and paragraph spacing.
     */
    function renderSafeMarkdown(rawText) {
        const text = String(rawText == null ? '' : rawText).replace(/\r\n/g, '\n');
        const lines = text.split('\n');
        const html = [];
        let inCodeBlock = false;
        let codeBuffer = [];
        let listType = null; // 'ul' | 'ol'

        function closeList() {
            if (listType) {
                html.push('</' + listType + '>');
                listType = null;
            }
        }

        for (let i = 0; i < lines.length; i++) {
            const line = lines[i];
            if (line.trim().startsWith('```')) {
                closeList();
                if (!inCodeBlock) {
                    inCodeBlock = true;
                    codeBuffer = [];
                } else {
                    html.push('<pre><code>' + escapeHtml(codeBuffer.join('\n')) + '</code></pre>');
                    inCodeBlock = false;
                    codeBuffer = [];
                }
                continue;
            }

            if (inCodeBlock) {
                codeBuffer.push(line);
                continue;
            }

            const trimmed = line.trim();
            if (!trimmed) {
                closeList();
                continue;
            }

            const headingMatch = trimmed.match(/^(#{1,4})\s+(.+)$/);
            if (headingMatch) {
                closeList();
                const level = Math.min(4, Math.max(2, headingMatch[1].length));
                html.push('<h' + level + '>' + formatInlineMarkdown(escapeHtml(headingMatch[2])) + '</h' + level + '>');
                continue;
            }

            if (trimmed.startsWith('> ')) {
                closeList();
                html.push('<blockquote>' + formatInlineMarkdown(escapeHtml(trimmed.substring(2))) + '</blockquote>');
                continue;
            }

            const bulletMatch = trimmed.match(/^[-*•]\s+(.+)$/);
            if (bulletMatch) {
                if (listType !== 'ul') {
                    closeList();
                    listType = 'ul';
                    html.push('<ul>');
                }
                html.push('<li>' + formatInlineMarkdown(escapeHtml(bulletMatch[1])) + '</li>');
                continue;
            }

            const numMatch = trimmed.match(/^\d+[.)]\s+(.+)$/);
            if (numMatch) {
                if (listType !== 'ol') {
                    closeList();
                    listType = 'ol';
                    html.push('<ol>');
                }
                html.push('<li>' + formatInlineMarkdown(escapeHtml(numMatch[1])) + '</li>');
                continue;
            }

            closeList();
            html.push('<p>' + formatInlineMarkdown(escapeHtml(trimmed)) + '</p>');
        }

        if (inCodeBlock && codeBuffer.length > 0) {
            html.push('<pre><code>' + escapeHtml(codeBuffer.join('\n')) + '</code></pre>');
        }
        closeList();
        return '<div class="ai-markdown">' + html.join('') + '</div>';
    }

    function showError(msg) {
        errorTextEl.textContent = msg || 'Unable to process request right now.';
        errorBannerEl.classList.remove('d-none');
    }

    function clearError() {
        errorBannerEl.classList.add('d-none');
    }

    function setBusy(busy, statusText) {
        isSubmitting = busy;
        sendBtn.disabled = busy;
        const label = sendBtn.querySelector('.send-label');
        const spinner = sendBtn.querySelector('.send-spinner');
        if (label && spinner) {
            label.classList.toggle('d-none', busy);
            spinner.classList.toggle('d-none', !busy);
        }
        typingIndicatorEl.classList.toggle('d-none', !busy);
        if (statusText) {
            typingStatusTextEl.textContent = statusText;
        }
    }

    function formatTimestamp(isoString) {
        if (!isoString) return 'Just now';
        const dt = new Date(isoString);
        if (isNaN(dt.getTime())) return '';
        return dt.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    }

    function renderMessageNode(msg) {
        const isUser = String(msg.role || '').toUpperCase() === 'USER';
        const row = document.createElement('div');
        row.className = 'ai-msg-row ' + (isUser ? 'user' : 'assistant');
        row.setAttribute('data-message-id', msg.id || '');

        const bubble = document.createElement('div');
        bubble.className = 'ai-msg-bubble';

        if (!isUser) {
            const metaBar = document.createElement('div');
            metaBar.className = 'd-flex flex-wrap justify-content-between align-items-center gap-2 mb-2 pb-2 border-bottom border-secondary border-opacity-25';

            const leftBadges = document.createElement('div');
            leftBadges.className = 'd-flex flex-wrap align-items-center gap-1';

            const intentBadge = document.createElement('span');
            intentBadge.className = 'badge bg-info bg-opacity-25 text-cyan border border-info border-opacity-25';
            intentBadge.textContent = msg.detectedIntentLabel || 'AI Assistant';
            leftBadges.appendChild(intentBadge);

            if (msg.summaryLength && msg.detectedIntent === 'SUMMARIZATION') {
                const lenBadge = document.createElement('span');
                lenBadge.className = 'badge bg-primary bg-opacity-25 text-light';
                lenBadge.textContent = msg.summaryLength.replace('_', ' ');
                leftBadges.appendChild(lenBadge);
            }
            if (msg.chunkCount && msg.chunkCount > 1) {
                const chunkBadge = document.createElement('span');
                chunkBadge.className = 'badge bg-secondary bg-opacity-50 text-light';
                chunkBadge.textContent = msg.chunkCount + ' chunks merged';
                leftBadges.appendChild(chunkBadge);
            }
            if (msg.modelName) {
                const modelSpan = document.createElement('span');
                modelSpan.className = 'small text-muted ms-1';
                modelSpan.textContent = msg.modelName;
                leftBadges.appendChild(modelSpan);
            }

            const timeSpan = document.createElement('span');
            timeSpan.className = 'small text-muted';
            timeSpan.textContent = formatTimestamp(msg.createdAt);

            metaBar.appendChild(leftBadges);
            metaBar.appendChild(timeSpan);
            bubble.appendChild(metaBar);

            const contentDiv = document.createElement('div');
            contentDiv.innerHTML = renderSafeMarkdown(msg.content);
            bubble.appendChild(contentDiv);

            if (Array.isArray(msg.sources) && msg.sources.length > 0) {
                const sourcesBox = document.createElement('div');
                sourcesBox.className = 'ai-sources-box';
                const heading = document.createElement('div');
                heading.className = 'small fw-semibold text-cyan mb-2';
                heading.innerHTML = '<i class="bi bi-link-45deg me-1"></i> Grounded Web Sources (External Info):';
                sourcesBox.appendChild(heading);

                const chipWrap = document.createElement('div');
                chipWrap.className = 'd-flex flex-wrap gap-2';
                msg.sources.forEach(function (src) {
                    if (!src || !src.url) return;
                    const a = document.createElement('a');
                    a.className = 'ai-source-chip';
                    a.href = src.url;
                    a.target = '_blank';
                    a.rel = 'noopener noreferrer';
                    a.innerHTML = '<i class="bi bi-box-arrow-up-right"></i> <span>' + escapeHtml(src.title || src.url) + '</span>';
                    chipWrap.appendChild(a);
                });
                sourcesBox.appendChild(chipWrap);
                bubble.appendChild(sourcesBox);
            }

            const actions = document.createElement('div');
            actions.className = 'd-flex flex-wrap align-items-center gap-2 mt-3 pt-2 border-top border-secondary border-opacity-25';

            const copyBtn = document.createElement('button');
            copyBtn.type = 'button';
            copyBtn.className = 'btn btn-sm btn-outline-custom py-1 px-2';
            copyBtn.innerHTML = '<i class="bi bi-clipboard me-1"></i> Copy';
            copyBtn.addEventListener('click', function () {
                navigator.clipboard.writeText(msg.content || '').then(function () {
                    copyBtn.innerHTML = '<i class="bi bi-check2 me-1 text-success"></i> Copied';
                    setTimeout(function () {
                        copyBtn.innerHTML = '<i class="bi bi-clipboard me-1"></i> Copy';
                    }, 1800);
                });
            });
            actions.appendChild(copyBtn);

            if (msg.id) {
                const regenBtn = document.createElement('button');
                regenBtn.type = 'button';
                regenBtn.className = 'btn btn-sm btn-outline-custom py-1 px-2';
                regenBtn.innerHTML = '<i class="bi bi-arrow-clockwise me-1"></i> Regenerate';
                regenBtn.addEventListener('click', function () {
                    regenerateMessage(msg.id);
                });
                actions.appendChild(regenBtn);
            }

            const sumReplyBtn = document.createElement('button');
            sumReplyBtn.type = 'button';
            sumReplyBtn.className = 'btn btn-sm btn-outline-custom py-1 px-2';
            sumReplyBtn.innerHTML = '<i class="bi bi-card-text me-1"></i> Summarize Answer';
            sumReplyBtn.addEventListener('click', function () {
                submitPrompt('Summarize your previous answer concisely.');
            });
            actions.appendChild(sumReplyBtn);

            bubble.appendChild(actions);
        } else {
            const userText = document.createElement('div');
            userText.textContent = msg.content || '';
            bubble.appendChild(userText);

            const ts = document.createElement('div');
            ts.className = 'small opacity-75 mt-1 text-end';
            ts.style.fontSize = '0.72rem';
            ts.textContent = formatTimestamp(msg.createdAt);
            bubble.appendChild(ts);
        }

        row.appendChild(bubble);
        return row;
    }

    function renderConversationMessages(detail) {
        messagesContainerEl.innerHTML = '';
        if (!detail || !Array.isArray(detail.messages) || detail.messages.length === 0) {
            messagesContainerEl.appendChild(welcomeBlockEl);
            activeTitleEl.textContent = detail && detail.title ? detail.title : 'New Conversation';
            return;
        }
        activeTitleEl.textContent = detail.title || 'Conversation';
        if (detail.defaultSummaryLength) {
            summaryLengthSelect.value = detail.defaultSummaryLength;
        }
        detail.messages.forEach(function (msg) {
            messagesContainerEl.appendChild(renderMessageNode(msg));
        });
        messagesContainerEl.scrollTop = messagesContainerEl.scrollHeight;
    }

    async function refreshConversationList() {
        const res = await fetch('/api/ai/chat/conversations', { credentials: 'same-origin' });
        if (!res.ok) return;
        const list = await res.json();
        conversationListEl.innerHTML = '';
        if (!Array.isArray(list) || list.length === 0) {
            conversationListEl.innerHTML = '<div class="text-muted small text-center py-4 px-2">No saved conversations yet.<br>Send your first prompt or click <strong>New Chat</strong>.</div>';
            return;
        }
        list.forEach(function (conv) {
            const item = document.createElement('div');
            item.className = 'ai-history-item' + (conv.id === activeConversationId ? ' active' : '');
            item.setAttribute('data-id', conv.id);
            item.setAttribute('role', 'button');
            item.tabIndex = 0;

            const updatedLabel = conv.updatedAt ? new Date(conv.updatedAt).toLocaleDateString([], { month: 'short', day: 'numeric' }) : '';
            item.innerHTML =
                '<div class="min-w-0 flex-grow-1">' +
                '  <div class="fw-semibold small text-truncate">' + escapeHtml(conv.title) + '</div>' +
                '  <div class="text-muted" style="font-size:0.72rem;">' + conv.messageCount + ' msgs' + (updatedLabel ? ' &bull; ' + escapeHtml(updatedLabel) : '') + '</div>' +
                '</div>' +
                '<button type="button" class="btn btn-sm btn-link text-danger p-1 delete-conv-btn" data-id="' + conv.id + '" title="Delete conversation" aria-label="Delete conversation">' +
                '  <i class="bi bi-trash"></i>' +
                '</button>';

            item.addEventListener('click', function (evt) {
                if (evt.target.closest('.delete-conv-btn')) {
                    evt.stopPropagation();
                    deleteConversation(conv.id);
                    return;
                }
                loadConversation(conv.id);
            });
            conversationListEl.appendChild(item);
        });
    }

    async function loadConversation(id) {
        clearError();
        const res = await fetch('/api/ai/chat/conversations/' + id, { credentials: 'same-origin' });
        if (!res.ok) {
            showError('Could not load selected conversation.');
            return;
        }
        const detail = await res.json();
        activeConversationId = detail.id;
        renderConversationMessages(detail);
        await refreshConversationList();
    }

    async function createConversation() {
        const res = await fetch('/api/ai/chat/conversations', {
            method: 'POST',
            credentials: 'same-origin',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ summaryLength: summaryLengthSelect.value })
        });
        if (!res.ok) {
            const err = await safeParseJson(res);
            throw new Error((err && err.message) || 'Failed to create conversation.');
        }
        const created = await res.json();
        activeConversationId = created.id;
        return created;
    }

    async function deleteConversation(id) {
        clearError();
        const res = await fetch('/api/ai/chat/conversations/' + id, {
            method: 'DELETE',
            credentials: 'same-origin'
        });
        if (!res.ok) {
            showError('Unable to delete conversation.');
            return;
        }
        if (activeConversationId === id) {
            activeConversationId = null;
            renderConversationMessages(null);
        }
        await refreshConversationList();
    }

    async function clearActiveConversation() {
        clearError();
        if (!activeConversationId) {
            renderConversationMessages(null);
            return;
        }
        const res = await fetch('/api/ai/chat/conversations/' + activeConversationId + '/messages', {
            method: 'DELETE',
            credentials: 'same-origin'
        });
        if (!res.ok) {
            showError('Unable to clear conversation messages.');
            return;
        }
        const detail = await res.json();
        renderConversationMessages(detail);
        await refreshConversationList();
    }

    function parseWebSearchOverride() {
        if (webSearchSelect.value === 'TRUE') return true;
        if (webSearchSelect.value === 'FALSE') return false;
        return null;
    }

    async function submitPrompt(rawText) {
        if (isSubmitting) return;
        clearError();

        const content = String(rawText != null ? rawText : promptInput.value).trim();
        if (!content) {
            showError('Please enter a question, topic, or text to summarize before sending.');
            promptInput.focus();
            return;
        }
        if (content.length > maxChars) {
            showError('Input exceeds maximum allowed limit of ' + maxChars.toLocaleString() + ' characters.');
            return;
        }

        const willChunk = content.length > chunkThreshold;
        setBusy(true, willChunk
            ? 'Long text detected — chunking & synthesizing faithfully...'
            : 'Analyzing input & crafting accurate response...');

        try {
            if (!activeConversationId) {
                const created = await createConversation();
                activeConversationId = created.id;
            }

            const clientRequestId = (window.crypto && crypto.randomUUID)
                ? crypto.randomUUID()
                : String(Date.now()) + '-' + Math.random().toString(16).slice(2);

            const res = await fetch('/api/ai/chat/conversations/' + activeConversationId + '/messages', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    content: content,
                    summaryLength: summaryLengthSelect.value,
                    enableWebSearch: parseWebSearchOverride(),
                    clientRequestId: clientRequestId
                })
            });

            if (!res.ok) {
                const errData = await safeParseJson(res);
                throw new Error((errData && errData.message) || 'AI request failed (HTTP ' + res.status + ').');
            }

            const data = await res.json();
            if (welcomeBlockEl.parentNode === messagesContainerEl) {
                messagesContainerEl.removeChild(welcomeBlockEl);
            }
            activeTitleEl.textContent = data.conversationTitle || 'Conversation';
            messagesContainerEl.appendChild(renderMessageNode(data.userMessage));
            messagesContainerEl.appendChild(renderMessageNode(data.assistantMessage));
            messagesContainerEl.scrollTop = messagesContainerEl.scrollHeight;

            if (rawText == null) {
                promptInput.value = '';
                updateCharStats();
            }
            await refreshConversationList();
        } catch (err) {
            showError(err && err.message ? err.message : 'Network error occurred while contacting AI service.');
        } finally {
            setBusy(false);
        }
    }

    async function regenerateMessage(messageId) {
        if (isSubmitting || !activeConversationId) return;
        clearError();
        setBusy(true, 'Regenerating response...');
        try {
            const res = await fetch('/api/ai/chat/conversations/' + activeConversationId + '/messages/' + messageId + '/regenerate', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    summaryLength: summaryLengthSelect.value,
                    enableWebSearch: parseWebSearchOverride()
                })
            });
            if (!res.ok) {
                const errData = await safeParseJson(res);
                throw new Error((errData && errData.message) || 'Failed to regenerate response.');
            }
            const updatedMsg = await res.json();
            const existingRow = messagesContainerEl.querySelector('[data-message-id="' + messageId + '"]');
            const freshRow = renderMessageNode(updatedMsg);
            if (existingRow && existingRow.parentNode) {
                existingRow.parentNode.replaceChild(freshRow, existingRow);
            } else {
                await loadConversation(activeConversationId);
            }
        } catch (err) {
            showError(err && err.message ? err.message : 'Unable to regenerate response.');
        } finally {
            setBusy(false);
        }
    }

    async function safeParseJson(res) {
        try {
            return await res.json();
        } catch (e) {
            return null;
        }
    }

    function updateCharStats() {
        const len = promptInput.value.length;
        charCountLabel.textContent = len.toLocaleString();
        promptInput.style.height = 'auto';
        promptInput.style.height = Math.min(220, Math.max(76, promptInput.scrollHeight)) + 'px';
        if (len > chunkThreshold) {
            chunkHintBadge.textContent = 'Long-text chunked summarization will run automatically';
        } else {
            chunkHintBadge.textContent = '';
        }
    }

    // Event Bindings
    promptInput.addEventListener('input', updateCharStats);
    promptInput.addEventListener('keydown', function (e) {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            submitPrompt(null);
        }
    });

    composerForm.addEventListener('submit', function (e) {
        e.preventDefault();
        submitPrompt(null);
    });

    newChatBtn.addEventListener('click', async function () {
        if (isSubmitting) return;
        clearError();
        try {
            const created = await createConversation();
            renderConversationMessages(created);
            await refreshConversationList();
            promptInput.focus();
        } catch (err) {
            showError(err.message);
        }
    });

    clearChatBtn.addEventListener('click', function () {
        if (!isSubmitting) clearActiveConversation();
    });

    dismissErrorBtn.addEventListener('click', clearError);

    document.querySelectorAll('.starter-prompt-btn').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const p = btn.getAttribute('data-prompt') || '';
            promptInput.value = p;
            updateCharStats();
            submitPrompt(null);
        });
    });

    // Attach handlers to server-rendered initial conversation items
    conversationListEl.querySelectorAll('.ai-history-item').forEach(function (item) {
        const id = parseInt(item.getAttribute('data-id'), 10);
        item.addEventListener('click', function (evt) {
            if (evt.target.closest('.delete-conv-btn')) {
                evt.stopPropagation();
                deleteConversation(id);
                return;
            }
            loadConversation(id);
        });
    });

    updateCharStats();
})();
