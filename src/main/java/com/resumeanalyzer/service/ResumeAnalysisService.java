package com.resumeanalyzer.service;

import com.resumeanalyzer.exception.ResumeNotFoundException;
import com.resumeanalyzer.model.entity.ResumeAnalysis;
import com.resumeanalyzer.model.request.ResumeRequest;
import com.resumeanalyzer.model.response.ATSScoreBreakdown;
import com.resumeanalyzer.model.response.ResumeAnalysisResponse;
import com.resumeanalyzer.model.response.SkillMatchResult;
import com.resumeanalyzer.repository.ResumeAnalysisRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResumeAnalysisService {

    private final ResumeParserService parserService;
    private final ATSScoringService scoringService;
    private final SkillMatchService matchService;
    private final SuggestionService suggestionService;
    private final ResumeAnalysisRepository repository;

    public ResumeAnalysisService(
            ResumeParserService parserService,
            ATSScoringService scoringService,
            SkillMatchService matchService,
            SuggestionService suggestionService,
            ResumeAnalysisRepository repository) {
        this.parserService = parserService;
        this.scoringService = scoringService;
        this.matchService = matchService;
        this.suggestionService = suggestionService;
        this.repository = repository;
    }

    /**
     * Orchestrates the full resume analysis pipeline:
     * 1. Parse resume (skills, experience, education, projects)
     * 2. Calculate ATS score
     * 3. Match skills with job description (if provided)
     * 4. Generate improvement suggestions
     * 5. Persist to MongoDB
     * 6. Return structured response
     */
    public ResumeAnalysisResponse analyzeResume(ResumeRequest request) {
        String resumeText = request.getResumeText();
        String jobDescription = request.getJobDescription();

        // Step 1: Parse resume
        List<String> skills = parserService.extractSkills(resumeText);
        String experience = parserService.extractExperience(resumeText);
        List<String> education = parserService.extractEducation(resumeText);
        List<String> projects = parserService.extractProjects(resumeText);

        // Step 2: Calculate ATS score
        ATSScoreBreakdown atsBreakdown = scoringService.calculateScore(
                skills, experience, education, projects, resumeText);

        // Step 3: Skill match (if job description provided)
        SkillMatchResult matchResult = matchService.matchSkills(skills, jobDescription);

        // Step 4: Generate suggestions
        List<String> suggestions = suggestionService.generateSuggestions(
                skills, experience, education, projects,
                atsBreakdown, matchResult, resumeText);

        // Step 5: Build and persist entity
        ResumeAnalysis entity = ResumeAnalysis.builder()
                .resumeText(resumeText)
                .jobDescription(jobDescription)
                .extractedSkills(skills)
                .experience(experience)
                .education(education)
                .projects(projects)
                .atsScore(atsBreakdown.getTotalScore())
                .atsBreakdown(atsBreakdown)
                .skillMatchResult(matchResult)
                .suggestions(suggestions)
                .analyzedAt(LocalDateTime.now())
                .build();

        ResumeAnalysis saved = repository.save(entity);

        // Step 6: Build response
        return mapToResponse(saved);
    }

    /**
     * Retrieve a stored analysis by ID.
     */
    public ResumeAnalysisResponse getAnalysisById(String id) {
        ResumeAnalysis analysis = repository.findById(id)
                .orElseThrow(() -> new ResumeNotFoundException(id));
        return mapToResponse(analysis);
    }

    /**
     * Retrieve all stored analyses.
     */
    public List<ResumeAnalysisResponse> getAllAnalyses() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Map entity to response DTO.
     */
    private ResumeAnalysisResponse mapToResponse(ResumeAnalysis entity) {
        return ResumeAnalysisResponse.builder()
                .id(entity.getId())
                .extractedSkills(entity.getExtractedSkills())
                .experience(entity.getExperience())
                .education(entity.getEducation())
                .projects(entity.getProjects())
                .atsScore(entity.getAtsScore())
                .atsBreakdown(entity.getAtsBreakdown())
                .skillMatchResult(entity.getSkillMatchResult())
                .suggestions(entity.getSuggestions())
                .analyzedAt(entity.getAnalyzedAt())
                .build();
    }
}
