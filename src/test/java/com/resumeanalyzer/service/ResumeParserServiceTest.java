package com.resumeanalyzer.service;

import com.resumeanalyzer.config.SkillsConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ResumeParserService.
 * Tests skill extraction, experience detection, education parsing, and project
 * extraction.
 */
class ResumeParserServiceTest {

    private ResumeParserService parserService;

    @BeforeEach
    void setUp() {
        SkillsConfig skillsConfig = new SkillsConfig();
        parserService = new ResumeParserService(skillsConfig);
    }

    // ========================
    // Skill Extraction Tests
    // ========================

    @Test
    @DisplayName("Should extract multiple technical skills from resume text")
    void testExtractSkills_MultipleSkills() {
        String text = "I am proficient in Java, Python, and Docker. I have also worked with MongoDB and Spring Boot.";

        List<String> skills = parserService.extractSkills(text);

        assertTrue(skills.contains("Java"), "Should find Java");
        assertTrue(skills.contains("Python"), "Should find Python");
        assertTrue(skills.contains("Docker"), "Should find Docker");
        assertTrue(skills.contains("MongoDB"), "Should find MongoDB");
        assertTrue(skills.contains("Spring Boot"), "Should find Spring Boot");
        assertTrue(skills.size() >= 5, "Should extract at least 5 skills");
    }

    @Test
    @DisplayName("Should return empty list for text with no technical skills")
    void testExtractSkills_NoSkills() {
        String text = "I enjoy hiking and reading books in my free time.";

        List<String> skills = parserService.extractSkills(text);

        assertTrue(skills.isEmpty(), "Should return empty list when no skills found");
    }

    @Test
    @DisplayName("Should handle null and empty input gracefully")
    void testExtractSkills_NullAndEmpty() {
        assertTrue(parserService.extractSkills(null).isEmpty());
        assertTrue(parserService.extractSkills("").isEmpty());
        assertTrue(parserService.extractSkills("   ").isEmpty());
    }

    // ========================
    // Experience Extraction Tests
    // ========================

    @Test
    @DisplayName("Should extract years of experience from various formats")
    void testExtractExperience_VariousFormats() {
        assertEquals("3 years of experience",
                parserService.extractExperience("I have 3 years of experience in backend development"));

        assertNotEquals("Not specified",
                parserService.extractExperience("5+ years experience in Java development"));

        assertNotEquals("Not specified",
                parserService.extractExperience("Experience: 2 years of work"));
    }

    @Test
    @DisplayName("Should return 'Not specified' when no experience mentioned")
    void testExtractExperience_NotFound() {
        assertEquals("Not specified",
                parserService.extractExperience("I am a fresh graduate looking for opportunities"));
    }

    // ========================
    // Education Extraction Tests
    // ========================

    @Test
    @DisplayName("Should extract clean education entries with degree and field")
    void testExtractEducation_CleanExtraction() {
        String text = "Education: B.Tech in Computer Science from XYZ University. Also completed MBA in Finance.";

        List<String> education = parserService.extractEducation(text);

        assertFalse(education.isEmpty(), "Should extract at least one education entry");
        // Should NOT return the entire resume text
        for (String entry : education) {
            assertTrue(entry.length() < 100, "Education entry should be concise, got: " + entry);
        }
    }

    @Test
    @DisplayName("Should handle single-line resume without returning entire text")
    void testExtractEducation_SingleLine() {
        String text = "I am a Java developer with 3 years of experience. Skills: Java, Spring Boot. Education: B.Tech in Computer Science from XYZ University. Projects: E-commerce platform.";

        List<String> education = parserService.extractEducation(text);

        assertFalse(education.isEmpty(), "Should find education information");
        // Critical: should NOT return the entire resume text as education
        for (String entry : education) {
            assertTrue(entry.length() < text.length(),
                    "Education entry should be shorter than entire resume text");
        }
    }

    // ========================
    // Project Extraction Tests
    // ========================

    @Test
    @DisplayName("Should extract complete project descriptions from inline mentions")
    void testExtractProjects_InlineMentions() {
        String text = "Built an E-commerce platform using microservices architecture. Developed a real-time chat application using WebSocket.";

        List<String> projects = parserService.extractProjects(text);

        assertFalse(projects.isEmpty(), "Should extract at least one project");
        // Should NOT have broken fragments like "s: E-commerce..."
        for (String project : projects) {
            assertFalse(project.startsWith("s:"), "Project should not start with 's:' fragment");
            assertTrue(project.length() > 10, "Project description should be meaningful");
        }
    }

    @Test
    @DisplayName("Should extract projects from dedicated Projects section")
    void testExtractProjects_DedicatedSection() {
        String text = "Skills: Java, Python\n\nProjects:\n- E-commerce Platform with payment integration\n- Weather Dashboard using React and OpenAPI\n\nEducation: B.Tech CS";

        List<String> projects = parserService.extractProjects(text);

        assertFalse(projects.isEmpty(), "Should extract projects from section");
        assertTrue(projects.size() >= 1, "Should find at least 1 project");
    }

    @Test
    @DisplayName("Should return empty list when no projects mentioned")
    void testExtractProjects_NoProjects() {
        String text = "I am a manager with 10 years of leadership experience.";

        List<String> projects = parserService.extractProjects(text);

        assertTrue(projects.isEmpty(), "Should return empty list when no projects found");
    }
}
