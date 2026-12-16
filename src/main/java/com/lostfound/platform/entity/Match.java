package com.lostfound.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "matches")
@Data
@NoArgsConstructor

public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="lost_report_id",nullable=false)
    private Report lostReport;

    @ManyToOne
    @JoinColumn(name="found_report_id",nullable=false)
    private Report foundReport;
    
    private Double score ; // similarity score between the two reports (0 to 1)

    @Enumerated(EnumType.STRING)
    private MatchStatus status = MatchStatus.PENDING; // PENDING, ACCEPTED, REJECTED

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now(); // Timestamp when the match was created  

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL)
private List<Message> messages = new ArrayList<>();
}