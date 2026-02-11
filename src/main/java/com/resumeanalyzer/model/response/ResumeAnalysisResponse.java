package com.resumeanalyzer.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeAnalysisResponse {

    private String id;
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
