package com.socialai.service;

import com.socialai.dto.JobApplicationRequest;
import com.socialai.dto.JobApplicationResponse;
import com.socialai.dto.UndoResponse;
import com.socialai.entity.JobApplication;
import com.socialai.entity.JobApplicationStatus;
import com.socialai.entity.User;
import com.socialai.repository.JobApplicationRepository;
import com.socialai.repository.UserRepository;
import com.socialai.util.*;
import com.socialai.util.Stack;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final IHashTable<Long, IStack<UndoAction>> undoStacks = new HashTable<>();

    public JobApplicationService(JobApplicationRepository jobApplicationRepository,
                                 UserRepository userRepository) {
        this.jobApplicationRepository = jobApplicationRepository;
        this.userRepository = userRepository;
    }

    public List<JobApplicationResponse> getAll(String sortBy) {
        String username = getCurrentUsername();
        List<JobApplication> apps = jobApplicationRepository.findByUsername(username);

        // Reversed comparator so that MinHeap extracts the "greatest" first
        // (latest date first, or most advanced status first)
        Comparator<JobApplication> comparator = "status".equals(sortBy)
                ? Comparator.comparingInt((JobApplication a) -> statusOrder(a.getStatus())).reversed()
                : Comparator.comparing(
                        (JobApplication a) -> a.getAppliedDate() != null
                                ? a.getAppliedDate()
                                : a.getCreatedAt().toLocalDate()
                  ).reversed();

        IMinHeap<JobApplication> heap = new MinHeap<>(comparator);
        for (JobApplication app : apps) {
            heap.insert(app);
        }

        List<JobApplicationResponse> result = new ArrayList<>();
        while (!heap.isEmpty()) {
            result.add(JobApplicationResponse.from(heap.extractMin()));
        }
        return result;
    }

    public JobApplicationResponse create(JobApplicationRequest request) {
        User user = getCurrentUser();

        JobApplication app = new JobApplication();
        app.setCompanyName(request.getCompanyName());
        app.setStatus(request.getStatus());
        app.setAppliedDate(request.getAppliedDate() != null ? request.getAppliedDate() : LocalDate.now());
        app.setUser(user);

        JobApplication saved = jobApplicationRepository.save(app);
        pushUndo(user.getId(), UndoAction.ofCreate(saved.getId()));
        return JobApplicationResponse.from(saved);
    }

    public JobApplicationResponse update(Long id, JobApplicationRequest request) {
        User user = getCurrentUser();
        JobApplication app = jobApplicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job application not found: " + id));

        if (!app.getUser().getUsername().equals(user.getUsername())) {
            throw new SecurityException("Not authorized to update this job application.");
        }

        pushUndo(user.getId(), UndoAction.ofUpdate(
                app.getId(), app.getCompanyName(), app.getStatus(), app.getAppliedDate()));

        if (request.getCompanyName() != null) app.setCompanyName(request.getCompanyName());
        if (request.getStatus() != null)      app.setStatus(request.getStatus());
        if (request.getAppliedDate() != null) app.setAppliedDate(request.getAppliedDate());
        app.setUpdatedAt(LocalDateTime.now());

        return JobApplicationResponse.from(jobApplicationRepository.save(app));
    }

    public void delete(Long id) {
        User user = getCurrentUser();
        JobApplication app = jobApplicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Job application not found: " + id));

        if (!app.getUser().getUsername().equals(user.getUsername())) {
            throw new SecurityException("Not authorized to delete this job application.");
        }

        pushUndo(user.getId(), UndoAction.ofDelete(
                app.getId(), app.getCompanyName(), app.getStatus(), app.getAppliedDate(), user.getId()));
        jobApplicationRepository.delete(app);
    }

    public UndoResponse undo() {
        User user = getCurrentUser();
        IStack<UndoAction> stack = undoStacks.get(user.getId());
        if (stack == null || stack.isEmpty()) {
            throw new IllegalStateException("Nothing to undo");
        }

        UndoAction action = stack.pop();
        boolean hasMore = !stack.isEmpty();

        switch (action.type) {
            case CREATE: {
                jobApplicationRepository.deleteById(action.applicationId);
                return new UndoResponse(null, hasMore);
            }
            case UPDATE: {
                JobApplication app = jobApplicationRepository.findById(action.applicationId)
                        .orElseThrow(() -> new IllegalStateException("Record no longer exists"));
                app.setCompanyName(action.companyName);
                app.setStatus(action.status);
                app.setAppliedDate(action.appliedDate);
                app.setUpdatedAt(LocalDateTime.now());
                return new UndoResponse(JobApplicationResponse.from(jobApplicationRepository.save(app)), hasMore);
            }
            case DELETE: {
                User owner = userRepository.findById(action.userId)
                        .orElseThrow(() -> new IllegalStateException("User not found"));
                JobApplication newApp = new JobApplication();
                newApp.setCompanyName(action.companyName);
                newApp.setStatus(action.status);
                newApp.setAppliedDate(action.appliedDate);
                newApp.setUser(owner);
                return new UndoResponse(JobApplicationResponse.from(jobApplicationRepository.save(newApp)), hasMore);
            }
            default:
                return new UndoResponse(null, false);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static int statusOrder(JobApplicationStatus status) {
        switch (status) {
            case OFFER_RECEIVED: return 4;
            case INTERVIEWED:    return 3;
            case ASSESSED:       return 2;
            case APPLIED:        return 1;
            default:             return 0;
        }
    }

    private void pushUndo(Long userId, UndoAction action) {
        IStack<UndoAction> stack = undoStacks.get(userId);
        if (stack == null) {
            stack = new Stack<>();
            undoStacks.put(userId, stack);
        }
        stack.push(action);
    }

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private User getCurrentUser() {
        String username = getCurrentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found: " + username));
    }

    // ── Inner class: UndoAction ───────────────────────────────────────────────

    private static class UndoAction {
        enum Type { CREATE, UPDATE, DELETE }

        final Type type;
        final Long applicationId;
        final String companyName;
        final JobApplicationStatus status;
        final LocalDate appliedDate;
        final Long userId;

        private UndoAction(Type type, Long applicationId, String companyName,
                           JobApplicationStatus status, LocalDate appliedDate, Long userId) {
            this.type = type;
            this.applicationId = applicationId;
            this.companyName = companyName;
            this.status = status;
            this.appliedDate = appliedDate;
            this.userId = userId;
        }

        static UndoAction ofCreate(Long applicationId) {
            return new UndoAction(Type.CREATE, applicationId, null, null, null, null);
        }

        static UndoAction ofUpdate(Long applicationId, String oldName,
                                   JobApplicationStatus oldStatus, LocalDate oldDate) {
            return new UndoAction(Type.UPDATE, applicationId, oldName, oldStatus, oldDate, null);
        }

        static UndoAction ofDelete(Long applicationId, String name,
                                   JobApplicationStatus status, LocalDate date, Long userId) {
            return new UndoAction(Type.DELETE, applicationId, name, status, date, userId);
        }
    }
}
