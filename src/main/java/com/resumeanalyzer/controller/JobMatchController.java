package com.resumeanalyzer.controller;

import com.resumeanalyzer.model.request.JobMatchRequest;
import com.resumeanalyzer.model.response.JobMatchResponse;
import com.resumeanalyzer.service.JobMatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class JobMatchController {

    private final JobMatchService jobMatchService;

    public JobMatchController(JobMatchService jobMatchService) {
        this.jobMatchService = jobMatchService;
    }

    /**
     * POST /api/compare-job-description
     * Compare resume skills with a job description.
     * Returns matched/missing skills, match percentage, and suggestions.
     */
    @PostMapping("/compare-job-description")
    public ResponseEntity<JobMatchResponse> compareJobDescription(
            @Valid @RequestBody JobMatchRequest request) {
        JobMatchResponse response = jobMatchService.compareWithJobDescription(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
