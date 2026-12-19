package com.sa.elecciones.territories.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "municipality")
@Data
@NoArgsConstructor
public class MunicipalityEntity {
    @Id
    private String code;
    @Column(nullable = false)
    private String name;
    @ManyToOne
    @JoinColumn(name = "department_id",nullable = false)
    private DepartmentEntity department;

}
