package com.company.leave.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LeaveBalanceResponse {
    private Integer year;
    private Integer totalQuota;
    private Integer usedDays;
    private Integer remainingDays;
}
