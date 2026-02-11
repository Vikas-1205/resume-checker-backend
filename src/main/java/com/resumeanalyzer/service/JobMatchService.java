package com.resumeanalyzer.service;

import com.resumeanalyzer.model.entity.JobMatch;
import com.resumeanalyzer.model.request.JobMatchRequest;
import com.resumeanalyzer.model.response.JobMatchResponse;
import com.resumeanalyzer.model.response.SkillMatchResult;
import com.resumeanalyzer.repository.JobMatchRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobMatchService {

    private final ResumeParserService parserService;
    private final SkillMatchService skillMatchService;
    private final JobMatchRepository jobMatchRepository;

    public JobMatchService(
            ResumeParserService parserService,
            SkillMatchService skillMatchService,
            JobMatchRepository jobMatchRepository) {
        this.parserService = parserService;
        this.skillMatchService = skillMatchService;
        this.jobMatchRepository = jobMatchRepository;
    }

    /**
     * Compare resume against a job description.
     * Extracts skills from both, computes match, and persists to job_matches
     * collection.
     */
    public JobMatchResponse compareWithJobDescription(JobMatchRequest request) {
        String resumeText = request.getResumeText();
        String jobDescription = request.getJobDescription();

        // Extract skills from resume and job description
        List<String> resumeSkills = parserService.extractSkills(resumeText);
        List<String> jobSkills = parserService.extractSkills(jobDescription);

        // Perform skill matching
        SkillMatchResult matchResult = skillMatchService.matchSkills(resumeSkills, jobDescription);

        // Generate job-specific suggestions
        List<String> suggestions = generateJobMatchSuggestions(matchResult, resumeSkills, jobSkills);

        // Build and persist entity
        JobMatch entity = JobMatch.builder()
                .resumeText(resumeText)
                .jobDescription(jobDescription)
                .resumeSkills(resumeSkills)
                .jobSkills(jobSkills)
                .matchedSkills(matchResult != null ? matchResult.getMatchedSkills() : new ArrayList<>())
                .missingSkills(matchResult != null ? matchResult.getMissingSkills() : new ArrayList<>())
                .matchPercentage(matchResult != null ? matchResult.getMatchPercentage() : 0.0)
                .suggestions(suggestions)
                .createdAt(LocalDateTime.now())
                .build();

        JobMatch saved = jobMatchRepository.save(entity);

        return mapToResponse(saved);
    }

    /**
     * Generate suggestions specific to job matching.
     */
    private List<String> generateJobMatchSuggestions(
            SkillMatchResult matchResult,
            List<String> resumeSkills,
            List<String> jobSkills) {
        List<String> suggestions = new ArrayList<>();

        if (matchResult == null || jobSkills.isEmpty()) {
            suggestions.add(
                    "No skills could be extracted from the job description. Please provide a more detailed job description.");
            return suggestions;
        }

        double matchPct = matchResult.getMatchPercentage();
        List<String> missing = matchResult.getMissingSkills();

        // Match level feedback
        if (matchPct >= 80) {
            suggestions.add("Excellent match! Your resume aligns very well with this job description.");
        } else if (matchPct >= 60) {
            suggestions.add("Good match. A few skill additions would make your resume even stronger for this role.");
        } else if (matchPct >= 40) {
            suggestions.add("Moderate match. Consider tailoring your resume to better fit this job description.");
        } else if (matchPct >= 20) {
            suggestions.add("Low match. Significant skill gaps exist between your resume and this job description.");
        } else {
            suggestions.add(
                    "Very low match. This role may require skills significantly different from your current profile.");
        }

        // Missing skills suggestions
        if (missing != null && !missing.isEmpty()) {
            if (missing.size() <= 3) {
                suggestions.add("Add these missing skills to improve your match: " + String.join(", ", missing) + ".");
            } else {
                List<String> top5 = missing.subList(0, Math.min(5, missing.size()));
                suggestions.add("Key skills to add: " + String.join(", ", top5) + ".");
                if (missing.size() > 5) {
                    suggestions.add("There are " + (missing.size() - 5)
                            + " additional skills from the job description not found in your resume.");
                }
            }
        }

        // Extra skills the candidate has
        if (resumeSkills.size() > jobSkills.size()) {
            suggestions.add(
                    "You have additional skills beyond the job requirements — highlight relevant ones in your cover letter.");
        }

        return suggestions;
    }

    private JobMatchResponse mapToResponse(JobMatch entity) {
        return JobMatchResponse.builder()
                .id(entity.getId())
                .resumeId(entity.getResumeId())
                .resumeSkills(entity.getResumeSkills())
                .jobSkills(entity.getJobSkills())
                .matchedSkills(entity.getMatchedSkills())
                .missingSkills(entity.getMissingSkills())
                .matchPercentage(entity.getMatchPercentage())
                .suggestions(entity.getSuggestions())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
