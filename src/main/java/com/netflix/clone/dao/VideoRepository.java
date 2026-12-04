package com.netflix.clone.dao;

import com.netflix.clone.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VideoRepository extends JpaRepository<Video, Long> {
    Page<Video> findByPublishedTrue(Pageable pageable);

    Optional<Video> findByIdAndPublishedTrue(Long id);

    @Query(value = "select distinct v from Video v join v.categories category where v.published = true and lower(category) = lower(:category)",
            countQuery = "select count(distinct v.id) from Video v join v.categories category where v.published = true and lower(category) = lower(:category)")
    Page<Video> findPublishedByCategoryIgnoreCase(@Param("category") String category, Pageable pageable);

    @Query("select distinct category from Video v join v.categories category where v.published = true order by category")
    List<String> findPublishedCategories();
}
