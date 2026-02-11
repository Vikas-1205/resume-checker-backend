package com.resumeanalyzer.service;

import com.resumeanalyzer.config.SkillsConfig;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ResumeParserService {

    private final SkillsConfig skillsConfig;

    public ResumeParserService(SkillsConfig skillsConfig) {
        this.skillsConfig = skillsConfig;
    }

    /**
     * Extract skills from text using keyword-based case-insensitive matching.
     * Uses word boundary detection to avoid partial matches.
     */
    public List<String> extractSkills(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }

        String lowerText = text.toLowerCase();

        return skillsConfig.getTechnicalSkills().stream()
                .filter(skill -> {
                    // Escape special regex characters in skill names
                    String escapedSkill = Pattern.quote(skill);
                    Pattern pattern = Pattern.compile("\\b" + escapedSkill + "\\b", Pattern.CASE_INSENSITIVE);
                    return pattern.matcher(lowerText).find();
                })
                .map(this::capitalizeSkill)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Extract experience using regex pattern matching.
     * Looks for patterns like "3 years experience", "5+ yrs exp", etc.
     */
    public String extractExperience(String text) {
        if (text == null || text.isBlank()) {
            return "Not specified";
        }

        // Pattern: number followed by years/yrs and optionally experience/exp
        List<Pattern> patterns = List.of(
                Pattern.compile("(\\d+)\\+?\\s*(years?|yrs?)\\s*(of)?\\s*(experience|exp|work)",
                        Pattern.CASE_INSENSITIVE),
                Pattern.compile("(experience|exp)\\s*:?\\s*(\\d+)\\+?\\s*(years?|yrs?)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("(\\d+)\\+?\\s*(years?|yrs?)\\s*(in|of|as)", Pattern.CASE_INSENSITIVE),
                Pattern.compile("(\\d+)\\+?\\s*(years?|yrs?)\\s*(software|development|programming|engineering)",
                        Pattern.CASE_INSENSITIVE));

        for (Pattern pattern : patterns) {
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                return matcher.group().trim();
            }
        }

        // Check for experience section with content
        Pattern sectionPattern = Pattern.compile(
                "(?:experience|work\\s*history|employment)\\s*:?\\s*\\n(.+?)(?:\\n\\n|$)",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher sectionMatcher = sectionPattern.matcher(text);
        if (sectionMatcher.find()) {
            String content = sectionMatcher.group(1).trim();
            if (!content.isEmpty()) {
                // Truncate if too long
                return content.length() > 200 ? content.substring(0, 200) + "..." : content;
            }
        }

        return "Not specified";
    }

    /**
     * Extract education using keyword detection and contextual extraction.
     * Returns clean, concise education entries rather than raw lines.
     */
    public List<String> extractEducation(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }

        List<String> found = new ArrayList<>();

        // Step 1: Extract "B.Tech in Computer Science" style entries
        // Degree keyword must be followed by 'in/of' and then a field starting with
        // uppercase
        Pattern degreeFieldPattern = Pattern.compile(
                "(B\\.?\\s?Tech|BTech|B\\.?E|B\\.?Sc|BSc|BCA|BBA|M\\.?Tech|MTech|M\\.?E|M\\.?Sc|MSc|MCA|MBA|Ph\\.?D|Doctorate|Bachelor'?s?|Master'?s?|Diploma)"
                        + "\\s+(?:in|of)\\s+"
                        + "([A-Z][A-Za-z\\s&]+?)(?:\\s+(?:from|at)\\s|\\.|,|;|\\n|$)",
                Pattern.CASE_INSENSITIVE);

        Matcher matcher = degreeFieldPattern.matcher(text);
        while (matcher.find()) {
            String degree = matcher.group(1).trim();
            String field = matcher.group(2).trim();
            // Field must be meaningful (at least 5 chars, e.g. "CS" is too short but
            // "Computer Science" is good)
            if (field.length() >= 5 && field.length() <= 60) {
                String entry = degree + " in " + field;
                if (!found.contains(entry)) {
                    found.add(entry);
                }
            }
        }

        // Step 2: Extract standalone degree mentions if no full pattern found
        if (found.isEmpty()) {
            List<String> degreeKeywords = List.of(
                    "B.Tech", "BTech", "B.E", "B.Sc", "BSc", "BCA", "BBA",
                    "M.Tech", "MTech", "M.E", "M.Sc", "MSc", "MCA", "MBA",
                    "Ph.D", "PhD", "Doctorate",
                    "Bachelor", "Master", "Diploma");

            for (String keyword : degreeKeywords) {
                Pattern pattern = Pattern.compile("\\b" + Pattern.quote(keyword) + "\\b", Pattern.CASE_INSENSITIVE);
                if (pattern.matcher(text).find() && !found.contains(keyword)) {
                    found.add(keyword);
                }
            }
        }

        // Step 3: Extract university/institution names
        Pattern uniPattern = Pattern.compile(
                "(?:from|at)\\s+([A-Z][\\w\\s]+(?:University|Institute|College|School))",
                Pattern.CASE_INSENSITIVE);
        Matcher uniMatcher = uniPattern.matcher(text);
        while (uniMatcher.find()) {
            String uni = uniMatcher.group(1).trim();
            if (uni.length() > 5 && !found.contains(uni)) {
                found.add(uni);
            }
        }

        return found.stream().distinct().collect(Collectors.toList());
    }

    /**
     * Extract project information from the resume text.
     * Looks for project section headers and extracts entries.
     * Falls back to sentence-level extraction for inline mentions.
     */
    public List<String> extractProjects(String text) {
        if (text == null || text.isBlank()) {
            return new ArrayList<>();
        }

        List<String> projects = new ArrayList<>();

        // Strategy 1: Find a dedicated "Projects" section
        Pattern sectionPattern = Pattern.compile(
                "(?:projects?|personal\\s*projects?|academic\\s*projects?)\\s*:?\\s*\\n(.*?)(?=\\n\\s*(?:experience|education|skills|certification|achievement|award|hobby|interest|reference|$))",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

        Matcher matcher = sectionPattern.matcher(text);
        if (matcher.find()) {
            String projectSection = matcher.group(1);
            String[] lines = projectSection.split("\\n");
            for (String line : lines) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && trimmed.length() > 5) {
                    trimmed = trimmed.replaceAll("^[\\-•*\\d.]+\\s*", "");
                    if (!trimmed.isEmpty()) {
                        projects.add(trimmed);
                    }
                }
            }
        }

        // Strategy 2: Extract project names from inline mentions
        if (projects.isEmpty()) {
            // Match patterns like "Built an E-commerce platform using microservices"
            List<Pattern> inlinePatterns = List.of(
                    // "Built/Developed/Created X using Y"
                    Pattern.compile(
                            "(?:Built|Developed|Created|Implemented|Designed)\\s+(?:a|an|the)?\\s*(.+?)(?:\\.|;|\\n|$)",
                            Pattern.CASE_INSENSITIVE),
                    // "Projects: X, Y" or "Project: X"
                    Pattern.compile(
                            "Projects?\\s*:?\\s*(.+?)(?:\\.|;|\\n|$)",
                            Pattern.CASE_INSENSITIVE));

            for (Pattern pattern : inlinePatterns) {
                Matcher inlineMatcher = pattern.matcher(text);
                while (inlineMatcher.find() && projects.size() < 5) {
                    String project = inlineMatcher.group(1).trim();
                    // Filter: must be reasonable length and not contain section headers
                    if (project.length() > 5 && project.length() < 200
                            && !project.toLowerCase().matches(".*\\b(experience|education|skills|summary)\\b.*")) {
                        projects.add(project);
                    }
                }
            }
        }

        return projects.stream().distinct().collect(Collectors.toList());
    }

    /**
     * Capitalize skill names for consistent formatting.
     */
    private String capitalizeSkill(String skill) {
        if (skill == null || skill.isEmpty())
            return skill;

        // Keep acronyms uppercase
        if (skill.length() <= 4 && skill.equals(skill.toUpperCase())) {
            return skill.toUpperCase();
        }

        // Special cases for well-known tech names
        switch (skill.toLowerCase()) {
            case "javascript":
                return "JavaScript";
            case "typescript":
                return "TypeScript";
            case "mongodb":
                return "MongoDB";
            case "mysql":
                return "MySQL";
            case "postgresql":
                return "PostgreSQL";
            case "graphql":
                return "GraphQL";
            case "nodejs":
            case "node.js":
                return "Node.js";
            case "reactjs":
            case "react.js":
            case "react":
                return "React";
            case "angularjs":
            case "angular":
                return "Angular";
            case "vuejs":
            case "vue.js":
            case "vue":
                return "Vue.js";
            case "expressjs":
            case "express.js":
            case "express":
                return "Express.js";
            case "next.js":
            case "nextjs":
                return "Next.js";
            case "spring boot":
            case "springboot":
                return "Spring Boot";
            case "docker":
                return "Docker";
            case "kubernetes":
            case "k8s":
                return "Kubernetes";
            case "aws":
                return "AWS";
            case "gcp":
                return "GCP";
            case "azure":
                return "Azure";
            case "github":
                return "GitHub";
            case "gitlab":
                return "GitLab";
            case "ci/cd":
                return "CI/CD";
            case "rest api":
            case "restful":
            case "rest":
                return "REST API";
            case "html":
                return "HTML";
            case "css":
                return "CSS";
            case "sql":
                return "SQL";
            case "nosql":
                return "NoSQL";
            case "jwt":
                return "JWT";
            case "oauth":
                return "OAuth";
            default:
                // Title case
                String[] words = skill.split("\\s+");
                StringBuilder sb = new StringBuilder();
                for (String word : words) {
                    if (sb.length() > 0)
                        sb.append(" ");
                    sb.append(Character.toUpperCase(word.charAt(0)));
                    if (word.length() > 1)
                        sb.append(word.substring(1));
                }
                return sb.toString();
        }
    }
}
