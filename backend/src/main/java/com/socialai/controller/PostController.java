package com.socialai.controller;

import com.socialai.dto.PostResponse;
import com.socialai.service.PostService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * POST /upload
     * Multipart form: message (text) + media_file (file)
     * Header: Authorization: Bearer <token>
     * Returns: created PostResponse (200)
     */
    @PostMapping("/upload")
    public ResponseEntity<PostResponse> upload(
            @RequestParam("message") String message,
            @RequestParam("media_file") MultipartFile mediaFile) throws IOException {

        PostResponse response = postService.upload(message, mediaFile);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /search                        → all posts
     * GET /search?user=alice             → posts by user
     * GET /search?keywords=sunset        → posts by keyword
     * Header: Authorization: Bearer <token>
     */
    @GetMapping("/search")
    public ResponseEntity<List<PostResponse>> search(
            @RequestParam(required = false) String user,
            @RequestParam(required = false) String keywords) {

        List<PostResponse> posts = postService.search(user, keywords);
        return ResponseEntity.ok(posts);
    }

    /**
     * DELETE /post/{postId}
     * Header: Authorization: Bearer <token>
     * Returns: 200 OK on success
     */
    @DeleteMapping("/post/{postId}")
    public ResponseEntity<Void> delete(@PathVariable String postId) throws IOException {
        postService.delete(postId);
        return ResponseEntity.ok().build();
    }
}
