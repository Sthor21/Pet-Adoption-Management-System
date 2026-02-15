package com.petadoption.medical.entity;

import com.petadoption.contracts.enums.VetStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name="vets")
public class Vet {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long vetId;
    @NotBlank(message="vet name is required")
    @Column(nullable = false,length=100)
    private String name;
    @NotBlank(message = "phone is required")
    private String phone;
    @NotBlank(message="specialization is required")
    @Column(nullable = false,length=100)
    private String specialization;
    @NotBlank(message="vet status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VetStatus status;
}
