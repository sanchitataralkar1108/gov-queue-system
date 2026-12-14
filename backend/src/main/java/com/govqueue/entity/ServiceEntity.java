package com.govqueue.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

/**
 * Entity representing a public service provided by a department
 * (e.g., Driving License Renewal, Income Certificate).
 */
@Entity
@Table(name = "services")
public class ServiceEntity {

    @Id
    private String id; // e.g., 'srv-income'

    @Column(nullable = false)
    private String name;

    private Integer estMinutes = 10;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    @JsonBackReference(value = "dept-service")
    private Department department;

    public ServiceEntity() {}

    public ServiceEntity(String id, String name, Integer estMinutes, Department department) {
        this.id = id;
        this.name = name;
        this.estMinutes = estMinutes;
        this.department = department;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getEstMinutes() {
        return estMinutes;
    }

    public void setEstMinutes(Integer estMinutes) {
        this.estMinutes = estMinutes;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }
}
