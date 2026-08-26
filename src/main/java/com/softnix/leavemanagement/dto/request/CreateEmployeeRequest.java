package com.softnix.leavemanagement.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload for creating a new employee")
public class CreateEmployeeRequest {

    @Schema(description = "Full name of the employee", example = "Sakthisri", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Employee name is required and cannot be blank")
    @Size(min = 2, max = 100, message = "Employee name must be between 2 and 100 characters")
    private String name;

    public CreateEmployeeRequest() {
    }

    public CreateEmployeeRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
