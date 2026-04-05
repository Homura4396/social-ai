package com.socialai.desktop;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.socialai.desktop.model.JobApplication;
import com.socialai.desktop.model.Post;
import com.socialai.desktop.model.UndoResponse;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ApiClient {

    private static final ApiClient INSTANCE = new ApiClient();
    public  static final String    BASE_URL  = "http://localhost:8080";
    private static final String    BOUNDARY  = "----SocialAIBoundary12345";

    private final HttpClient   http   = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);

    private ApiClient() {}
    public static ApiClient getInstance() { return INSTANCE; }

    // ── Auth ──────────────────────────────────────────────────────────────────

    public CompletableFuture<String> login(String username, String password) {
        String body = json(Map.of("username", username, "password", password));
        HttpRequest req = post("/signin", body, null);
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return r.body().trim().replace("\"", ""); });
    }

    public CompletableFuture<Void> register(String username, String password) {
        String body = json(Map.of("username", username, "password", password));
        HttpRequest req = post("/signup", body, null);
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return null; });
    }

    // ── Posts ─────────────────────────────────────────────────────────────────

    public CompletableFuture<List<Post>> searchPosts(String user, String keywords) {
        String path = "/search";
        if (user != null && !user.isBlank())         path += "?user=" + user;
        else if (keywords != null && !keywords.isBlank()) path += "?keywords=" + keywords;

        HttpRequest req = get(path);
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return parse(r.body(), new TypeReference<List<Post>>() {}); });
    }

    public CompletableFuture<Void> deletePost(String postId) {
        HttpRequest req = delete("/post/" + postId);
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return null; });
    }

    public CompletableFuture<Post> uploadPost(String message, byte[] fileBytes,
                                              String fileName, String contentType) {
        byte[] body = buildMultipart(message, fileBytes, fileName, contentType);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/upload"))
                .header("Authorization", "Bearer " + AppState.getInstance().getToken())
                .header("Content-Type", "multipart/form-data; boundary=" + BOUNDARY)
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return parse(r.body(), new TypeReference<Post>() {}); });
    }

    // ── Job Applications ──────────────────────────────────────────────────────

    public CompletableFuture<List<JobApplication>> getJobApplications(String sortBy) {
        HttpRequest req = get("/job-applications?sortBy=" + sortBy);
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return parse(r.body(), new TypeReference<List<JobApplication>>() {}); });
    }

    public CompletableFuture<JobApplication> createJobApplication(
            String companyName, String status, String appliedDate) {
        String body = json(Map.of("companyName", companyName, "status", status, "appliedDate", appliedDate));
        HttpRequest req = post("/job-applications", body, AppState.getInstance().getToken());
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return parse(r.body(), new TypeReference<JobApplication>() {}); });
    }

    public CompletableFuture<JobApplication> updateJobApplication(
            long id, String companyName, String status, String appliedDate) {
        String body = json(Map.of("companyName", companyName, "status", status, "appliedDate", appliedDate));
        HttpRequest req = put("/job-applications/" + id, body);
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return parse(r.body(), new TypeReference<JobApplication>() {}); });
    }

    public CompletableFuture<Void> deleteJobApplication(long id) {
        HttpRequest req = delete("/job-applications/" + id);
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return null; });
    }

    public CompletableFuture<UndoResponse> undoJobApplication() {
        String body = "{}";
        HttpRequest req = post("/job-applications/undo", body, AppState.getInstance().getToken());
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(r -> { checkStatus(r); return parse(r.body(), new TypeReference<UndoResponse>() {}); });
    }

    // ── Image Generation ──────────────────────────────────────────────────────

    public CompletableFuture<byte[]> generateImage(String prompt) {
        String body = json(Map.of("inputs", prompt));
        HttpRequest req = post("/generate-image", body, AppState.getInstance().getToken());
        return http.sendAsync(req, HttpResponse.BodyHandlers.ofByteArray())
                .thenApply(r -> {
                    if (r.statusCode() >= 400) throw new RuntimeException("Generate image failed: " + r.statusCode());
                    return r.body();
                });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private HttpRequest get(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + AppState.getInstance().getToken())
                .GET().build();
    }

    private HttpRequest post(String path, String jsonBody, String token) {
        String tok = (token != null) ? token : AppState.getInstance().getToken();
        return HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + tok)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
    }

    private HttpRequest put(String path, String jsonBody) {
        return HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + AppState.getInstance().getToken())
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
    }

    private HttpRequest delete(String path) {
        return HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + path))
                .header("Authorization", "Bearer " + AppState.getInstance().getToken())
                .DELETE().build();
    }

    private void checkStatus(HttpResponse<?> r) {
        if (r.statusCode() >= 400)
            throw new RuntimeException("HTTP " + r.statusCode() + ": " + r.body());
    }

    private <T> T parse(String json, TypeReference<T> type) {
        try { return mapper.readValue(json, type); }
        catch (Exception e) { throw new RuntimeException("Parse error: " + e.getMessage(), e); }
    }

    private String json(Object obj) {
        try { return mapper.writeValueAsString(obj); }
        catch (Exception e) { throw new RuntimeException(e); }
    }

    private byte[] buildMultipart(String message, byte[] fileBytes,
                                  String fileName, String contentType) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            String crlf = "\r\n";
            // message part
            out.write(("--" + BOUNDARY + crlf).getBytes());
            out.write(("Content-Disposition: form-data; name=\"message\"" + crlf + crlf).getBytes());
            out.write(message.getBytes());
            out.write(crlf.getBytes());
            // file part
            out.write(("--" + BOUNDARY + crlf).getBytes());
            out.write(("Content-Disposition: form-data; name=\"media_file\"; filename=\"" + fileName + "\"" + crlf).getBytes());
            out.write(("Content-Type: " + contentType + crlf + crlf).getBytes());
            out.write(fileBytes);
            out.write(crlf.getBytes());
            // end
            out.write(("--" + BOUNDARY + "--" + crlf).getBytes());
            return out.toByteArray();
        } catch (IOException e) { throw new RuntimeException(e); }
    }
}
