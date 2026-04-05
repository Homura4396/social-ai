package com.socialai.service;

import com.socialai.dto.PostResponse;
import com.socialai.entity.Post;
import com.socialai.entity.User;
import com.socialai.repository.PostRepository;
import com.socialai.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public PostService(PostRepository postRepository,
                       UserRepository userRepository,
                       FileStorageService fileStorageService) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    // ── Upload ─────────────────────────────────────────────────────────────────

    public PostResponse upload(String message, MultipartFile mediaFile) throws IOException {
        String username = getCurrentUsername();
        User user = getUserByUsername(username);

        // Determine type from MIME type (image/* or video/*)
        String contentType = mediaFile.getContentType() != null ? mediaFile.getContentType() : "";
        String type;
        if (contentType.startsWith("image")) {
            type = "image";
        } else if (contentType.startsWith("video")) {
            type = "video";
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + contentType);
        }

        String fileUrl = fileStorageService.store(mediaFile);

        Post post = new Post();
        post.setType(type);
        post.setUrl(fileUrl);
        post.setMessage(message);
        post.setUser(user);

        return PostResponse.from(postRepository.save(post));
    }

    // ── Search ─────────────────────────────────────────────────────────────────

    /**
     * Called by GET /search
     * - no params        → all posts
     * - ?user=xxx        → posts by that user
     * - ?keywords=xxx    → posts whose message contains the keyword
     */
    public List<PostResponse> search(String user, String keywords) {
        List<Post> posts;

        if (user != null && !user.isBlank()) {
            posts = postRepository.findByUsername(user);
        } else if (keywords != null && !keywords.isBlank()) {
            posts = postRepository.findByKeyword(keywords);
        } else {
            posts = postRepository.findAllOrderByCreatedAtDesc();
        }

        return posts.stream()
                .map(PostResponse::from)
                .collect(Collectors.toList());
    }

    // ── Delete ─────────────────────────────────────────────────────────────────

    public void delete(String postId) throws IOException {
        String username = getCurrentUsername();
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + postId));

        // Only the owner can delete
        if (!post.getUser().getUsername().equals(username)) {
            throw new SecurityException("Not authorized to delete this post.");
        }

        fileStorageService.delete(post.getUrl());
        postRepository.delete(post);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("User not found: " + username));
    }
}