package com.socialai.dto;

public class UndoResponse {

    private final JobApplicationResponse application; // null if undo removed a record
    private final boolean hasMore;

    public UndoResponse(JobApplicationResponse application, boolean hasMore) {
        this.application = application;
        this.hasMore = hasMore;
    }

    public JobApplicationResponse getApplication() {
        return application;
    }

    public boolean isHasMore() {
        return hasMore;
    }
}
