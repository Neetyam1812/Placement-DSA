// ===================================================================
// AI ACADEMIC PAPER GENERATOR - LANGUAGE SELECTION FIRST & MULTI-STEP WIZARD
// ===================================================================

document.addEventListener('DOMContentLoaded', () => {
    let currentStep = 1;
    let selectedLanguage = 'English';

    const langCards = document.querySelectorAll('.lang-card');
    const currentLangDisplay = document.getElementById('currentLangDisplay');
    const continueToWizardBtn = document.getElementById('continueToWizardBtn');
    const otherLanguageInputGroup = document.getElementById('otherLanguageInputGroup');
    const customLanguageInput = document.getElementById('customLanguageInput');
    const languageSelectionSection = document.getElementById('languageSelectionSection');
    const wizardContainer = document.getElementById('wizardContainer');
    const wizardLangBadge = document.getElementById('wizardLangBadge');
    const changeLanguageBtn = document.getElementById('changeLanguageBtn');

    const prevBtn = document.getElementById('wizardPrevBtn');
    const nextBtn = document.getElementById('wizardNextBtn');
    const generateBtn = document.getElementById('wizardGenerateBtn');
    const questionCountSelect = document.getElementById('questionCountSelect');
    const customQuestionCountInput = document.getElementById('customQuestionCountInput');
    const loadingOverlay = document.getElementById('generationLoadingOverlay');

    // Language Selection Handling
    langCards.forEach(card => {
        card.addEventListener('click', () => {
            langCards.forEach(c => {
                c.classList.remove('active', 'border-2', 'border-primary');
                const badge = c.querySelector('.badge');
                if (badge) badge.remove();
            });

            card.classList.add('active', 'border-2', 'border-primary');
            const lang = card.dataset.lang;

            if (lang === 'Other') {
                if (otherLanguageInputGroup) otherLanguageInputGroup.classList.remove('d-none');
                selectedLanguage = customLanguageInput && customLanguageInput.value.trim() ? customLanguageInput.value.trim() : 'Custom Language';
            } else {
                if (otherLanguageInputGroup) otherLanguageInputGroup.classList.add('d-none');
                selectedLanguage = lang;
            }

            const badge = document.createElement('span');
            badge.className = 'badge bg-primary text-white small mt-1';
            badge.textContent = 'Selected ✓';
            card.appendChild(badge);

            if (currentLangDisplay) {
                currentLangDisplay.textContent = `${selectedLanguage} ✓`;
            }
            if (wizardLangBadge) {
                wizardLangBadge.textContent = selectedLanguage;
            }
        });
    });

    if (customLanguageInput) {
        customLanguageInput.addEventListener('input', () => {
            selectedLanguage = customLanguageInput.value.trim() || 'Custom Language';
            if (currentLangDisplay) currentLangDisplay.textContent = `${selectedLanguage} ✓`;
            if (wizardLangBadge) wizardLangBadge.textContent = selectedLanguage;
        });
    }

    // Continue from Step 0 to Step 1
    if (continueToWizardBtn) {
        continueToWizardBtn.addEventListener('click', () => {
            if (languageSelectionSection) languageSelectionSection.classList.add('d-none');
            if (wizardContainer) wizardContainer.classList.remove('d-none');
            showStep(1);
            if (window.showToast) window.showToast('Language Set', `Paper medium set to ${selectedLanguage}`, 'success');
        });
    }

    // Change Language Button inside Wizard
    if (changeLanguageBtn) {
        changeLanguageBtn.addEventListener('click', () => {
            if (wizardContainer) wizardContainer.classList.add('d-none');
            if (languageSelectionSection) languageSelectionSection.classList.remove('d-none');
        });
    }

    // Custom question count toggle
    if (questionCountSelect) {
        questionCountSelect.addEventListener('change', () => {
            if (questionCountSelect.value === 'custom') {
                if (customQuestionCountInput) customQuestionCountInput.classList.remove('d-none');
            } else {
                if (customQuestionCountInput) customQuestionCountInput.classList.add('d-none');
            }
        });
    }

    function showStep(step) {
        currentStep = step;

        // Update Panels
        for (let i = 1; i <= 4; i++) {
            const panel = document.getElementById(`wizard-step-${i}`);
            const indicator = document.getElementById(`step-indicator-${i}`);

            if (panel) {
                if (i === step) {
                    panel.classList.remove('d-none');
                } else {
                    panel.classList.add('d-none');
                }
            }

            if (indicator) {
                if (i < step) {
                    indicator.className = 'wizard-step completed';
                } else if (i === step) {
                    indicator.className = 'wizard-step active';
                } else {
                    indicator.className = 'wizard-step';
                }
            }
        }

        // Navigation Buttons
        if (prevBtn) {
            if (step === 1) {
                prevBtn.classList.add('d-none');
            } else {
                prevBtn.classList.remove('d-none');
            }
        }

        if (nextBtn && generateBtn) {
            if (step === 4) {
                nextBtn.classList.add('d-none');
                generateBtn.classList.remove('d-none');
                updateSummary();
            } else {
                nextBtn.classList.remove('d-none');
                generateBtn.classList.add('d-none');
            }
        }
    }

    function updateSummary() {
        const subject = document.getElementById('subjectInput')?.value || 'Data Structures';
        const topic = document.getElementById('topicInput')?.value || 'Binary Search Trees';
        const level = document.getElementById('academicLevelSelect')?.value || 'Undergraduate';
        const difficulty = document.querySelector('input[name="difficulty"]:checked')?.value || 'Medium';
        const paperType = document.querySelector('input[name="paperType"]:checked')?.value || 'Practice Paper';
        const marks = document.getElementById('totalMarksInput')?.value || '50';
        const duration = document.getElementById('durationInput')?.value || '60';

        let count = 10;
        if (questionCountSelect) {
            count = questionCountSelect.value === 'custom' ? (customQuestionCountInput?.value || 15) : questionCountSelect.value;
        }

        if (document.getElementById('summaryLanguage')) document.getElementById('summaryLanguage').textContent = selectedLanguage;
        if (document.getElementById('summarySubject')) document.getElementById('summarySubject').textContent = subject;
        if (document.getElementById('summaryTopic')) document.getElementById('summaryTopic').textContent = topic;
        if (document.getElementById('summaryLevel')) document.getElementById('summaryLevel').textContent = level;
        if (document.getElementById('summaryDifficulty')) document.getElementById('summaryDifficulty').textContent = difficulty;
        if (document.getElementById('summaryPaperType')) document.getElementById('summaryPaperType').textContent = paperType;
        if (document.getElementById('summaryQuestions')) document.getElementById('summaryQuestions').textContent = `${count} Questions`;
        if (document.getElementById('summaryMarks')) document.getElementById('summaryMarks').textContent = `${marks} Marks`;
        if (document.getElementById('summaryDuration')) document.getElementById('summaryDuration').textContent = `${duration} Minutes`;
    }

    if (nextBtn) {
        nextBtn.addEventListener('click', () => {
            if (currentStep < 4) {
                showStep(currentStep + 1);
            }
        });
    }

    if (prevBtn) {
        prevBtn.addEventListener('click', () => {
            if (currentStep > 1) {
                showStep(currentStep - 1);
            }
        });
    }

    // Generation Process with 6-stage checklist animation
    if (generateBtn) {
        generateBtn.addEventListener('click', async () => {
            const subject = document.getElementById('subjectInput')?.value?.trim();
            const topic = document.getElementById('topicInput')?.value?.trim();
            const level = document.getElementById('academicLevelSelect')?.value || 'Undergraduate';
            const institution = document.getElementById('institutionInput')?.value || 'DEPARTMENT OF COMPUTER SCIENCE';
            const difficulty = document.querySelector('input[name="difficulty"]:checked')?.value || 'Medium';
            const paperType = document.querySelector('input[name="paperType"]:checked')?.value || 'Practice Paper';
            const marks = Number(document.getElementById('totalMarksInput')?.value || 50);
            const duration = Number(document.getElementById('durationInput')?.value || 60);
            const citationStyle = document.getElementById('citationStyleSelect')?.value || 'IEEE';

            // Frontend Validation
            if (!topic) {
                if (window.showToast) window.showToast('Validation Error', 'Please enter a specific topic for the paper.', 'error');
                showStep(1);
                document.getElementById('topicInput')?.focus();
                return;
            }
            if (!subject) {
                if (window.showToast) window.showToast('Validation Error', 'Please enter a subject / course name.', 'error');
                showStep(1);
                document.getElementById('subjectInput')?.focus();
                return;
            }

            let count = 10;
            if (questionCountSelect) {
                count = Number(questionCountSelect.value === 'custom' ? (customQuestionCountInput?.value || 15) : questionCountSelect.value);
            }

            const qTypeElements = document.querySelectorAll('input[name="questionTypes"]:checked');
            const selectedQTypes = Array.from(qTypeElements).map(e => e.value);

            // Prevent duplicate submissions
            generateBtn.disabled = true;
            generateBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Generating...';

            if (loadingOverlay) loadingOverlay.classList.remove('d-none');

            // Animated Checklist steps
            animateChecklist();

            const payload = {
                language: selectedLanguage,
                academicLevel: level,
                subject: subject,
                topic: topic,
                institutionName: institution,
                difficulty: difficulty,
                paperType: paperType,
                questionCount: count,
                totalMarks: marks,
                durationMinutes: duration,
                citationStyle: citationStyle,
                questionTypes: selectedQTypes
            };

            try {
                const response = await fetch('/api/papers/generate', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                });

                if (!response.ok) {
                    const errData = await response.json().catch(() => ({}));
                    throw new Error(errData.message || 'Server returned ' + response.status);
                }

                const paper = await response.json();
                setTimeout(() => {
                    window.location.href = `/paper-preview/${paper.id}`;
                }, 1800);
            } catch (err) {
                if (loadingOverlay) loadingOverlay.classList.add('d-none');
                generateBtn.disabled = false;
                generateBtn.innerHTML = '<i class="bi bi-magic me-2"></i> Generate Paper';
                if (window.showToast) {
                    window.showToast('Generation Error', 'Unable to generate paper: ' + err.message, 'error');
                } else {
                    alert('Unable to generate paper: ' + err.message);
                }
            }
        });
    }

    function animateChecklist() {
        const steps = ['chk-1', 'chk-2', 'chk-3', 'chk-4', 'chk-5', 'chk-6'];
        steps.forEach((id, idx) => {
            setTimeout(() => {
                const el = document.getElementById(id);
                if (el) {
                    el.className = 'text-success fw-bold';
                    el.innerHTML = el.innerHTML.replace('○', '✓');
                }
            }, (idx + 1) * 350);
        });
    }
});
