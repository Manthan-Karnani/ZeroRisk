package com.zerorisk.news;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsFetchStateRepository extends JpaRepository<NewsFetchState, Integer> {
}
