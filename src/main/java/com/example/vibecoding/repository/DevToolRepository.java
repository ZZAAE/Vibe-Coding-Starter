package com.example.vibecoding.repository;

import com.example.vibecoding.entity.DevTool;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DevToolRepository extends JpaRepository<DevTool, Long> {

    Optional<DevTool> findBySlug(String slug);
}
