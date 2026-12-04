package com.netflix.clone.controller;

import com.netflix.clone.service.VideoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final VideoService videoService;

    public CategoryController(VideoService videoService) {
        this.videoService = videoService;
    }

    @GetMapping
    public List<String> getCategories() {
        return videoService.getPublishedCategories();
    }
}