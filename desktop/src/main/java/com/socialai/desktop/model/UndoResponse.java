package com.socialai.desktop.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UndoResponse {
    private JobApplication application; // null if undo deleted a record
    private boolean hasMore;

    public JobApplication getApplication() { return application; }
    public boolean isHasMore()             { return hasMore; }

    public void setApplication(JobApplication application) { this.application = application; }
    public void setHasMore(boolean hasMore)                { this.hasMore = hasMore; }
}
