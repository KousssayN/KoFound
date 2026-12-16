package com.lostfound.platform.repository;

import java.time.LocalDate;
import java.util.List;
import com.lostfound.platform.entity.Report;
import com.lostfound.platform.entity.ReportStatus;
import com.lostfound.platform.entity.ReportType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByUserId(Long userId);
    long countByTypeAndStatus(ReportType type, ReportStatus status);
    long countByType(ReportType type);
    
Page<Report> findByUserId(Long userId, Pageable pageable);
Page<Report> findByStatus(ReportStatus status, Pageable pageable);
    // Reports per day for the last 7 days (including today)
@Query(value = "SELECT DATE(created_at) as date, COUNT(*) FROM reports " +
               "WHERE created_at >= CURRENT_DATE - INTERVAL '6 days' " +
               "GROUP BY DATE(created_at) ORDER BY date", nativeQuery = true)
List<Object[]> countReportsPerDayLastWeek();

// Reports per month for the last 6 months
@Query(value = "SELECT DATE_TRUNC('month', created_at) as month, COUNT(*) FROM reports " +
               "WHERE created_at >= DATE_TRUNC('month', CURRENT_DATE) - INTERVAL '5 months' " +
               "GROUP BY DATE_TRUNC('month', created_at) ORDER BY month", nativeQuery = true)
List<Object[]> countReportsPerMonthLast6Months();

    @Query(value = "SELECT r.id, similarity(concat(r.title, ' ', r.description), :query) as sim " +
            "FROM reports r " +
            "WHERE r.id != :excludeId " +
            "AND r.user_id != :userId " +
            "AND r.type = :oppositeType " +
            "AND r.status IN ('PENDING', 'ACTIVE') " +
            "AND similarity(concat(r.title, ' ', r.description), :query) > 0.3 " +
            "ORDER BY sim DESC", nativeQuery = true)
    List<Object[]> findSimilarByText(@Param("excludeId") Long excludeId,
            @Param("userId") Long userId,
            @Param("query") String query,
            @Param("oppositeType") String oppositeType);

    List<Report> findByStatus(ReportStatus status);

    List<Report> findByExpiresAtBeforeAndStatusNot(LocalDate date, ReportStatus status);

    // Filtered reports for user with optional filters - using native query for PostgreSQL compatibility
    @Query(value = "SELECT r.* FROM reports r " +
           "WHERE r.user_id = :userId " +
           "AND (:type IS NULL OR r.type = CAST(:type AS VARCHAR)) " +
           "AND (:dateFrom IS NULL OR r.date >= :dateFrom) " +
           "AND (:dateTo IS NULL OR r.date <= :dateTo) " +
           "AND (:idLike IS NULL OR CAST(r.id AS TEXT) LIKE LOWER(CONCAT('%', LOWER(:idLike), '%'))) " +
           "ORDER BY r.created_at DESC", 
           countQuery = "SELECT COUNT(r.id) FROM reports r " +
           "WHERE r.user_id = :userId " +
           "AND (:type IS NULL OR r.type = CAST(:type AS VARCHAR)) " +
           "AND (:dateFrom IS NULL OR r.date >= :dateFrom) " +
           "AND (:dateTo IS NULL OR r.date <= :dateTo) " +
           "AND (:idLike IS NULL OR CAST(r.id AS TEXT) LIKE LOWER(CONCAT('%', LOWER(:idLike), '%')))", 
           nativeQuery = true)
    Page<Report> findFilteredByUserId(@Param("userId") Long userId,
                                      @Param("type") String type,
                                      @Param("dateFrom") LocalDate dateFrom,
                                      @Param("dateTo") LocalDate dateTo,
                                      @Param("idLike") String idLike,
                                      Pageable pageable);


    // Count reports by status
    long countByStatus(ReportStatus status);

    // Count reports by category
    @Query("SELECT r.category.name, COUNT(r) FROM Report r WHERE r.status = 'ACTIVE' GROUP BY r.category.name")
    List<Object[]> countByCategory();

    // Count reports by location (using location string, may be many unique values –
    // we'll limit)
    @Query("SELECT r.location, COUNT(r) FROM Report r WHERE r.status = 'ACTIVE' GROUP BY r.location ORDER BY COUNT(r) DESC")
    List<Object[]> countByLocation();

}

