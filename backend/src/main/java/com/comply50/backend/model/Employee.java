package com.comply50.backend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;

@Data
@Entity
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String employeeId;
    private String name;
    private Double currentBasic;
    private Double currentSpecialAllowance;
    private Double totalCTC;
    private Double revisedBasic;
    private Double revisedSpecialAllowance;
    private Double hra;
    private Double otherAllowances;
    private Double fixedBonus;
    private Double currentEmployeePF;
    private Double currentEmployerPF;
    private Double currentGratuity;
    private Double currentTakeHome;
    private Double employerPF;
    private Double employeePF;
    private Double gratuity;
    private Double netTakeHome;
    private Double pfImpact;
    private Boolean isCompliant;
    private String complianceStatus;
}
