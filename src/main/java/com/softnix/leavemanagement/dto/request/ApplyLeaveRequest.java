package com.softnix.leavemanagement.dto.request;

import com.softnix.leavemanagement.enums.LeaveType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Schema(description = "Request payload for applying for a leave")
public class ApplyLeaveRequest {

    @Schema(description = "ID of the employee applying for leave", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @Schema(description = "Type of leave requested (CASUAL or SICK)", example = "CASUAL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Leave type is required (CASUAL, SICK)")
    private LeaveType type;

    @Schema(description = "Start date of the leave (YYYY-MM-DD)", example = "2026-08-27", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "From date is required")
    private LocalDate fromDate;

    @Schema(description = "End date of the leave (YYYY-MM-DD)", example = "2026-08-29", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "To date is required")
    private LocalDate toDate;

    @Schema(description = "Reason for taking leave", example = "Personal work")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    public ApplyLeaveRequest() {
    }

    public ApplyLeaveRequest(Long employeeId, LeaveType type, LocalDate fromDate, LocalDate toDate, String reason) {
        this.employeeId = employeeId;
        this.type = type;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
