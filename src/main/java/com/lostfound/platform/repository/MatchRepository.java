package com.lostfound.platform.repository;

import com.lostfound.platform.entity.Match;
import com.lostfound.platform.entity.Report;
import com.lostfound.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import com.lostfound.platform.entity.MatchStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Transactional

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    Match findByLostReportAndFoundReport(Report lost, Report found);
Page<Match> findByLostReportUserOrFoundReportUser(User user1, User user2, Pageable pageable);

    @Query("SELECT m FROM Match m WHERE m.lostReport.user = :user OR m.foundReport.user = :user")
    List<Match> findMatchesForUser(@Param("user") User user);

    @Modifying
    @Query("UPDATE Match m SET m.status = 'REJECTED' WHERE m.lostReport = :lostReport AND m.status = 'PENDING'")
    void rejectOtherPendingMatches(@Param("lostReport") Report lostReport);

    @Query("SELECT m FROM Match m WHERE m.lostReport = :report OR m.foundReport = :report")
    List<Match> findAllByReport(@Param("report") Report report);

    @Query("SELECT m FROM Match m WHERE m.lostReport.id = :reportId OR m.foundReport.id = :reportId")
    List<Match> findByReportId(@Param("reportId") Long reportId);

    @Query("DELETE FROM Match m WHERE m.lostReport.id = :reportId OR m.foundReport.id = :reportId")
    void deleteByReportId(@Param("reportId") Long reportId);
long countByStatus(MatchStatus status);

}
