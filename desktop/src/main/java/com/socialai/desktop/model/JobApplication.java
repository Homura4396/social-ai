package com.socialai.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class JobApplication {
    private Long   id;
    private String companyName;
    private String status;      // APPLIED | ASSESSED | INTERVIEWED | OFFER_RECEIVED
    private String appliedDate; // yyyy-MM-dd

    public Long   getId()          { return id; }
    public String getCompanyName() { return companyName; }
    public String getStatus()      { return status; }
    public String getAppliedDate() { return appliedDate; }

    public void setId(Long id)                   { this.id = id; }
    public void setCompanyName(String companyName){ this.companyName = companyName; }
    public void setStatus(String status)         { this.status = status; }
    public void setAppliedDate(String appliedDate){ this.appliedDate = appliedDate; }
}
