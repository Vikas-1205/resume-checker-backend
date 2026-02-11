package com.resumeanalyzer.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobMatchRequest {

    @NotBlank(message = "Resume text must not be empty")
    private String resumeText;

    @NotBlank(message = "Job description must not be empty")
    private String jobDescription;
}
