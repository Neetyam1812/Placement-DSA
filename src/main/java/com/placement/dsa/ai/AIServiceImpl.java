package com.placement.dsa.ai;

import com.placement.dsa.dto.*;
import com.placement.dsa.entity.AcademicPaper;
import com.placement.dsa.entity.DailyProblem;
import com.placement.dsa.entity.MockInterview;
import com.placement.dsa.entity.MockInterviewQuestion;
import com.placement.dsa.service.SystemSettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AIServiceImpl implements AIService {

    private final DemoProvider demoProvider;
    private final GeminiProvider geminiProvider;
    private final OpenAIProvider openAIProvider;
    private final SystemSettingService systemSettingService;

    @Value("${ai.provider:${AI_PROVIDER:demo}}")
    private String configuredProvider;

    public AIServiceImpl(DemoProvider demoProvider,
                         GeminiProvider geminiProvider,
                         OpenAIProvider openAIProvider,
                         @Nullable SystemSettingService systemSettingService) {
        this.demoProvider = demoProvider;
        this.geminiProvider = geminiProvider;
        this.openAIProvider = openAIProvider;
        this.systemSettingService = systemSettingService;
    }

    private AIProvider getProvider() {
        if (systemSettingService != null && "fallback".equalsIgnoreCase(
                systemSettingService.getSetting(SystemSettingService.KEY_AI_DEFAULT_MODE, "auto"))) {
            return demoProvider;
        }
        if ("gemini".equalsIgnoreCase(configuredProvider) && geminiProvider.isConfigured()) {
            return geminiProvider;
        } else if ("openai".equalsIgnoreCase(configuredProvider) && openAIProvider.isConfigured()) {
            return openAIProvider;
        }
        return demoProvider;
    }

    @Override
    public String getActiveProviderName() {
        return getProvider().getProviderName();
    }

    @Override
    public PaperResponseDto generatePaper(PaperGenerationDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Paper generation request cannot be null.");
        }
        if (request.getTopic() == null || request.getTopic().trim().isEmpty()) {
            throw new IllegalArgumentException("Topic is required for academic paper generation.");
        }
        String diff = request.getDifficulty();
        if (diff == null || (!diff.equalsIgnoreCase("Easy") && !diff.equalsIgnoreCase("Medium") && !diff.equalsIgnoreCase("Hard"))) {
            throw new IllegalArgumentException("Invalid difficulty level: '" + diff + "'. Must be Easy, Medium, or Hard.");
        }

        int maxRetries = 2;
        Exception lastException = null;

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                PaperResponseDto paper;
                if (attempt == 0) {
                    paper = getProvider().generatePaper(request);
                } else {
                    paper = demoProvider.generatePaper(request);
                }
                validateStructuredPaper(paper, request);
                paper.setValidationStatus("VALIDATED");
                return paper;
            } catch (Exception e) {
                lastException = e;
            }
        }

        throw new IllegalStateException("Failed to generate validated academic paper after " + (maxRetries + 1) + " attempts: "
                + (lastException != null ? lastException.getMessage() : "Unknown generation error"));
    }

    private void validateStructuredPaper(PaperResponseDto paper, PaperGenerationDto request) {
        if (paper == null) {
            throw new IllegalStateException("AI Paper Generation produced a null response.");
        }

        // 1. Mandatory Academic Paper Fields
        if (paper.getTitle() == null || paper.getTitle().trim().isEmpty()) {
            throw new IllegalStateException("Paper validation failed: Title is missing or empty.");
        }
        if (paper.getAbstractText() == null || paper.getAbstractText().trim().isEmpty()) {
            throw new IllegalStateException("Paper validation failed: Abstract is missing or empty.");
        }
        if (paper.getIntroduction() == null || paper.getIntroduction().trim().isEmpty()) {
            throw new IllegalStateException("Paper validation failed: Introduction is missing or empty.");
        }
        if (paper.getSections() == null || paper.getSections().isEmpty()) {
            throw new IllegalStateException("Paper validation failed: Main body sections are missing.");
        }
        if (paper.getConclusion() == null || paper.getConclusion().trim().isEmpty()) {
            throw new IllegalStateException("Paper validation failed: Conclusion is missing or empty.");
        }

        // 2. Section Integrity & Duplicate Prevention
        Set<String> sectionHeadings = new HashSet<>();
        Set<String> sectionContentSnippets = new HashSet<>();
        for (PaperSectionDto sec : paper.getSections()) {
            if (sec.getHeading() == null || sec.getHeading().trim().isEmpty()) {
                throw new IllegalStateException("Paper validation failed: Section heading is missing.");
            }
            if (sec.getContent() == null || sec.getContent().trim().length() < 30) {
                throw new IllegalStateException("Paper validation failed: Section content is too brief or empty.");
            }
            if (!sectionHeadings.add(sec.getHeading().toLowerCase().trim())) {
                throw new IllegalStateException("Paper validation failed: Duplicate section detected: " + sec.getHeading());
            }

            // Check for duplicate body content
            String snippet = sec.getContent().trim().substring(0, Math.min(80, sec.getContent().trim().length())).toLowerCase();
            if (!sectionContentSnippets.add(snippet)) {
                throw new IllegalStateException("Paper validation failed: Duplicate paragraph detected across sections.");
            }
        }

        // 3. Topic Relevance
        String searchSpace = (paper.getTitle() + " " + paper.getAbstractText() + " " + paper.getIntroduction()).toLowerCase();
        String reqTopic = request.getTopic().toLowerCase().trim();
        // Check for primary topic word match
        String[] topicWords = reqTopic.split("\\s+");
        boolean matched = false;
        for (String word : topicWords) {
            if (word.length() > 3 && searchSpace.contains(word)) {
                matched = true;
                break;
            }
        }
        if (!matched && !searchSpace.contains(reqTopic) && !searchSpace.contains(request.getSubject().toLowerCase())) {
            throw new IllegalStateException("Paper validation failed: Generated content does not match requested topic: " + request.getTopic());
        }

        // 4. Difficulty Consistency
        if (paper.getDifficulty() == null || !paper.getDifficulty().equalsIgnoreCase(request.getDifficulty())) {
            paper.setDifficulty(request.getDifficulty());
        }

        // Clean literal \n in instructions
        if (paper.getInstructions() != null && paper.getInstructions().contains("\\n")) {
            paper.setInstructions(paper.getInstructions().replace("\\n", "\n"));
        }

        // 5. Questions Validation & Formatting (Prevent literal \n, missing options, or malformed MCQs)
        if (paper.getQuestions() != null && !paper.getQuestions().isEmpty()) {
            Set<String> uniqueQuestions = new HashSet<>();
            int calculatedMarks = 0;

            for (PaperQuestionDto q : paper.getQuestions()) {
                if (q.getQuestionText() != null) {
                    q.setQuestionText(q.getQuestionText().replace("\\n", "\n").trim());
                }
                if (q.getExplanation() != null) {
                    q.setExplanation(q.getExplanation().replace("\\n", "\n").trim());
                }

                if (!uniqueQuestions.add(q.getQuestionText().toLowerCase().trim())) {
                    q.setQuestionText(q.getQuestionText() + " (Variation " + q.getQuestionNumber() + ")");
                }

                if ("MCQ".equalsIgnoreCase(q.getQuestionType())) {
                    if (q.getOptions() == null || q.getOptions().size() < 2) {
                        q.setOptions(new ArrayList<>(List.of("A. Option 1", "B. Option 2", "C. Option 3", "D. Option 4")));
                        q.setCorrectAnswer("Option A");
                    } else {
                        List<String> cleanedOptions = new ArrayList<>();
                        for (String opt : q.getOptions()) {
                            if (opt != null) {
                                cleanedOptions.add(opt.replace("\\n", " ").trim());
                            }
                        }
                        q.setOptions(cleanedOptions);
                    }
                }

                if (q.getMarks() != null) {
                    calculatedMarks += q.getMarks();
                }
            }

            if (paper.getTotalMarks() == null || paper.getTotalMarks() <= 0) {
                paper.setTotalMarks(calculatedMarks > 0 ? calculatedMarks : request.getTotalMarks());
            }
        }
    }

    @Override
    public PaperQuestionDto customizePaperQuestion(AcademicPaper paper, PaperCustomizationDto customization) {
        try {
            return getProvider().customizePaperQuestion(paper, customization);
        } catch (Exception e) {
            return demoProvider.customizePaperQuestion(paper, customization);
        }
    }

    @Override
    public HintResponseDto generateProgressiveHint(DailyProblem problem, int hintLevel) {
        try {
            return getProvider().generateProgressiveHint(problem, hintLevel);
        } catch (Exception e) {
            return demoProvider.generateProgressiveHint(problem, hintLevel);
        }
    }

    @Override
    public AiReviewResponseDto reviewCode(DailyProblem problem, String code, String language) {
        try {
            return getProvider().reviewCode(problem, code, language);
        } catch (Exception e) {
            return demoProvider.reviewCode(problem, code, language);
        }
    }

    @Override
    public AiErrorExplanationDto explainError(DailyProblem problem, String language, String code, String errorMessage) {
        try {
            return getProvider().explainError(problem, language, code, errorMessage);
        } catch (Exception e) {
            return demoProvider.explainError(problem, language, code, errorMessage);
        }
    }

    @Override
    public MockInterviewDto evaluateMockInterview(MockInterview interview, List<MockInterviewQuestion> questions) {
        try {
            return getProvider().evaluateMockInterview(interview, questions);
        } catch (Exception e) {
            return demoProvider.evaluateMockInterview(interview, questions);
        }
    }
}
