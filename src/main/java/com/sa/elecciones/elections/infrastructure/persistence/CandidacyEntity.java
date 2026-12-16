package com.sa.elecciones.elections.infrastructure.persistence;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "candidacy")
@Data
@NoArgsConstructor
public class CandidacyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "election_id")
    private ElectionEntity election;
    @ManyToOne
    @JoinColumn(name = "politicalParty_id")
    private PoliticalPartyEntity politicalParty;
    @Column(nullable = false)
    private String candidateCui;
    @Column(nullable = false)
    private String municipalityCode;
    @Column(nullable = false)
    private String photoUrl;
    @Column(nullable = false)
    private String legalDocument;
    private LocalDateTime createdAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PoliticalState state;
}
