package com.example.vibecoding.service;

import com.example.vibecoding.entity.DevTool;
import com.example.vibecoding.repository.DevToolRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class DevToolService {

    private final DevToolRepository devToolRepository;

    @Autowired
    public DevToolService(DevToolRepository devToolRepository) {
        this.devToolRepository = devToolRepository;
    }

    public List<DevTool> getAllTools() {
        return devToolRepository.findAll().stream()
                .sorted(Comparator.comparing(DevTool::getName))
                .toList();
    }

    public DevTool getToolBySlug(String slug) {
        return devToolRepository.findBySlug(slug)
                .orElseThrow(() -> new NoSuchElementException("도구를 찾을 수 없습니다: " + slug));
    }
}
