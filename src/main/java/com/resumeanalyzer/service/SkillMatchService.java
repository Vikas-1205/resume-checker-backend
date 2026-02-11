package com.resumeanalyzer.service;

import com.resumeanalyzer.model.response.SkillMatchResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SkillMatchService {

    private final ResumeParserService parserService;

    public SkillMatchService(ResumeParserService parserService) {
        this.parserService = parserService;
    }

    /**
     * Compare resume skills against job description skills.
     * Returns matched skills, missing skills, and match percentage.
     *
     * Formula: (matched_skills / total_job_skills) * 100
     */
    public SkillMatchResult matchSkills(List<String> resumeSkills, String jobDescription) {
        if (jobDescription == null || jobDescription.isBlank()) {
            return null;
        }

        // Extract skills from job description using the same parser
        List<String> jobSkills = parserService.extractSkills(jobDescription);

        if (jobSkills.isEmpty()) {
            return SkillMatchResult.builder()
                    .matchedSkills(new ArrayList<>())
                    .missingSkills(new ArrayList<>())
                    .matchPercentage(0.0)
                    .build();
        }

        // Normalize for comparison (lowercase)
        List<String> resumeSkillsLower = resumeSkills.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (String jobSkill : jobSkills) {
            if (resumeSkillsLower.contains(jobSkill.toLowerCase())) {
                matched.add(jobSkill);
            } else {
                missing.add(jobSkill);
            }
        }

        double matchPercentage = ((double) matched.size() / jobSkills.size()) * 100.0;
        matchPercentage = Math.round(matchPercentage * 100.0) / 100.0; // Round to 2 decimal places

        return SkillMatchResult.builder()
                .matchedSkills(matched)
                .missingSkills(missing)
                .matchPercentage(matchPercentage)
                .build();
    }
}
