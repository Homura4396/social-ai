package com.socialai.dto;

import com.socialai.entity.JobApplicationStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class JobApplicationRequest {
    private String companyName;
    private JobApplicationStatus status;
    private LocalDate appliedDate;
}
