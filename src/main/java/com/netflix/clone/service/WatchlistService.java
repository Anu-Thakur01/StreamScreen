package com.netflix.clone.service;

import com.netflix.clone.dao.UserRepository;
import com.netflix.clone.dao.VideoRepository;
import com.netflix.clone.dto.response.VideoResponse;
import com.netflix.clone.entity.User;
import com.netflix.clone.entity.Video;
import com.netflix.clone.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WatchlistService {
    private final UserRepository userRepository;
    private final VideoRepository videoRepository;

    public WatchlistService(UserRepository userRepository, VideoRepository videoRepository) {
        this.userRepository = userRepository;
        this.videoRepository = videoRepository;
    }

    @Transactional(readOnly = true)
    public List<VideoResponse> getWatchlist(String email) {
        return findUser(email).getWatchlist().stream()
                .sorted((first, second) -> first.getId().compareTo(second.getId()))
                .map(video -> {
                    video.setIsInWatchlist(true);
                    return VideoResponse.fromEntity(video);
                })
                .toList();
    }

    @Transactional
    public void addToWatchlist(String email, Long videoId) {
        User user = findUser(email);
        Video video = videoRepository.findByIdAndPublishedTrue(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Published video not found: " + videoId));

        if (user.getWatchlist().add(video)) {
            userRepository.save(user);
        }
    }

    @Transactional
    public void removeFromWatchlist(String email, Long videoId) {
        User user = findUser(email);
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found: " + videoId));

        if (user.getWatchlist().remove(video)) {
            userRepository.save(user);
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}