package com.resumeanalyzer.model.entity;

import com.resumeanalyzer.model.response.ATSScoreBreakdown;
import com.resumeanalyzer.model.response.SkillMatchResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "resume_analyses")
public class ResumeAnalysis {

    @Id
    private String id;

    private String resumeText;
    private String jobDescription;

    private List<String> extractedSkills;
    private String experience;
    private List<String> education;
    private List<String> projects;

    private int atsScore;
    private ATSScoreBreakdown atsBreakdown;

    private SkillMatchResult skillMatchResult;

    private List<String> suggestions;

    private LocalDateTime analyzedAt;
}
