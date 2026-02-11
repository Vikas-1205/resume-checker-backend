package com.resumeanalyzer.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillMatchResult {

    private List<String> matchedSkills;
    private List<String> missingSkills;
    private double matchPercentage;
}
