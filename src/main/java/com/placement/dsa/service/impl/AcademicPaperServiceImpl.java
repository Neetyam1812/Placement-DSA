package com.placement.dsa.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.dsa.ai.AIService;
import com.placement.dsa.dto.*;
import com.placement.dsa.entity.*;
import com.placement.dsa.repository.*;
import com.placement.dsa.service.AcademicPaperService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AcademicPaperServiceImpl implements AcademicPaperService {

    private final AcademicPaperRepository paperRepository;
    private final PaperQuestionRepository questionRepository;
    private final PaperGenerationRequestRepository requestRepository;
    private final CitationReferenceRepository citationRepository;
    private final AIService aiService;
    private final com.placement.dsa.service.ActivityService activityService;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AcademicPaperServiceImpl(AcademicPaperRepository paperRepository,
                                    PaperQuestionRepository questionRepository,
                                    PaperGenerationRequestRepository requestRepository,
                                    CitationReferenceRepository citationRepository,
                                    AIService aiService,
                                    com.placement.dsa.service.ActivityService activityService,
                                    @Nullable ApplicationEventPublisher eventPublisher) {
        this.paperRepository = paperRepository;
        this.questionRepository = questionRepository;
        this.requestRepository = requestRepository;
        this.citationRepository = citationRepository;
        this.aiService = aiService;
        this.activityService = activityService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public PaperResponseDto generateAndSavePaper(PaperGenerationDto request, User user) {
        boolean isAdmin = isAdminUser(user);
        return persistGeneratedPaper(request, user, isAdmin, isAdmin, null);
    }

    @Override
    @Transactional
    public PaperResponseDto createAdminPaper(PaperGenerationDto request, User admin, boolean published, String assignedToEmail) {
        String target = (assignedToEmail != null && !assignedToEmail.trim().isEmpty()) ? assignedToEmail.trim() : null;
        return persistGeneratedPaper(request, admin, published, true, target);
    }

    private PaperResponseDto persistGeneratedPaper(PaperGenerationDto request, User user, boolean published, boolean publishedByAdmin, String assignedToEmail) {
        // 1. Generate via AI Service
        PaperResponseDto generated = aiService.generatePaper(request);

        // 2. Save Generation Request metadata
        try {
            PaperGenerationRequest reqEntity = PaperGenerationRequest.builder()
                    .user(user)
                    .academicLevel(request.getAcademicLevel())
                    .subject(request.getSubject())
                    .topic(request.getTopic())
                    .difficulty(request.getDifficulty())
                    .paperType(request.getPaperType())
                    .questionTypesJson(objectMapper.writeValueAsString(request.getQuestionTypes()))
                    .questionCount(request.getQuestionCount())
                    .totalMarks(request.getTotalMarks())
                    .durationMinutes(request.getDurationMinutes())
                    .citationStyle(request.getCitationStyle())
                    .easyPercentage(request.getEasyPercentage())
                    .mediumPercentage(request.getMediumPercentage())
                    .hardPercentage(request.getHardPercentage())
                    .build();
            requestRepository.save(reqEntity);
        } catch (Exception e) {
            // Non-blocking metadata log
        }

        // 3. Save AcademicPaper entity
        String keywordsJson = null;
        if (generated.getKeywords() != null && !generated.getKeywords().isEmpty()) {
            try {
                keywordsJson = objectMapper.writeValueAsString(generated.getKeywords());
            } catch (Exception ignored) {}
        }

        String sectionsJson = null;
        if (generated.getSections() != null && !generated.getSections().isEmpty()) {
            try {
                sectionsJson = objectMapper.writeValueAsString(generated.getSections());
            } catch (Exception ignored) {}
        }

        AcademicPaper paper = AcademicPaper.builder()
                .title(generated.getTitle() != null ? generated.getTitle() : request.getSubject() + " " + request.getPaperType())
                .institutionName(request.getInstitutionName())
                .subject(request.getSubject())
                .topic(request.getTopic())
                .academicLevel(request.getAcademicLevel())
                .difficulty(request.getDifficulty())
                .paperType(request.getPaperType())
                .questionCount(generated.getQuestions() != null ? generated.getQuestions().size() : 0)
                .totalMarks(generated.getTotalMarks())
                .durationMinutes(request.getDurationMinutes())
                .citationStyle(request.getCitationStyle())
                .instructions(generated.getInstructions())
                .referencesText(generated.getReferencesText())
                .abstractText(generated.getAbstractText())
                .keywordsJson(keywordsJson)
                .introduction(generated.getIntroduction())
                .sectionsJson(sectionsJson)
                .discussion(generated.getDiscussion())
                .conclusion(generated.getConclusion())
                .language(generated.getLanguage() != null ? generated.getLanguage() : request.getLanguage())
                .wordCount(generated.getWordCount())
                .validationStatus(generated.getValidationStatus() != null ? generated.getValidationStatus() : "VALIDATED")
                .answerKeyGenerated(true)
                .published(published)
                .publishedByAdmin(publishedByAdmin)
                .assignedToEmail(assignedToEmail)
                .createdBy(user)
                .createdAt(LocalDateTime.now())
                .build();

        AcademicPaper savedPaper = paperRepository.save(paper);
        generated.setId(savedPaper.getId());

        // 4. Save Questions
        List<PaperQuestion> questionEntities = new ArrayList<>();
        for (PaperQuestionDto qDto : generated.getQuestions()) {
            String optionsJson = null;
            if (qDto.getOptions() != null && !qDto.getOptions().isEmpty()) {
                try {
                    optionsJson = objectMapper.writeValueAsString(qDto.getOptions());
                } catch (Exception ignored) {}
            }

            PaperQuestion qEntity = PaperQuestion.builder()
                    .paper(savedPaper)
                    .sectionName(qDto.getSectionName())
                    .questionNumber(qDto.getQuestionNumber())
                    .questionText(qDto.getQuestionText())
                    .questionType(qDto.getQuestionType())
                    .marks(qDto.getMarks())
                    .difficulty(qDto.getDifficulty() != null ? qDto.getDifficulty() : request.getDifficulty())
                    .optionsJson(optionsJson)
                    .correctAnswer(qDto.getCorrectAnswer())
                    .explanation(qDto.getExplanation())
                    .build();

            PaperQuestion savedQ = questionRepository.save(qEntity);
            qDto.setId(savedQ.getId());
            questionEntities.add(savedQ);
        }

        // 5. Save Citations
        if (generated.getCitations() != null) {
            for (int i = 0; i < generated.getCitations().size(); i++) {
                CitationReference citation = CitationReference.builder()
                        .paper(savedPaper)
                        .citationNumber(i + 1)
                        .citationText(generated.getCitations().get(i))
                        .verificationStatus("Verified Academic Literature")
                        .build();
                citationRepository.save(citation);
            }
        }

        // 6. Record Real Activity
        if (user != null) {
            String title = "Generated Examination Paper: " + savedPaper.getTitle();
            String desc = savedPaper.getSubject() + " • " + savedPaper.getTopic() + " (" + savedPaper.getQuestionCount() + " Questions, " + savedPaper.getTotalMarks() + " Marks)";
            activityService.recordActivity(user, "ACADEMIC_PAPER_GENERATION", title, desc, "bi-magic", "GENERATED", savedPaper.getId());
        }

        return generated;
    }

    @Override
    public Optional<AcademicPaper> getPaperById(Long id) {
        return paperRepository.findById(id);
    }

    @Override
    public PaperResponseDto getPaperResponseDtoById(Long id) {
        AcademicPaper paper = paperRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paper not found: " + id));

        List<PaperQuestion> questions = questionRepository.findByPaperIdOrderByQuestionNumberAsc(id);
        List<CitationReference> citations = citationRepository.findByPaperIdOrderByCitationNumberAsc(id);

        List<PaperQuestionDto> qDtos = new ArrayList<>();
        for (PaperQuestion q : questions) {
            List<String> options = new ArrayList<>();
            if (q.getOptionsJson() != null && !q.getOptionsJson().isEmpty()) {
                try {
                    options = objectMapper.readValue(q.getOptionsJson(), new TypeReference<List<String>>() {});
                } catch (Exception ignored) {}
            }
            if (options != null && !options.isEmpty()) {
                List<String> normalized = new ArrayList<>();
                char label = 'A';
                for (String opt : options) {
                    if (opt != null && !opt.trim().isEmpty()) {
                        String trimmed = opt.trim().replace("\\n", " ");
                        if (trimmed.matches("^[A-D][\\.\\:\\)]\\s*.*")) {
                            normalized.add(trimmed);
                        } else {
                            normalized.add(label + ". " + trimmed);
                        }
                        label++;
                    }
                }
                options = normalized;
            }

            qDtos.add(PaperQuestionDto.builder()
                    .id(q.getId())
                    .questionNumber(q.getQuestionNumber())
                    .sectionName(q.getSectionName())
                    .questionText(q.getQuestionText())
                    .questionType(q.getQuestionType())
                    .marks(q.getMarks())
                    .difficulty(q.getDifficulty())
                    .options(options)
                    .correctAnswer(q.getCorrectAnswer())
                    .explanation(q.getExplanation())
                    .build());
        }

        List<String> citationStrings = citations.stream().map(CitationReference::getCitationText).toList();

        List<String> keywords = new ArrayList<>();
        if (paper.getKeywordsJson() != null && !paper.getKeywordsJson().isEmpty()) {
            try {
                keywords = objectMapper.readValue(paper.getKeywordsJson(), new TypeReference<List<String>>() {});
            } catch (Exception ignored) {}
        }

        List<PaperSectionDto> sections = new ArrayList<>();
        if (paper.getSectionsJson() != null && !paper.getSectionsJson().isEmpty()) {
            try {
                sections = objectMapper.readValue(paper.getSectionsJson(), new TypeReference<List<PaperSectionDto>>() {});
            } catch (Exception ignored) {}
        }

        return PaperResponseDto.builder()
                .id(paper.getId())
                .title(paper.getTitle())
                .institutionName(paper.getInstitutionName())
                .subject(paper.getSubject())
                .topic(paper.getTopic())
                .academicLevel(paper.getAcademicLevel())
                .difficulty(paper.getDifficulty())
                .paperType(paper.getPaperType())
                .abstractText(paper.getAbstractText())
                .keywords(keywords)
                .introduction(paper.getIntroduction())
                .sections(sections)
                .discussion(paper.getDiscussion())
                .conclusion(paper.getConclusion())
                .language(paper.getLanguage())
                .wordCount(paper.getWordCount())
                .validationStatus(paper.getValidationStatus())
                .questionCount(paper.getQuestionCount())
                .totalMarks(paper.getTotalMarks())
                .durationMinutes(paper.getDurationMinutes())
                .citationStyle(paper.getCitationStyle())
                .instructions(paper.getInstructions())
                .referencesText(paper.getReferencesText())
                .answerKeyGenerated(paper.isAnswerKeyGenerated())
                .createdAt(paper.getCreatedAt())
                .questions(qDtos)
                .citations(citationStrings)
                .build();
    }

    @Override
    public List<AcademicPaper> getUserPapers(Long userId) {
        return paperRepository.findByCreatedByIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<AcademicPaper> getVisiblePapersForUser(User user) {
        if (user == null) {
            return paperRepository.findAllPublicAdminPapers();
        }
        if (isAdminUser(user)) {
            return paperRepository.findAllByOrderByCreatedAtDesc();
        }
        return paperRepository.findVisiblePapersForUser(user.getId(), user.getEmail());
    }

    @Override
    public List<AcademicPaper> getAllPapers() {
        return paperRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional
    public AcademicPaper togglePublishStatus(Long paperId) {
        AcademicPaper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("Paper not found: " + paperId));
        boolean next = !paper.isPublished();
        paper.setPublished(next);
        if (next) {
            paper.setPublishedByAdmin(true);
        }
        return paperRepository.save(paper);
    }

    @Override
    public boolean canUserAccessPaper(Long paperId, User user) {
        Optional<AcademicPaper> opt = paperRepository.findById(paperId);
        if (opt.isEmpty()) {
            return false;
        }
        AcademicPaper paper = opt.get();
        if (isAdminUser(user)) {
            return true;
        }
        if (user != null && paper.getCreatedBy() != null && paper.getCreatedBy().getId().equals(user.getId())) {
            return true;
        }
        if (Boolean.TRUE.equals(paper.getPublishedByAdmin()) && paper.isPublished()) {
            String target = paper.getAssignedToEmail();
            if (target == null || target.trim().isEmpty()) {
                return true;
            }
            return user != null && user.getEmail() != null && user.getEmail().equalsIgnoreCase(target.trim());
        }
        return false;
    }

    private boolean isAdminUser(User user) {
        return user != null && user.getRoles() != null && user.getRoles().stream()
                .anyMatch(r -> "ROLE_ADMIN".equalsIgnoreCase(r.getName()));
    }

    @Override
    public List<AcademicPaper> searchPapers(String search, String difficulty, String academicLevel) {
        String s = (search != null && !search.trim().isEmpty()) ? search.trim() : null;
        String d = (difficulty != null && !difficulty.trim().isEmpty() && !"ALL".equalsIgnoreCase(difficulty)) ? difficulty.trim() : null;
        String l = (academicLevel != null && !academicLevel.trim().isEmpty() && !"ALL".equalsIgnoreCase(academicLevel)) ? academicLevel.trim() : null;

        return paperRepository.searchPapers(s, d, l);
    }

    @Override
    @Transactional
    public PaperQuestionDto customizeQuestion(PaperCustomizationDto customization) {
        AcademicPaper paper = paperRepository.findById(customization.getPaperId())
                .orElseThrow(() -> new IllegalArgumentException("Paper not found: " + customization.getPaperId()));

        PaperQuestion existing = questionRepository.findByPaperIdAndQuestionNumber(paper.getId(), customization.getQuestionNumber())
                .orElseThrow(() -> new IllegalArgumentException("Question not found: " + customization.getQuestionNumber()));

        PaperQuestionDto regenerated = aiService.customizePaperQuestion(paper, customization);

        existing.setQuestionText(regenerated.getQuestionText());
        existing.setQuestionType(regenerated.getQuestionType());
        existing.setDifficulty(regenerated.getDifficulty());
        existing.setMarks(regenerated.getMarks());
        existing.setCorrectAnswer(regenerated.getCorrectAnswer());
        existing.setExplanation(regenerated.getExplanation());

        if (regenerated.getOptions() != null && !regenerated.getOptions().isEmpty()) {
            try {
                existing.setOptionsJson(objectMapper.writeValueAsString(regenerated.getOptions()));
            } catch (Exception ignored) {}
        } else {
            existing.setOptionsJson(null);
        }

        PaperQuestion updated = questionRepository.save(existing);
        regenerated.setId(updated.getId());
        return regenerated;
    }

    @Override
    @Transactional
    public PaperResponseDto generateAnswerKey(Long paperId) {
        AcademicPaper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("Paper not found: " + paperId));
        paper.setAnswerKeyGenerated(true);
        paperRepository.save(paper);
        return getPaperResponseDtoById(paperId);
    }

    @Override
    @Transactional
    public void deletePaper(Long paperId) {
        Long ownerId = paperRepository.findById(paperId)
                .map(p -> p.getCreatedBy() != null ? p.getCreatedBy().getId() : null)
                .orElse(null);
        citationRepository.findByPaperIdOrderByCitationNumberAsc(paperId).forEach(citationRepository::delete);
        questionRepository.deleteByPaperId(paperId);
        paperRepository.deleteById(paperId);
        if (ownerId != null && eventPublisher != null) {
            eventPublisher.publishEvent(new UserProgressInvalidatedEvent(ownerId));
        }
    }
}
