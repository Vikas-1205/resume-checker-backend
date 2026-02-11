package com.resumeanalyzer.service;

import com.resumeanalyzer.model.response.ATSScoreBreakdown;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ATSScoringService {

    /**
     * Calculate ATS score (0-100) based on extracted resume data.
     *
     * Scoring weights:
     * - Skill Relevance: 40%
     * - Section Completeness: 30%
     * - Keyword Density: 20%
     * - Resume Depth: 10%
     */
    public ATSScoreBreakdown calculateScore(
            List<String> extractedSkills,
            String experience,
            List<String> education,
            List<String> projects,
            String resumeText) {
        double skillScore = calculateSkillRelevance(extractedSkills);
        double sectionScore = calculateSectionCompleteness(extractedSkills, experience, education, projects);
        double keywordScore = calculateKeywordDensity(resumeText);
        double depthScore = calculateResumeDepth(resumeText);

        int totalScore = (int) Math.round(skillScore + sectionScore + keywordScore + depthScore);
        totalScore = Math.min(100, Math.max(0, totalScore)); // Clamp between 0-100

        return ATSScoreBreakdown.builder()
                .skillRelevanceScore(Math.round(skillScore * 100.0) / 100.0)
                .sectionCompletenessScore(Math.round(sectionScore * 100.0) / 100.0)
                .keywordDensityScore(Math.round(keywordScore * 100.0) / 100.0)
                .resumeDepthScore(Math.round(depthScore * 100.0) / 100.0)
                .totalScore(totalScore)
                .build();
    }

    /**
     * Skill Relevance (40% weight)
     * More skills = higher score, capped at a reasonable threshold.
     */
    private double calculateSkillRelevance(List<String> skills) {
        if (skills == null || skills.isEmpty()) {
            return 0.0;
        }

        // Having 10+ skills earns full marks
        double ratio = Math.min(skills.size() / 10.0, 1.0);
        return ratio * 40.0;
    }

    /**
     * Section Completeness (30% weight)
     * Each major section contributes equally.
     * Sections: Skills, Experience, Education, Projects
     */
    private double calculateSectionCompleteness(
            List<String> skills,
            String experience,
            List<String> education,
            List<String> projects) {
        int sectionsPresent = 0;
        int totalSections = 4;

        if (skills != null && !skills.isEmpty())
            sectionsPresent++;
        if (experience != null && !experience.equals("Not specified"))
            sectionsPresent++;
        if (education != null && !education.isEmpty())
            sectionsPresent++;
        if (projects != null && !projects.isEmpty())
            sectionsPresent++;

        return ((double) sectionsPresent / totalSections) * 30.0;
    }

    /**
     * Keyword Density (20% weight)
     * Based on word count — too few words indicates sparse content,
     * optimal range is rewarded, excessive repetition is not penalized
     * but provides diminishing returns.
     */
    private double calculateKeywordDensity(String resumeText) {
        if (resumeText == null || resumeText.isBlank()) {
            return 0.0;
        }

        String[] words = resumeText.trim().split("\\s+");
        int wordCount = words.length;

        if (wordCount < 20) {
            return 4.0; // Very sparse
        } else if (wordCount < 50) {
            return 8.0; // Sparse
        } else if (wordCount < 100) {
            return 12.0; // Below average
        } else if (wordCount < 200) {
            return 16.0; // Good
        } else {
            return 20.0; // Excellent density
        }
    }

    /**
     * Resume Depth (10% weight)
     * Based on character length — longer, more detailed resumes score higher.
     */
    private double calculateResumeDepth(String resumeText) {
        if (resumeText == null || resumeText.isBlank()) {
            return 0.0;
        }

        int charCount = resumeText.length();

        if (charCount < 100) {
            return 2.0;
        } else if (charCount < 300) {
            return 4.0;
        } else if (charCount < 500) {
            return 6.0;
        } else if (charCount < 1000) {
            return 8.0;
        } else {
            return 10.0;
        }
    }
}
