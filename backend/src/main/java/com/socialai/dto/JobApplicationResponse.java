package com.socialai.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.socialai.entity.JobApplication;
import com.socialai.entity.JobApplicationStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class JobApplicationResponse {
    private Long id;
    private String companyName;
    private JobApplicationStatus status;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate appliedDate;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updatedAt;

    public static JobApplicationResponse from(JobApplication app) {
        JobApplicationResponse res = new JobApplicationResponse();
        res.id = app.getId();
        res.companyName = app.getCompanyName();
        res.status = app.getStatus();
        res.appliedDate = app.getAppliedDate() != null
                ? app.getAppliedDate()
                : app.getCreatedAt().toLocalDate();
        res.createdAt = app.getCreatedAt();
        res.updatedAt = app.getUpdatedAt();
        return res;
    }
}
