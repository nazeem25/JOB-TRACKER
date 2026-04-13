package com.jobtracker.repository;

import com.jobtracker.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByJobApplicationId(Long applicationId);

    Optional<Interview> findByIdAndJobApplicationId(Long id, Long applicationId);

    // Upcoming interviews for a user
    @Query("SELECT i FROM Interview i WHERE i.jobApplication.user.id = :userId AND i.scheduledAt >= :now ORDER BY i.scheduledAt ASC")
    List<Interview> findUpcomingInterviews(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    // Count interviews for analytics
    @Query("SELECT COUNT(i) FROM Interview i WHERE i.jobApplication.user.id = :userId")
    Long countAllInterviewsByUser(@Param("userId") Long userId);
}
