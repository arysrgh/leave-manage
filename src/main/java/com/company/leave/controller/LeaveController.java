package com.company.leave.controller;

import com.company.leave.dto.request.LeaveRequestDto;
import com.company.leave.dto.request.RejectRequest;
import com.company.leave.dto.response.ApiResponse;
import com.company.leave.dto.response.LeaveBalanceResponse;
import com.company.leave.dto.response.LeaveResponse;
import com.company.leave.entity.LeaveRequest.LeaveStatus;
import com.company.leave.entity.User;
import com.company.leave.service.LeaveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Leave Management", description = "Leave request endpoints")
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Submit a new leave request (Employee only)")
    public ResponseEntity<ApiResponse<LeaveResponse>> createLeave(
            @Valid @RequestBody LeaveRequestDto dto,
            @AuthenticationPrincipal User currentUser) {
        LeaveResponse response = leaveService.createLeaveRequest(dto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Leave request submitted successfully", response));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Get my leave history (Employee only)")
    public ResponseEntity<ApiResponse<Page<LeaveResponse>>> getMyLeaves(
            @AuthenticationPrincipal User currentUser,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        Page<LeaveResponse> response = leaveService.getMyLeaveHistory(currentUser, pageable);
        return ResponseEntity.ok(ApiResponse.success("Leave history retrieved", response));
    }

    @GetMapping("/quota")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Get my leave quota balance (Employee only)")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> getMyQuota(
            @AuthenticationPrincipal User currentUser) {
        LeaveBalanceResponse response = leaveService.getMyBalance(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Leave balance retrieved", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get all employee leave requests (Manager only)")
    public ResponseEntity<ApiResponse<Page<LeaveResponse>>> getAllLeaves(
            @Parameter(description = "Filter by status: PENDING, APPROVED, REJECTED")
            @RequestParam(required = false) LeaveStatus status,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        Page<LeaveResponse> response = leaveService.getAllLeaveRequests(status, pageable);
        return ResponseEntity.ok(ApiResponse.success("All leave requests retrieved", response));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Get leave request detail by ID (Manager only)")
    public ResponseEntity<ApiResponse<LeaveResponse>> getLeaveById(@PathVariable UUID id) {
        LeaveResponse response = leaveService.getLeaveById(id);
        return ResponseEntity.ok(ApiResponse.success("Leave request retrieved", response));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Approve a leave request (Manager only)")
    public ResponseEntity<ApiResponse<LeaveResponse>> approveLeave(
            @PathVariable UUID id,
            @AuthenticationPrincipal User manager) {
        LeaveResponse response = leaveService.approveLeave(id, manager);
        return ResponseEntity.ok(ApiResponse.success("Leave request approved", response));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Reject a leave request (Manager only)")
    public ResponseEntity<ApiResponse<LeaveResponse>> rejectLeave(
            @PathVariable UUID id,
            @Valid @RequestBody RejectRequest request,
            @AuthenticationPrincipal User manager) {
        LeaveResponse response = leaveService.rejectLeave(id, request, manager);
        return ResponseEntity.ok(ApiResponse.success("Leave request rejected", response));
    }
}
