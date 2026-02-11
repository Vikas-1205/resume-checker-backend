package com.resumeanalyzer.controller;

import com.resumeanalyzer.model.request.ResumeRequest;
import com.resumeanalyzer.model.response.ResumeAnalysisResponse;
import com.resumeanalyzer.service.ResumeAnalysisService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ResumeController {

    private final ResumeAnalysisService analysisService;

    public ResumeController(ResumeAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /**
     * POST /api/analyze-resume
     * Primary endpoint — Analyze resume text and return structured insights.
     */
    @PostMapping("/analyze-resume")
    public ResponseEntity<ResumeAnalysisResponse> analyzeResume(@Valid @RequestBody ResumeRequest request) {
        ResumeAnalysisResponse response = analysisService.analyzeResume(request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * GET /api/resume/{id}
     * Retrieve a previously stored analysis by ID.
     */
    @GetMapping("/resume/{id}")
    public ResponseEntity<ResumeAnalysisResponse> getAnalysisById(@PathVariable String id) {
        ResumeAnalysisResponse response = analysisService.getAnalysisById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * GET /api/resume/all
     * Retrieve all stored analyses.
     */
    @GetMapping("/resume/all")
    public ResponseEntity<List<ResumeAnalysisResponse>> getAllAnalyses() {
        List<ResumeAnalysisResponse> responses = analysisService.getAllAnalyses();
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }
}
