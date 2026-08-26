package com.softnix.leavemanagement.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response object containing employee leave balances")
public class LeaveBalanceResponse {

    @Schema(description = "Unique ID of the employee", example = "1")
    private Long employeeId;

    @Schema(description = "Available casual leave balance in days", example = "12")
    private Integer casualBalance;

    @Schema(description = "Available sick leave balance in days", example = "10")
    private Integer sickBalance;

    public LeaveBalanceResponse() {
    }

    public LeaveBalanceResponse(Long employeeId, Integer casualBalance, Integer sickBalance) {
        this.employeeId = employeeId;
        this.casualBalance = casualBalance;
        this.sickBalance = sickBalance;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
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
