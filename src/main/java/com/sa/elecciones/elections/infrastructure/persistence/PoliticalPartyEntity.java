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
@Table(name = "political_party")
@Data
@NoArgsConstructor
public class PoliticalPartyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false,unique = true)
    private String code;
    @Column(nullable = false)
    private String name;
    @ManyToOne
    @JoinColumn(name = "election_id")
    private ElectionEntity election;
    @Column(nullable = false)
    private String acronym;
    @Column(nullable = false)
    private String logo;
    @Column(nullable = false)
    private String phone;
    @Column(nullable = false)
    private String documentation;
    private LocalDateTime createdAt;
    private Long createdBy;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PoliticalState state;
}
