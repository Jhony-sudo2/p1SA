package com.sa.elecciones.elections.infrastructure.persistence;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "election_change")
@Data
@NoArgsConstructor
public class ElectionChangeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "election_id",nullable = false)
    private ElectionEntity election;
    @Column(nullable = false)
    private ElectionState previusState;
    @Column(nullable = false)
    private ElectionState newState;
    @Column(nullable = false)
    private LocalDateTime date;
    @Column(nullable = false)
    private Long changeBy;
}
