package com.petadoption.pet.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "dailyObservations")
@NoArgsConstructor
@AllArgsConstructor
public class DailyObservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long observationId;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "petId", nullable = false)
    private Pet pet;

    @Column(nullable = false)
    private LocalDate observationDate;

    @Column(length = 2000)
    private String notes;
}
