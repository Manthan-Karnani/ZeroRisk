package com.zerorisk.news;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface NewsArticleRepository extends JpaRepository<NewsArticle, Long> {

    boolean existsByUuid(String uuid);

    List<NewsArticle> findByNewsDateOrderByPublishedAtDesc(LocalDate newsDate);

    /** Deletes every article that is not from the given day. Returns how many were deleted. */
    @Transactional
    @Modifying
    @Query("delete from NewsArticle a where a.newsDate <> :day")
    int deleteAllNotFrom(LocalDate day);
}
