package com.resumeanalyzer.service;

import com.resumeanalyzer.model.response.ATSScoreBreakdown;
import com.resumeanalyzer.model.response.SkillMatchResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SuggestionService {

    /**
     * Generate actionable improvement suggestions based on resume analysis.
     * Rules are based on detected gaps in sections, skills, and content.
     */
    public List<String> generateSuggestions(
            List<String> extractedSkills,
            String experience,
            List<String> education,
            List<String> projects,
            ATSScoreBreakdown atsBreakdown,
            SkillMatchResult skillMatchResult,
            String resumeText) {
        List<String> suggestions = new ArrayList<>();

        // Section-based suggestions
        if (extractedSkills == null || extractedSkills.isEmpty()) {
            suggestions.add(
                    "Add a dedicated skills section listing your technical and soft skills. This is critical for ATS systems.");
        } else if (extractedSkills.size() < 5) {
            suggestions.add(
                    "Consider adding more relevant skills. Resumes with 8-12 skills tend to perform better in ATS screening.");
        }

        if (experience == null || experience.equals("Not specified")) {
            suggestions.add(
                    "Include your work experience with clear role titles, company names, and duration. Use action verbs to describe achievements.");
        }

        if (education == null || education.isEmpty()) {
            suggestions.add("Add your educational background including degree, institution, and year of completion.");
        }

        if (projects == null || projects.isEmpty()) {
            suggestions.add(
                    "Consider adding a projects section to showcase practical experience. Include project name, tech stack used, and your role.");
        }

        // ATS score-based suggestions
        if (atsBreakdown != null) {
            if (atsBreakdown.getSkillRelevanceScore() < 20) {
                suggestions.add(
                        "Your skill relevance score is low. Add more industry-relevant technical skills to improve ATS compatibility.");
            }

            if (atsBreakdown.getKeywordDensityScore() < 12) {
                suggestions.add(
                        "Your resume content appears sparse. Add more details about your roles, responsibilities, and achievements.");
            }

            if (atsBreakdown.getResumeDepthScore() < 6) {
                suggestions.add(
                        "Your resume is too brief. Aim for a more comprehensive document that covers your skills, experience, and accomplishments in detail.");
            }

            if (atsBreakdown.getTotalScore() < 40) {
                suggestions.add(
                        "Your overall ATS score is below average. Focus on adding missing sections and using relevant keywords from job descriptions.");
            } else if (atsBreakdown.getTotalScore() < 60) {
                suggestions.add(
                        "Your ATS score is moderate. To improve, ensure all sections are well-populated and use specific, quantifiable achievements.");
            }
        }

        // Skill match-based suggestions
        if (skillMatchResult != null) {
            List<String> missingSkills = skillMatchResult.getMissingSkills();
            if (missingSkills != null && !missingSkills.isEmpty()) {
                if (missingSkills.size() <= 3) {
                    suggestions.add("Consider adding these skills from the job description: "
                            + String.join(", ", missingSkills) + ".");
                } else {
                    List<String> topMissing = missingSkills.subList(0, Math.min(5, missingSkills.size()));
                    suggestions.add("You are missing several skills from the job description. Priority additions: "
                            + String.join(", ", topMissing) + ".");
                }

                if (skillMatchResult.getMatchPercentage() < 30) {
                    suggestions.add(
                            "Your skill match with the job description is very low. Tailor your resume to closely match the required skills.");
                } else if (skillMatchResult.getMatchPercentage() < 60) {
                    suggestions.add(
                            "Your skill match is moderate. Review the job description and add relevant skills you possess but haven't listed.");
                }
            }
        }

        // Content quality suggestions
        if (resumeText != null) {
            if (!resumeText.toLowerCase().contains("achieve") && !resumeText.toLowerCase().contains("accomplish")
                    && !resumeText.toLowerCase().contains("improve") && !resumeText.toLowerCase().contains("increase")
                    && !resumeText.toLowerCase().contains("reduce") && !resumeText.toLowerCase().contains("led")
                    && !resumeText.toLowerCase().contains("manage")) {
                suggestions.add(
                        "Use action verbs and quantifiable achievements (e.g., 'Improved API response time by 40%') to make your resume more impactful.");
            }

            if (!resumeText.contains("@") && !resumeText.toLowerCase().contains("email")
                    && !resumeText.toLowerCase().contains("contact")) {
                suggestions.add("Include your contact information (email, phone) at the top of your resume.");
            }
        }

        // If resume is already great
        if (suggestions.isEmpty()) {
            suggestions.add("Your resume looks comprehensive! Keep it updated with your latest experience and skills.");
        }

        return suggestions;
    }
}
