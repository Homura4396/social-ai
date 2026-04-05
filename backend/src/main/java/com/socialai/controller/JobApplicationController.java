package com.socialai.controller;

import com.socialai.dto.JobApplicationRequest;
import com.socialai.dto.JobApplicationResponse;
import com.socialai.dto.UndoResponse;
import com.socialai.service.JobApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/job-applications")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    public JobApplicationController(JobApplicationService jobApplicationService) {
        this.jobApplicationService = jobApplicationService;
    }

    @GetMapping
    public ResponseEntity<List<JobApplicationResponse>> getAll(
            @RequestParam(defaultValue = "date") String sortBy) {
        return ResponseEntity.ok(jobApplicationService.getAll(sortBy));
    }

    @PostMapping
    public ResponseEntity<JobApplicationResponse> create(@RequestBody JobApplicationRequest request) {
        return ResponseEntity.ok(jobApplicationService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> update(
            @PathVariable Long id,
            @RequestBody JobApplicationRequest request) {
        return ResponseEntity.ok(jobApplicationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        jobApplicationService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/undo")
    public ResponseEntity<?> undo() {
        try {
            UndoResponse response = jobApplicationService.undo();
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
