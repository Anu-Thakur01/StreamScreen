package com.netflix.clone.service;

import com.netflix.clone.dao.VideoRepository;
import com.netflix.clone.entity.Video;
import com.netflix.clone.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {
    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private VideoService videoService;

    @Test
    void getPublishedVideosMapsPageToResponse() {
        PageRequest pageable = PageRequest.of(0, 20);
        Video video = new Video();
        video.setId(5L);
        video.setTitle("A published video");
        video.setPublished(true);
        video.setCategories(List.of("Drama"));
        when(videoRepository.findByPublishedTrue(pageable))
                .thenReturn(new PageImpl<>(List.of(video), pageable, 1));

        var response = videoService.getPublishedVideos(pageable, null);

        assertEquals(1, response.getTotalElements());
        assertEquals("A published video", response.getContent().get(0).getTitle());
        assertEquals(List.of("Drama"), response.getContent().get(0).getCategories());
    }

    @Test
    void getPublishedVideosFiltersByCategory() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(videoRepository.findPublishedByCategoryIgnoreCase("drama", pageable))
                .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        videoService.getPublishedVideos(pageable, " drama ");

        verify(videoRepository).findPublishedByCategoryIgnoreCase("drama", pageable);
    }

    @Test
    void getPublishedVideoRejectsMissingOrUnpublishedVideo() {
        when(videoRepository.findByIdAndPublishedTrue(9L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> videoService.getPublishedVideo(9L));
    }

    @Test
    void getPublishedCategoriesReturnsRepositoryResults() {
        when(videoRepository.findPublishedCategories()).thenReturn(List.of("Drama", "Sci-Fi"));

        assertEquals(List.of("Drama", "Sci-Fi"), videoService.getPublishedCategories());
    }
}