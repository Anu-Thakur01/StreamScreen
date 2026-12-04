package com.netflix.clone.controller;

import com.netflix.clone.dto.response.VideoResponse;
import com.netflix.clone.service.WatchlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {
    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    @GetMapping
    public List<VideoResponse> getWatchlist(Principal principal) {
        return watchlistService.getWatchlist(principal.getName());
    }

    @PutMapping("/{videoId}")
    public ResponseEntity<Void> addToWatchlist(@PathVariable Long videoId, Principal principal) {
        watchlistService.addToWatchlist(principal.getName(), videoId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{videoId}")
    public ResponseEntity<Void> removeFromWatchlist(@PathVariable Long videoId, Principal principal) {
        watchlistService.removeFromWatchlist(principal.getName(), videoId);
        return ResponseEntity.noContent().build();
    }
}