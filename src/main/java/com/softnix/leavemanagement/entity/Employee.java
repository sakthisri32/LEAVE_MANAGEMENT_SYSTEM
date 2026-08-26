package com.softnix.leavemanagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "casual_balance", nullable = false)
    private Integer casualBalance = 12;

    @Column(name = "sick_balance", nullable = false)
    private Integer sickBalance = 10;

    @JsonIgnore
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LeaveRequest> leaveRequests = new ArrayList<>();

    public Employee() {
        this.casualBalance = 12;
        this.sickBalance = 10;
    }

    public Employee(String name) {
        this.name = name;
        this.casualBalance = 12;
        this.sickBalance = 10;
    }

    public Employee(Long employeeId, String name, Integer casualBalance, Integer sickBalance) {
        this.employeeId = employeeId;
        this.name = name;
        this.casualBalance = casualBalance != null ? casualBalance : 12;
        this.sickBalance = sickBalance != null ? sickBalance : 10;
    }

    @PrePersist
    public void prePersist() {
        if (this.casualBalance == null) {
            this.casualBalance = 12;
        }
        if (this.sickBalance == null) {
            this.sickBalance = 10;
        }
    }

    // Getters and Setters
    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCasualBalance() {
        return casualBalance;
    }

    public void setCasualBalance(Integer casualBalance) {
        this.casualBalance = casualBalance;
    }

    public Integer getSickBalance() {
        return sickBalance;
    }

    public void setSickBalance(Integer sickBalance) {
        this.sickBalance = sickBalance;
    }

    public List<LeaveRequest> getLeaveRequests() {
        return leaveRequests;
    }

    public void setLeaveRequests(List<LeaveRequest> leaveRequests) {
        this.leaveRequests = leaveRequests;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "employeeId=" + employeeId +
                ", name='" + name + '\'' +
                ", casualBalance=" + casualBalance +
                ", sickBalance=" + sickBalance +
                '}';
    }
}
