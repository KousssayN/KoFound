package com.lostfound.platform.repository;

import com.lostfound.platform.entity.Message;
import com.lostfound.platform.entity.Report;
import com.lostfound.platform.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByMatchOrderBySentAtAsc(Match match);

    @Modifying
    @Transactional
    @Query("UPDATE Message m SET m.isRead = true WHERE m.match = :match AND m.receiver.id = :userId")
    void markAsReadForMatch(@Param("match") Match match, @Param("userId") Long userId);

    long countByMatchAndReceiverIdAndIsReadFalse(Match match, Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Message m WHERE m.match.id IN :matchIds")
    void deleteByMatchIds(@Param("matchIds") List<Long> matchIds);

    @Query("DELETE FROM Message m WHERE m.match.id IN (SELECT m2.id FROM Match m2 WHERE m2.lostReport.id = :reportId OR m2.foundReport.id = :reportId)")
    void deleteByReportId(@Param("reportId") Long reportId);
    
    

}