package com.softnix.leavemanagement.dto.request;

import com.softnix.leavemanagement.enums.DecisionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request payload for approving or rejecting a leave request")
public class LeaveDecisionRequest {

    @Schema(description = "Decision on the leave request (APPROVED or REJECTED)", example = "APPROVED", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Decision is required and must be either APPROVED or REJECTED")
    private DecisionType decision;

    public LeaveDecisionRequest() {
    }

    public LeaveDecisionRequest(DecisionType decision) {
        this.decision = decision;
    }

    public DecisionType getDecision() {
        return decision;
    }

    public void setDecision(DecisionType decision) {
        this.decision = decision;
    }
}
