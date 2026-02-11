package com.resumeanalyzer.service;

import com.resumeanalyzer.model.response.ATSScoreBreakdown;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ATSScoringService.
 * Tests the weighted scoring algorithm and edge cases.
 */
class ATSScoringServiceTest {

    private ATSScoringService scoringService;

    @BeforeEach
    void setUp() {
        scoringService = new ATSScoringService();
    }

    @Test
    @DisplayName("Strong resume should score above 70")
    void testStrongResume() {
        List<String> skills = Arrays.asList("Java", "Spring Boot", "MongoDB", "Docker", "Git",
                "REST API", "Python", "MySQL", "Microservices", "Kubernetes");
        String experience = "3 years of experience";
        List<String> education = List.of("B.Tech in Computer Science");
        List<String> projects = List.of("E-commerce Platform", "Chat Application");
        String resumeText = "A".repeat(500); // 500 char resume

        ATSScoreBreakdown score = scoringService.calculateScore(skills, experience, education, projects, resumeText);

        assertTrue(score.getTotalScore() >= 70,
                "Strong resume should score >= 70, got: " + score.getTotalScore());
        assertTrue(score.getSkillRelevanceScore() > 0, "Skill relevance should be positive");
        assertTrue(score.getSectionCompletenessScore() > 0, "Section completeness should be positive");
    }

    @Test
    @DisplayName("Weak resume should score below 50")
    void testWeakResume() {
        List<String> skills = Collections.emptyList();
        String experience = "Not specified";
        List<String> education = Collections.emptyList();
        List<String> projects = Collections.emptyList();
        String resumeText = "Short resume";

        ATSScoreBreakdown score = scoringService.calculateScore(skills, experience, education, projects, resumeText);

        assertTrue(score.getTotalScore() < 50,
                "Weak resume should score < 50, got: " + score.getTotalScore());
    }

    @Test
    @DisplayName("Score should be between 0 and 100")
    void testScoreBounds() {
        List<String> skills = Arrays.asList("Java", "Python");
        String experience = "2 years";
        List<String> education = List.of("B.Tech");
        List<String> projects = List.of("Project A");
        String resumeText = "Some resume content with relevant details";

        ATSScoreBreakdown score = scoringService.calculateScore(skills, experience, education, projects, resumeText);

        assertTrue(score.getTotalScore() >= 0, "Score should be >= 0");
        assertTrue(score.getTotalScore() <= 100, "Score should be <= 100");
    }

    @Test
    @DisplayName("Total score should equal sum of all component scores")
    void testScoreComponentsAddUp() {
        List<String> skills = Arrays.asList("Java", "Spring Boot", "Docker");
        String experience = "5 years of experience";
        List<String> education = List.of("M.Tech in CS");
        List<String> projects = List.of("Platform X");
        String resumeText = "A".repeat(300);

        ATSScoreBreakdown score = scoringService.calculateScore(skills, experience, education, projects, resumeText);

        int expectedTotal = (int) (score.getSkillRelevanceScore()
                + score.getSectionCompletenessScore()
                + score.getKeywordDensityScore()
                + score.getResumeDepthScore());

        assertEquals(expectedTotal, score.getTotalScore(),
                "Total score should be sum of components");
    }
}
