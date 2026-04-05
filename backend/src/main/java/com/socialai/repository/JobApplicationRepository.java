package com.socialai.repository;

import com.socialai.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    @Query("SELECT a FROM JobApplication a WHERE a.user.username = :username")
    List<JobApplication> findByUsername(@Param("username") String username);
}