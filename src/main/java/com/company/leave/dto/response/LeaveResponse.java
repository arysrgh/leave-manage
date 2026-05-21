package com.company.leave.dto.response;

import com.company.leave.entity.LeaveRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LeaveResponse {
    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalDays;
    private String reason;
    private LeaveRequest.LeaveStatus status;
    private String reviewedByName;
    private String rejectionReason;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;

    public static LeaveResponse from(LeaveRequest lr) {
        return LeaveResponse.builder()
            .id(lr.getId())
            .employeeId(lr.getEmployee().getId())
            .employeeName(lr.getEmployee().getName())
            .startDate(lr.getStartDate())
            .endDate(lr.getEndDate())
            .totalDays(lr.getTotalDays())
            .reason(lr.getReason())
            .status(lr.getStatus())
            .reviewedByName(lr.getReviewedBy() != null ? lr.getReviewedBy().getName() : null)
            .rejectionReason(lr.getRejectionReason())
            .reviewedAt(lr.getReviewedAt())
            .createdAt(lr.getCreatedAt())
            .build();
    }
}
