package com.socialai.dto;

import com.socialai.entity.Post;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Matches the shape the frontend (Collection.js / PhotoGallery.js) expects:
 * { id, type, url, message, user, createdAt }
 */
@Data
public class PostResponse {

    private String id;
    private String type;
    private String url;
    private String message;
    private String user;          // username string, not the full User object
    private LocalDateTime createdAt;

    public static PostResponse from(Post post) {
        PostResponse dto = new PostResponse();
        dto.setId(post.getId());
        dto.setType(post.getType());
        dto.setUrl(post.getUrl());
        dto.setMessage(post.getMessage());
        dto.setUser(post.getUser().getUsername());
        dto.setCreatedAt(post.getCreatedAt());
        return dto;
    }
}
