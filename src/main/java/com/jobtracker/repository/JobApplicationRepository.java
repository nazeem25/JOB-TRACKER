package com.jobtracker.repository;

import com.jobtracker.entity.JobApplication;
import com.jobtracker.entity.JobApplication.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long>,
        JpaSpecificationExecutor<JobApplication> {

    Page<JobApplication> findByUserId(Long userId, Pageable pageable);

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    List<JobApplication> findByUserIdAndStatus(Long userId, ApplicationStatus status);

    // Analytics: count by status for a user
    @Query("SELECT a.status, COUNT(a) FROM JobApplication a WHERE a.user.id = :userId GROUP BY a.status")
    List<Object[]> countByStatusForUser(@Param("userId") Long userId);

    // Analytics: success rate per domain
    @Query("""
            SELECT a.domain,
                   COUNT(a) AS total,
                   SUM(CASE WHEN a.status IN ('OFFER_RECEIVED', 'OFFER_ACCEPTED') THEN 1 ELSE 0 END) AS offers
            FROM JobApplication a
            WHERE a.user.id = :userId
            GROUP BY a.domain
            """)
    List<Object[]> getDomainAnalyticsForUser(@Param("userId") Long userId);

    // Reminders: applications with follow-up date today or earlier
    @Query("SELECT a FROM JobApplication a WHERE a.user.id = :userId AND a.followUpDate <= :today AND a.status NOT IN ('OFFER_ACCEPTED', 'REJECTED', 'WITHDRAWN')")
    List<JobApplication> findPendingReminders(@Param("userId") Long userId, @Param("today") LocalDate today);

    // Total applications this month
    @Query("SELECT COUNT(a) FROM JobApplication a WHERE a.user.id = :userId AND MONTH(a.appliedDate) = MONTH(CURRENT_DATE) AND YEAR(a.appliedDate) = YEAR(CURRENT_DATE)")
    Long countAppliedThisMonth(@Param("userId") Long userId);

    // Search by company or job title
    @Query("SELECT a FROM JobApplication a WHERE a.user.id = :userId AND (LOWER(a.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(a.jobTitle) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<JobApplication> searchByKeyword(@Param("userId") Long userId, @Param("keyword") String keyword, Pageable pageable);
}
