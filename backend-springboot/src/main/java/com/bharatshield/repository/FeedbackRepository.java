package com.bharatshield.repository;

import com.bharatshield.entity.AnalystFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackRepository extends JpaRepository<AnalystFeedback, Long> {}
