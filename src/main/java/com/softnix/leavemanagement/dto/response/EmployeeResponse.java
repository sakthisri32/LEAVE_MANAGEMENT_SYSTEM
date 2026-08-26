package com.softnix.leavemanagement.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response object containing employee details")
public class EmployeeResponse {

    @Schema(description = "Unique ID of the employee", example = "1")
    private Long employeeId;

    @Schema(description = "Name of the employee", example = "Sakthisri")
    private String name;

    @Schema(description = "Available casual leave balance", example = "12")
    private Integer casualBalance;

    @Schema(description = "Available sick leave balance", example = "10")
    private Integer sickBalance;

    public EmployeeResponse() {
    }

    public EmployeeResponse(Long employeeId, String name, Integer casualBalance, Integer sickBalance) {
        this.employeeId = employeeId;
        this.name = name;
        this.casualBalance = casualBalance;
        this.sickBalance = sickBalance;
    }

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
}
