package com.softnix.leavemanagement.dto.response;

import com.softnix.leavemanagement.enums.LeaveStatus;
import com.softnix.leavemanagement.enums.LeaveType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Response object containing leave request details")
public class LeaveRequestResponse {

    @Schema(description = "Unique ID of the leave request", example = "1")
    private Long requestId;

    @Schema(description = "ID of the employee who requested leave", example = "1")
    private Long employeeId;

    @Schema(description = "Name of the employee who requested leave", example = "Sakthisri")
    private String employeeName;

    @Schema(description = "Type of leave", example = "CASUAL")
    private LeaveType type;

    @Schema(description = "Start date of the leave", example = "2026-08-27")
    private LocalDate fromDate;

    @Schema(description = "End date of the leave", example = "2026-08-29")
    private LocalDate toDate;

    @Schema(description = "Calculated number of leave days", example = "3")
    private Integer requestedDays;

    @Schema(description = "Current status of the leave request", example = "PENDING")
    private LeaveStatus status;

    @Schema(description = "Reason provided for leave", example = "Personal work")
    private String reason;

    @Schema(description = "Timestamp when leave request was created", example = "2026-08-26T10:30:00")
    private LocalDateTime createdAt;

    public LeaveRequestResponse() {
    }

    public LeaveRequestResponse(Long requestId, Long employeeId, String employeeName, LeaveType type,
                                LocalDate fromDate, LocalDate toDate, Integer requestedDays,
                                LeaveStatus status, String reason, LocalDateTime createdAt) {
        this.requestId = requestId;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.type = type;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.requestedDays = requestedDays;
        this.status = status;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public LeaveType getType() {
        return type;
    }

    public void setType(LeaveType type) {
        this.type = type;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }

    public Integer getRequestedDays() {
        return requestedDays;
    }

    public void setRequestedDays(Integer requestedDays) {
        this.requestedDays = requestedDays;
    }

    public LeaveStatus getStatus() {
        return status;
    }

    public void setStatus(LeaveStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
