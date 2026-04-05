package com.socialai.repository;

import com.socialai.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, String> {

    // Search by username (exact match)
    @Query("SELECT p FROM Post p JOIN p.user u WHERE u.username = :username ORDER BY p.createdAt DESC")
    List<Post> findByUsername(@Param("username") String username);

    // Search by keyword in message (case-insensitive)
    @Query("SELECT p FROM Post p WHERE LOWER(p.message) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY p.createdAt DESC")
    List<Post> findByKeyword(@Param("keyword") String keyword);

    // Get all posts ordered by time
    @Query("SELECT p FROM Post p ORDER BY p.createdAt DESC")
    List<Post> findAllOrderByCreatedAtDesc();
}