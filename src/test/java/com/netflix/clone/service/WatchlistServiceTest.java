package com.netflix.clone.service;

import com.netflix.clone.dao.UserRepository;
import com.netflix.clone.dao.VideoRepository;
import com.netflix.clone.entity.User;
import com.netflix.clone.entity.Video;
import com.netflix.clone.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WatchlistServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private WatchlistService watchlistService;

    @Test
    void addToWatchlistAddsPublishedVideo() {
        User user = new User();
        Video video = new Video();
        video.setId(5L);
        video.setTitle("A published video");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(videoRepository.findByIdAndPublishedTrue(5L)).thenReturn(Optional.of(video));

        watchlistService.addToWatchlist("user@example.com", 5L);

        assertTrue(user.getWatchlist().contains(video));
        verify(userRepository).save(user);
    }

    @Test
    void addingExistingVideoIsIdempotent() {
        User user = new User();
        Video video = new Video();
        video.setId(5L);
        user.addToWatchlist(video);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(videoRepository.findByIdAndPublishedTrue(5L)).thenReturn(Optional.of(video));

        watchlistService.addToWatchlist("user@example.com", 5L);

        verify(userRepository, never()).save(user);
    }

    @Test
    void getWatchlistMarksVideosAsInWatchlist() {
        User user = new User();
        Video video = new Video();
        video.setId(5L);
        video.setTitle("A published video");
        user.addToWatchlist(video);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        var response = watchlistService.getWatchlist("user@example.com");

        assertEquals(1, response.size());
        assertEquals("A published video", response.get(0).getTitle());
        assertTrue(response.get(0).getIsInWatchList());
    }

    @Test
    void addToWatchlistRejectsUnknownVideo() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(new User()));
        when(videoRepository.findByIdAndPublishedTrue(5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> watchlistService.addToWatchlist("user@example.com", 5L));
    }
}