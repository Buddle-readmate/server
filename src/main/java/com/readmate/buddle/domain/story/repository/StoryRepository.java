package com.readmate.buddle.domain.story.repository;

import com.readmate.buddle.domain.story.entity.Story;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoryRepository extends JpaRepository<Story, Long> {
}