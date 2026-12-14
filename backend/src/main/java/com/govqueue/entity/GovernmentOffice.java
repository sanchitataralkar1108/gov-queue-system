package com.govqueue.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a Government Office (e.g., Tehsildar, RTO, Municipal Corporation).
 */
@Entity
@Table(name = "government_offices")
public class GovernmentOffice {

    @Id
    private String id; // e.g., 'tehsildar', 'rto', 'municipal'

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 10)
    private String code; // e.g., 'REV', 'RTO', 'MUN'

    @Column(length = 500)
    private String description;

    private String address;

    private String operatingHours;

    @OneToMany(mappedBy = "office", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference(value = "office-dept")
    private List<Department> departments = new ArrayList<>();

    public GovernmentOffice() {}

    public GovernmentOffice(String id, String name, String code, String description, String address, String operatingHours) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.address = address;
        this.operatingHours = operatingHours;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public List<Department> getDepartments() {
        return departments;
    }

    public void setDepartments(List<Department> departments) {
        this.departments = departments;
    }
}
