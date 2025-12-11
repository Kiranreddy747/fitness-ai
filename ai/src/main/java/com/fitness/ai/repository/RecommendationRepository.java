package com.fitness.ai.repository;

import com.fitness.ai.model.Recommendation;
import com.fitness.ai.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByUser(User user);   // <-- this line must exist
}