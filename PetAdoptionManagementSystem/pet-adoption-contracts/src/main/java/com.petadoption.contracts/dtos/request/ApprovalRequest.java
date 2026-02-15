package com.petadoption.contracts.dtos.request;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalRequest {

    @NotNull(message = "Approval decision is required")
    private Boolean approved;  // true = approve, false = reject

    @NotNull(message = "Admin/Staff ID is required")
    private Long assignedBy;  // Admin/Staff ID

    private String rejectionReason;  // Required if approved = false
}
