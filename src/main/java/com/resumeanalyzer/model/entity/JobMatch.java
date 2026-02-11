package com.resumeanalyzer.model.entity;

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
@Document(collection = "job_matches")
public class JobMatch {

    @Id
    private String id;

    private String resumeId;
    private String resumeText;
    private String jobDescription;

    private List<String> resumeSkills;
    private List<String> jobSkills;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private double matchPercentage;

    private List<String> suggestions;
    private LocalDateTime createdAt;
}
