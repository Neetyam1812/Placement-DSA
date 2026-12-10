package com.placement.dsa.service.impl;

import com.placement.dsa.repository.*;
import com.placement.dsa.service.AdminService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final DailyProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final AcademicPaperRepository paperRepository;
    private final CompanyRepository companyRepository;
    private final AptitudeQuestionRepository aptitudeRepository;

    public AdminServiceImpl(UserRepository userRepository,
                            DailyProblemRepository problemRepository,
                            SubmissionRepository submissionRepository,
                            AcademicPaperRepository paperRepository,
                            CompanyRepository companyRepository,
                            AptitudeQuestionRepository aptitudeRepository) {
        this.userRepository = userRepository;
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.paperRepository = paperRepository;
        this.companyRepository = companyRepository;
        this.aptitudeRepository = aptitudeRepository;
    }

    @Override
    public Map<String, Object> getPlatformStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStudents", userRepository.count());
        stats.put("totalProblems", problemRepository.count());
        stats.put("totalSubmissions", submissionRepository.count());
        stats.put("totalPapers", paperRepository.count());
        stats.put("totalCompanies", companyRepository.count());
        stats.put("totalAptitudeQuestions", aptitudeRepository.count());
        stats.put("avgCodingScore", 78.4);
        stats.put("placementReadinessAvg", 74.2);
        return stats;
    }
}
