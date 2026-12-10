// ===================================================================
// CODING PLAYGROUND - 4-LANGUAGE RUNNER, SECURE SOLUTION REVEAL & NEXT PROBLEM WORKFLOW
// ===================================================================

document.addEventListener('DOMContentLoaded', () => {
    const codeEditor = document.getElementById('codeEditor');
    const runBtn = document.getElementById('runCodeBtn');
    const submitBtn = document.getElementById('submitCodeBtn');
    const consoleOutput = document.getElementById('consoleOutput');
    const testResultsOutput = document.getElementById('testResultsOutput');
    const errorOutput = document.getElementById('errorOutput');
    const errorTabBtn = document.getElementById('errorTabBtn');
    const aiReviewBtn = document.getElementById('aiReviewBtn');
    const problemId = document.getElementById('problemId')?.value;
    const languageSelect = document.getElementById('languageSelect');
    const templatesEl = document.getElementById('problemCodeTemplates');
    const solutionCodeDisplay = document.getElementById('solutionCodeDisplay');
    const solutionApproachDisplay = document.getElementById('solutionApproachDisplay');
    const solutionTimeComplexity = document.getElementById('solutionTimeComplexity');
    const solutionSpaceComplexity = document.getElementById('solutionSpaceComplexity');
    const solutionLockedCard = document.getElementById('solutionLockedCard');
    const solutionRevealedContent = document.getElementById('solutionRevealedContent');
    const revealSolutionBtn = document.getElementById('revealSolutionBtn');
    const loadSolutionQuickBtn = document.getElementById('loadSolutionQuickBtn');
    const loadSolutionIntoEditorBtn = document.getElementById('loadSolutionIntoEditorBtn');
    const solutionTabBtn = document.getElementById('solutionTabBtn');
    const solutionTabIcon = document.getElementById('solutionTabIcon');
    const resetCodeBtn = document.getElementById('resetCodeBtn');
    const submissionStateBadge = document.getElementById('submissionStateBadge');
    const submissionStateLabel = document.getElementById('submissionStateLabel');
    const nextProblemTopBtn = document.getElementById('nextProblemTopBtn');
    const problemSubmissionsList = document.getElementById('problemSubmissionsList');
    const submissionCountBadge = document.getElementById('submissionCountBadge');

    // Guard against duplicate execution / submissions
    let isExecuting = false;
    // Solution stays completely hidden in backend until user explicitly requests Reveal Solution
    let revealedSolutionPayload = null;

    function getStarterCode(lang) {
        if (!templatesEl) return '';
        if (lang === 'Python') {
            return templatesEl.dataset.starterPython || 'class Solution:\n    def solve(self, nums: List[int]) -> int:\n        # Write your solution here\n        return 0';
        } else if (lang === 'C++') {
            return templatesEl.dataset.starterCpp || 'class Solution {\npublic:\n    int solve() {\n        // Write your solution here\n        return 0;\n    }\n};';
        } else if (lang === 'C') {
            return templatesEl.dataset.starterC || 'int solve(int* nums, int numsSize) {\n    // Write solution in C\n    return 0;\n}';
        } else {
            return templatesEl.dataset.starterJava || 'public class Solution {\n    public int solve() {\n        // Write your solution here\n        return 0;\n    }\n}';
        }
    }

    function escapeHtml(str) {
        if (str === null || str === undefined) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function setSubmissionState(state, customLabel) {
        if (!submissionStateBadge || !submissionStateLabel) return;
        const map = {
            NOT_SUBMITTED: { cls: 'badge rounded-pill px-3 py-2 bg-secondary text-white', icon: 'bi-circle', text: 'Not Submitted' },
            RUNNING: { cls: 'badge rounded-pill px-3 py-2 bg-primary text-white', icon: 'bi-arrow-repeat', text: 'Running' },
            WRONG_ANSWER: { cls: 'badge rounded-pill px-3 py-2 bg-warning text-dark', icon: 'bi-x-circle-fill', text: 'Incorrect Answer' },
            COMPILATION_ERROR: { cls: 'badge rounded-pill px-3 py-2 bg-danger text-white', icon: 'bi-exclamation-octagon-fill', text: 'Compilation Error' },
            RUNTIME_ERROR: { cls: 'badge rounded-pill px-3 py-2 bg-danger text-white', icon: 'bi-bug-fill', text: 'Runtime Error' },
            TIME_LIMIT_EXCEEDED: { cls: 'badge rounded-pill px-3 py-2 bg-warning text-dark', icon: 'bi-hourglass-split', text: 'Time Limit Exceeded' },
            ACCEPTED: { cls: 'badge rounded-pill px-3 py-2 bg-success text-white', icon: 'bi-check-circle-fill', text: 'Accepted' }
        };
        const cfg = map[state] || map.NOT_SUBMITTED;
        submissionStateBadge.className = cfg.cls;
        submissionStateBadge.innerHTML = `<i class="bi ${cfg.icon} me-1"></i><span id="submissionStateLabel">${escapeHtml(customLabel || cfg.text)}</span>`;
    }

    function updateRevealedSolutionPreview() {
        if (!revealedSolutionPayload || !solutionCodeDisplay) return;
        const currentLang = languageSelect ? languageSelect.value : 'Java';
        const solutions = revealedSolutionPayload.solutions || {};
        solutionCodeDisplay.textContent = solutions[currentLang] || solutions['Java'] || '// Reference solution unavailable.';
    }

    if (languageSelect) {
        languageSelect.addEventListener('change', () => {
            const selectedLang = languageSelect.value;
            if (codeEditor) {
                codeEditor.value = getStarterCode(selectedLang);
            }
            if (revealedSolutionPayload) {
                updateRevealedSolutionPreview();
            }
            if (window.showToast) {
                window.showToast('Language Changed', `Editor updated to ${selectedLang}`, 'info');
            }
        });
    }

    // Top button opens the locked Solution tab without leaking code
    if (loadSolutionQuickBtn && solutionTabBtn) {
        loadSolutionQuickBtn.addEventListener('click', () => {
            const tab = new bootstrap.Tab(solutionTabBtn);
            tab.show();
        });
    }

    // Explicit solution reveal workflow (backend call only on explicit user action)
    if (revealSolutionBtn) {
        revealSolutionBtn.addEventListener('click', async () => {
            if (!problemId) return;
            revealSolutionBtn.disabled = true;
            revealSolutionBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Revealing...';
            try {
                const res = await fetch(`/api/problems/${problemId}/solution`, { method: 'POST' });
                if (!res.ok) throw new Error(`HTTP ${res.status}`);
                revealedSolutionPayload = await res.json();

                if (solutionApproachDisplay) {
                    solutionApproachDisplay.textContent = revealedSolutionPayload.approach || 'Optimal approach loaded.';
                }
                if (solutionTimeComplexity) {
                    solutionTimeComplexity.textContent = revealedSolutionPayload.timeComplexity || 'O(n)';
                }
                if (solutionSpaceComplexity) {
                    solutionSpaceComplexity.textContent = revealedSolutionPayload.spaceComplexity || 'O(1)';
                }
                updateRevealedSolutionPreview();

                if (solutionLockedCard) solutionLockedCard.classList.add('d-none');
                if (solutionRevealedContent) solutionRevealedContent.classList.remove('d-none');
                if (loadSolutionIntoEditorBtn) loadSolutionIntoEditorBtn.disabled = false;
                if (solutionTabIcon) solutionTabIcon.className = 'bi bi-unlock-fill text-success me-1';
                if (loadSolutionQuickBtn) {
                    loadSolutionQuickBtn.innerHTML = '<i class="bi bi-check2-circle me-1"></i> Solution';
                    loadSolutionQuickBtn.className = 'btn btn-sm btn-outline-success';
                }
            } catch (err) {
                revealSolutionBtn.disabled = false;
                revealSolutionBtn.innerHTML = '<i class="bi bi-eye-fill me-1"></i> Reveal Solution';
                if (window.showToast) window.showToast('Error', 'Unable to reveal solution: ' + err.message, 'error');
            }
        });
    }

    // Load revealed solution into editor ONLY after explicit Reveal action
    if (loadSolutionIntoEditorBtn) {
        loadSolutionIntoEditorBtn.addEventListener('click', () => {
            if (!revealedSolutionPayload || !revealedSolutionPayload.solutions) {
                if (window.showToast) window.showToast('Locked', 'Click Reveal Solution first.', 'warning');
                return;
            }
            const currentLang = languageSelect ? languageSelect.value : 'Java';
            const solCode = revealedSolutionPayload.solutions[currentLang] || revealedSolutionPayload.solutions['Java'];
            if (codeEditor && solCode) {
                codeEditor.value = solCode;
                if (window.showToast) {
                    window.showToast('Solution Loaded', `Reference ${currentLang} solution copied to editor.`, 'success');
                }
            }
        });
    }

    if (resetCodeBtn) {
        resetCodeBtn.addEventListener('click', () => {
            const currentLang = languageSelect ? languageSelect.value : 'Java';
            if (codeEditor) {
                codeEditor.value = getStarterCode(currentLang);
                if (window.showToast) {
                    window.showToast('Reset Complete', `Starter code restored for ${currentLang}`, 'info');
                }
            }
        });
    }

    // Keyboard shortcuts inside editor
    if (codeEditor) {
        codeEditor.addEventListener('keydown', (e) => {
            if (e.key === 'Tab') {
                e.preventDefault();
                const start = codeEditor.selectionStart;
                const end = codeEditor.selectionEnd;
                codeEditor.value = codeEditor.value.substring(0, start) + '    ' + codeEditor.value.substring(end);
                codeEditor.selectionStart = codeEditor.selectionEnd = start + 4;
            } else if (e.ctrlKey && e.shiftKey && e.key === 'Enter') {
                e.preventDefault();
                if (!isExecuting) submitBtn?.click();
            } else if (e.ctrlKey && e.key === 'Enter') {
                e.preventDefault();
                if (!isExecuting) runBtn?.click();
            }
        });
    }

    function setButtonsBusy(busy, mode) {
        isExecuting = busy;
        if (runBtn) {
            runBtn.disabled = busy;
            runBtn.innerHTML = (busy && mode === 'run')
                ? '<span class="spinner-border spinner-border-sm me-1"></span> Running...'
                : '<i class="bi bi-play-fill me-1"></i> Run Code';
        }
        if (submitBtn) {
            submitBtn.disabled = busy;
            submitBtn.innerHTML = (busy && mode === 'submit')
                ? '<span class="spinner-border spinner-border-sm me-1"></span> Submitting...'
                : '<i class="bi bi-cloud-upload-fill me-1"></i> Submit';
        }
    }

    // Run Code (Dry Run — does NOT record official submission)
    if (runBtn) {
        runBtn.addEventListener('click', async () => {
            if (isExecuting) return;
            const code = codeEditor ? codeEditor.value.trim() : '';
            const language = languageSelect ? languageSelect.value : 'Java';

            if (!code) {
                if (window.showToast) window.showToast('Empty Code', 'Please write your code before running.', 'error');
                displayEmptyCodeError();
                return;
            }

            setButtonsBusy(true, 'run');
            setSubmissionState('RUNNING', 'Running');
            setConsoleLoading(`Running ${language} sample test cases...`);

            try {
                const response = await fetch('/api/submissions/run', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ problemId: Number(problemId), code: code, language: language })
                });
                const data = await response.json();
                displayExecutionResult(data, false);
            } catch (err) {
                consoleOutput.innerHTML = `<span class="text-danger">Execution error: ${escapeHtml(err.message)}</span>`;
                setSubmissionState('RUNTIME_ERROR', 'Execution Error');
            } finally {
                setButtonsBusy(false, null);
            }
        });
    }

    // Submit Solution (Official Evaluation, DB Save, Progress Update, Next Problem Navigation)
    if (submitBtn) {
        submitBtn.addEventListener('click', async () => {
            if (isExecuting) return;
            const code = codeEditor ? codeEditor.value.trim() : '';
            const language = languageSelect ? languageSelect.value : 'Java';

            if (!code) {
                if (window.showToast) window.showToast('Empty Code', 'Please write your code before submitting.', 'error');
                displayEmptyCodeError();
                return;
            }

            setButtonsBusy(true, 'submit');
            setSubmissionState('RUNNING', 'Running');
            setConsoleLoading(`Compiling & Evaluating ${language} submission...`);

            try {
                const response = await fetch('/api/submissions', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ problemId: Number(problemId), code: code, language: language })
                });
                const data = await response.json();
                displayExecutionResult(data, true);
                await refreshSubmissionsHistory();

                if (data.status === 'ACCEPTED') {
                    if (window.showToast) window.showToast('Accepted', `${data.passedTestCases} / ${data.totalTestCases} test cases passed!`, 'success');
                } else if (data.status === 'COMPILATION_ERROR') {
                    if (window.showToast) window.showToast('Compilation Error', 'Fix syntax/compiler errors before submitting.', 'error');
                } else if (data.status === 'RUNTIME_ERROR') {
                    if (window.showToast) window.showToast('Runtime Error', 'Your code stopped with a runtime error.', 'error');
                } else {
                    if (window.showToast) window.showToast('Incorrect Answer', data.message || 'Output mismatch detected.', 'warning');
                }
            } catch (err) {
                consoleOutput.innerHTML = `<span class="text-danger">Submission error: ${escapeHtml(err.message)}</span>`;
                setSubmissionState('RUNTIME_ERROR', 'Submission Error');
            } finally {
                setButtonsBusy(false, null);
            }
        });
    }

    async function refreshSubmissionsHistory() {
        if (!problemId || !problemSubmissionsList) return;
        try {
            const res = await fetch(`/api/problems/${problemId}/submissions`);
            if (!res.ok) return;
            const rows = await res.json();
            if (submissionCountBadge) {
                submissionCountBadge.textContent = `${rows.length} recorded`;
            }
            if (!rows.length) {
                problemSubmissionsList.innerHTML = `<div class="text-muted small p-3 rounded border text-center">No submissions recorded yet.</div>`;
                return;
            }
            problemSubmissionsList.innerHTML = `<div class="d-flex flex-column gap-2">${rows.map(sub => {
                const badgeCls = sub.status === 'ACCEPTED' ? 'bg-success' : 'bg-danger';
                return `
                    <div class="p-3 rounded border d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <div>
                            <span class="badge ${badgeCls} me-2">${escapeHtml(sub.status)}</span>
                            <span class="small fw-semibold">${escapeHtml(sub.language)}</span>
                            <span class="small text-muted ms-2">${sub.passedTestCases || 0}/${sub.totalTestCases || 0} tests</span>
                        </div>
                        <div class="small text-muted">${escapeHtml(sub.submittedAt || 'Just now')}</div>
                    </div>
                `;
            }).join('')}</div>`;
        } catch (_) {
            // Non-fatal UI refresh failure
        }
    }

    function displayEmptyCodeError() {
        setSubmissionState('COMPILATION_ERROR', 'Compilation Error');
        consoleOutput.innerHTML = `
            <div class="alert alert-warning py-2 small mb-0">
                <i class="bi bi-exclamation-triangle-fill me-1"></i> <strong>Please write your code before submitting.</strong>
            </div>
        `;
        if (errorOutput) {
            errorOutput.innerHTML = `
                <div class="p-3 bg-dark text-warning font-monospace small rounded border border-warning">
                    Error: Source code is empty. Please enter your solution before compiling.
                </div>
            `;
        }
    }

    function setConsoleLoading(msg) {
        consoleOutput.innerHTML = `
            <div class="d-flex align-items-center gap-2 text-info">
                <div class="spinner-border spinner-border-sm" role="status"></div>
                <span>${escapeHtml(msg)}</span>
            </div>
        `;
    }

    function displayExecutionResult(data, isSubmission) {
        const status = data.status || 'WRONG_ANSWER';
        const isAccepted = status === 'ACCEPTED';
        const isCompError = status === 'COMPILATION_ERROR';
        const isRuntimeError = status === 'RUNTIME_ERROR';

        if (isSubmission) {
            setSubmissionState(status);
        } else {
            setSubmissionState(status, isAccepted ? 'Sample Run Passed (Click Submit)' : undefined);
        }

        let badgeClass = 'text-warning';
        if (isAccepted) badgeClass = 'text-success';
        else if (isCompError || isRuntimeError) badgeClass = 'text-danger';

        let consoleHtml = `
            <div class="mb-2">
                <span class="fw-bold ${badgeClass}">[${escapeHtml(status)}]</span> ${escapeHtml(data.message)}
            </div>
            <div class="text-muted small mb-2">
                <span>Runtime: ${data.executionTimeMs || 0} ms</span> |
                <span>Memory: ${data.memoryUsedMb || 0} MB</span> |
                <span>Time: ${escapeHtml(data.timeComplexity || 'O(n)')}</span> |
                <span>Space: ${escapeHtml(data.spaceComplexity || 'O(1)')}</span>
            </div>
        `;

        if (isAccepted && isSubmission) {
            const nextUrl = data.nextProblemId ? `/solve/${data.nextProblemId}` : '/problems';
            const nextLabel = data.nextProblemTitle ? `Next Problem: ${escapeHtml(data.nextProblemTitle)}` : 'Browse Next Problem';
            if (nextProblemTopBtn && data.nextProblemId) {
                nextProblemTopBtn.href = nextUrl;
                nextProblemTopBtn.classList.remove('d-none');
            }
            consoleHtml += `
                <div class="p-3 bg-success bg-opacity-10 border border-success rounded text-success mt-2">
                    <div class="fw-bold fs-6 mb-1"><i class="bi bi-check-circle-fill me-1"></i> Accepted &amp; Progress Updated</div>
                    <div class="small mb-2">${data.passedTestCases} / ${data.totalTestCases} Test Cases Passed • Submission saved to your history.</div>
                    <div class="d-flex flex-wrap gap-2">
                        <a href="${nextUrl}" id="nextProblemResultBtn" class="btn btn-sm btn-success fw-semibold">${nextLabel} &rarr;</a>
                        <button type="button" class="btn btn-sm btn-outline-success" onclick="document.getElementById('aiReviewBtn').click()"><i class="bi bi-cpu me-1"></i> Review Code with AI</button>
                    </div>
                </div>
            `;
        } else if (isAccepted && !isSubmission) {
            consoleHtml += `
                <div class="p-3 bg-info bg-opacity-10 border border-info rounded text-info mt-2 small">
                    <strong>Dry Run Passed!</strong> Click <strong>Submit</strong> to evaluate and record this accepted solution to your Placement Analytics.
                </div>
            `;
        } else if (isCompError) {
            consoleHtml += `
                <div class="p-2 bg-danger bg-opacity-10 border border-danger rounded text-danger small mt-2">
                    <strong>Compilation Error:</strong> Open the Error tab below to inspect details.
                </div>
            `;
        } else if (!isAccepted) {
            consoleHtml += `
                <div class="p-2 bg-warning bg-opacity-10 border border-warning rounded text-warning small mt-2">
                    <strong>${isRuntimeError ? 'Runtime Error' : 'Incorrect Answer'}:</strong> Check failed test cases or unlock progressive hints.
                </div>
            `;
        }

        consoleOutput.innerHTML = consoleHtml;

        if (testResultsOutput && data.testResults && data.testResults.length > 0) {
            let trHtml = `<div class="table-responsive"><table class="table table-dark table-sm small mb-0">
                <thead><tr><th>#</th><th>Input</th><th>Expected</th><th>Actual</th><th>Status</th></tr></thead><tbody>`;
            data.testResults.forEach(tr => {
                trHtml += `
                    <tr>
                        <td>${tr.testCaseNumber} ${tr.isHidden ? '<span class="badge bg-secondary">Hidden</span>' : ''}</td>
                        <td class="font-monospace">${escapeHtml(tr.input || '')}</td>
                        <td class="font-monospace text-success">${escapeHtml(tr.expectedOutput || '')}</td>
                        <td class="font-monospace ${tr.passed ? 'text-success' : 'text-danger'}">${escapeHtml(tr.actualOutput || '')}</td>
                        <td>${tr.passed ? '<span class="badge bg-success">Passed</span>' : '<span class="badge bg-danger">Failed</span>'}</td>
                    </tr>
                `;
            });
            trHtml += `</tbody></table></div>`;
            testResultsOutput.innerHTML = trHtml;
        }

        if (errorOutput) {
            if (isCompError || isRuntimeError) {
                const errText = data.compileError || data.runtimeError || data.output || 'Unknown error occurred.';
                errorOutput.innerHTML = `
                    <div class="p-3 bg-dark text-danger font-monospace small rounded border border-danger mb-3">
                        <strong>${isCompError ? 'Compilation Error' : 'Runtime Error'}:</strong><br>
                        <pre class="mb-0 text-danger mt-1">${escapeHtml(errText)}</pre>
                    </div>
                    <div class="d-flex gap-2">
                        <button type="button" class="btn btn-sm btn-outline-light" onclick="document.getElementById('codeEditor').focus()">Back to Editor</button>
                        <button type="button" class="btn btn-sm btn-danger" onclick="askAiToExplainError()"><i class="bi bi-robot me-1"></i> Ask AI to Explain</button>
                    </div>
                `;
                if (errorTabBtn) {
                    new bootstrap.Tab(errorTabBtn).show();
                }
            } else {
                errorOutput.innerHTML = `<span class="text-success small"><i class="bi bi-check2-circle me-1"></i> No compilation or runtime errors.</span>`;
            }
        }
    }

    // AI Error Explanation Handler
    window.askAiToExplainError = async function () {
        const code = codeEditor ? codeEditor.value : '';
        const language = languageSelect ? languageSelect.value : 'Java';
        const errElement = errorOutput ? errorOutput.querySelector('pre') : null;
        const errorMessage = errElement ? errElement.innerText : 'Syntax / Runtime Error';

        const modal = new bootstrap.Modal(document.getElementById('aiErrorModal'));
        const modalBody = document.getElementById('aiErrorModalBody');
        modalBody.innerHTML = `
            <div class="text-center py-4">
                <div class="spinner-border text-danger" role="status"></div>
                <p class="mt-3 text-muted">AI is analyzing what happened and formulating guidance...</p>
            </div>
        `;
        modal.show();

        try {
            const response = await fetch('/api/ai/explain-error', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    problemId: Number(problemId),
                    language: language,
                    code: code,
                    errorMessage: errorMessage
                })
            });
            const data = await response.json();

            modalBody.innerHTML = `
                <div class="p-2">
                    <div class="mb-3">
                        <h6 class="fw-bold text-danger"><i class="bi bi-question-diamond-fill me-1"></i> What Happened?</h6>
                        <p class="bg-light p-3 rounded border text-dark small mb-0">${escapeHtml(data.whatHappened)}</p>
                    </div>
                    <div class="mb-3">
                        <h6 class="fw-bold text-dark"><i class="bi bi-search me-1"></i> Why Did It Happen?</h6>
                        <p class="bg-light p-3 rounded border text-muted small mb-0">${escapeHtml(data.whyDidItHappen)}</p>
                    </div>
                    <div class="mb-3">
                        <h6 class="fw-bold text-dark"><i class="bi bi-geo-alt-fill text-primary me-1"></i> Where is the Problem?</h6>
                        <p class="bg-light p-3 rounded border text-dark small mb-0 font-monospace">${escapeHtml(data.whereIsTheProblem)}</p>
                    </div>
                    <div class="mb-3">
                        <h6 class="fw-bold text-success"><i class="bi bi-tools me-1"></i> How Can You Fix It?</h6>
                        <div class="bg-light p-3 rounded border text-dark small mb-0">${escapeHtml(data.howToFix || '').replace(/\n/g, '<br>')}</div>
                    </div>
                    <div class="alert alert-info py-2 small mb-0">
                        <i class="bi bi-book-half me-1"></i> <strong>Concept to Revise:</strong> <span class="badge bg-primary">${escapeHtml(data.conceptToRevise)}</span>
                    </div>
                </div>
            `;
        } catch (err) {
            modalBody.innerHTML = `<div class="alert alert-danger">Unable to load AI Error Explanation: ${escapeHtml(err.message)}</div>`;
        }
    };

    // Progressive Hint Unlocker (Tier-by-tier explicit unlock)
    window.unlockHint = async function (hintNumber) {
        const btn = document.getElementById(`hint-btn-${hintNumber}`);
        const contentDiv = document.getElementById(`hint-content-${hintNumber}`);
        const card = document.getElementById(`hint-card-${hintNumber}`);

        if (btn) btn.disabled = true;

        try {
            const response = await fetch(`/api/hints/${problemId}/${hintNumber}`, { method: 'POST' });
            const data = await response.json();

            if (data.success || data.content) {
                if (contentDiv) {
                    contentDiv.innerHTML = `<div class="p-3 bg-light rounded text-dark mt-2 border">${escapeHtml(data.content || '').replace(/\n/g, '<br>')}</div>`;
                    contentDiv.classList.remove('d-none');
                }
                if (btn) {
                    btn.classList.remove('btn-outline-primary');
                    btn.classList.add('btn-success');
                    btn.innerHTML = `<i class="bi bi-check2-circle me-1"></i> Hint ${hintNumber} Unlocked`;
                }
                if (card) card.classList.add('unlocked');

                const nextBtn = document.getElementById(`hint-btn-${hintNumber + 1}`);
                if (nextBtn) nextBtn.disabled = false;

                if (window.showToast) window.showToast('Hint Unlocked', `Hint ${hintNumber} is now active.`, 'success');
            }
        } catch (err) {
            if (window.showToast) window.showToast('Error', 'Unable to unlock hint: ' + err.message, 'error');
            if (btn) btn.disabled = false;
        }
    };

    // AI Code Review Modal
    if (aiReviewBtn) {
        aiReviewBtn.addEventListener('click', async () => {
            const code = codeEditor ? codeEditor.value : '';
            const language = languageSelect ? languageSelect.value : 'Java';

            const modal = new bootstrap.Modal(document.getElementById('aiReviewModal'));
            const modalBody = document.getElementById('aiReviewModalBody');
            modalBody.innerHTML = `
                <div class="text-center py-5">
                    <div class="spinner-border text-primary" role="status"></div>
                    <p class="mt-3 text-muted">AI is analyzing your algorithm, time complexity, and edge cases...</p>
                </div>
            `;
            modal.show();

            try {
                const response = await fetch('/api/ai/code-review', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ problemId: Number(problemId), code: code, language: language })
                });
                const data = await response.json();

                modalBody.innerHTML = `
                    <div class="p-2">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <span class="badge ${data.correctness && data.correctness.includes('Valid') ? 'bg-success' : 'bg-warning text-dark'} p-2">
                                <i class="bi bi-shield-check me-1"></i> ${escapeHtml(data.correctness || 'Logic Checked')}
                            </span>
                            <span class="badge bg-secondary p-2">
                                <i class="bi bi-cpu me-1"></i> ${data.fallbackMode ? 'AI Engine (Built-in Knowledge)' : 'Live AI Engine'}
                            </span>
                        </div>
                        <div class="row g-3 mb-3">
                            <div class="col-md-6">
                                <div class="card p-3 bg-light border">
                                    <h6 class="text-primary mb-1"><i class="bi bi-stopwatch me-1"></i> Time Complexity</h6>
                                    <div class="fw-bold">${escapeHtml(data.timeComplexity || 'O(n)')}</div>
                                </div>
                            </div>
                            <div class="col-md-6">
                                <div class="card p-3 bg-light border">
                                    <h6 class="text-primary mb-1"><i class="bi bi-memory me-1"></i> Space Complexity</h6>
                                    <div class="fw-bold">${escapeHtml(data.spaceComplexity || 'O(1)')}</div>
                                </div>
                            </div>
                        </div>
                        <div class="mb-3">
                            <h6 class="fw-bold text-dark"><i class="bi bi-lightbulb-fill text-warning me-1"></i> Optimization Suggestions</h6>
                            <p class="text-muted bg-light p-3 rounded border">${escapeHtml(data.optimizationSuggestion || 'Optimal time and space bounds achieved.')}</p>
                        </div>
                        <div class="mb-3">
                            <h6 class="fw-bold text-dark"><i class="bi bi-signpost-split-fill text-primary me-1"></i> Recommended Approach</h6>
                            <p class="text-muted bg-light p-3 rounded border">${escapeHtml(data.betterApproach || 'Maintain invariant tracking and handle empty inputs cleanly.')}</p>
                        </div>
                    </div>
                `;
            } catch (err) {
                modalBody.innerHTML = `<div class="alert alert-danger">Failed to review code: ${escapeHtml(err.message)}</div>`;
            }
        });
    }
});
