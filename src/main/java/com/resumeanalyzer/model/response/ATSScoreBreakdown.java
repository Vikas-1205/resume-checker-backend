package com.resumeanalyzer.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ATSScoreBreakdown {

    private double skillRelevanceScore;
    private double sectionCompletenessScore;
    private double keywordDensityScore;
    private double resumeDepthScore;
    private int totalScore;
}
