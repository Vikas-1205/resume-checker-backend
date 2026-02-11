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
public class JobMatchResponse {

    private String id;
    private String resumeId;

    private List<String> resumeSkills;
    private List<String> jobSkills;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private double matchPercentage;

    private List<String> suggestions;
    private LocalDateTime createdAt;
}
