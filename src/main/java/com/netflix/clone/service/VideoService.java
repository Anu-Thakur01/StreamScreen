package com.netflix.clone.service;

import com.netflix.clone.dao.VideoRepository;
import com.netflix.clone.dto.response.PageResponse;
import com.netflix.clone.dto.response.VideoResponse;
import com.netflix.clone.entity.Video;
import com.netflix.clone.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VideoService {
    private final VideoRepository videoRepository;

    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    public PageResponse<VideoResponse> getPublishedVideos(Pageable pageable, String category) {
        Page<Video> videos = category == null || category.isBlank()
                ? videoRepository.findByPublishedTrue(pageable)
                : videoRepository.findPublishedByCategoryIgnoreCase(category.trim(), pageable);

        return new PageResponse<>(
                videos.getContent().stream().map(VideoResponse::fromEntity).toList(),
                videos.getTotalElements(),
                videos.getTotalPages(),
                videos.getNumber(),
                videos.getSize()
        );
    }

    public VideoResponse getPublishedVideo(Long id) {
        Video video = videoRepository.findByIdAndPublishedTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Published video not found: " + id));
        return VideoResponse.fromEntity(video);
    }

    public List<String> getPublishedCategories() {
        return videoRepository.findPublishedCategories();
    }
}