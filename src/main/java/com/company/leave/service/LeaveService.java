package com.company.leave.service;

import com.company.leave.dto.request.LeaveRequestDto;
import com.company.leave.dto.request.RejectRequest;
import com.company.leave.dto.response.LeaveBalanceResponse;
import com.company.leave.dto.response.LeaveResponse;
import com.company.leave.entity.LeaveBalance;
import com.company.leave.entity.LeaveRequest;
import com.company.leave.entity.LeaveRequest.LeaveStatus;
import com.company.leave.entity.User;
import com.company.leave.exception.LeaveException;
import com.company.leave.exception.ResourceNotFoundException;
import com.company.leave.repository.LeaveBalanceRepository;
import com.company.leave.repository.LeaveRequestRepository;
import com.company.leave.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final UserRepository userRepository;

    @Value("${app.leave.annual-quota:12}")
    private int annualQuota;

    @Transactional
    @CacheEvict(value = "leaveBalance", key = "#currentUser.id + '_' + T(java.time.LocalDate).now().year")
    public LeaveResponse createLeaveRequest(LeaveRequestDto dto, User currentUser) {

        // Validation 1: start date must not be after end date
        if (dto.getStartDate().isAfter(dto.getEndDate())) {
            throw new LeaveException("Start date cannot be after end date");
        }

        int totalDays = (int) ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;

        // Validation 2: maksimal 5 hari per pengajuan
        if (totalDays > 5) {
            throw new LeaveException(
                    "Maximum cuti hanya 5 days per pengajuan. Requested: " + totalDays + " days"
            );
        }

        // Validation 3: minimal 3 hari sebelum tanggal mulai
        LocalDate earliestStartDate = LocalDate.now().plusDays(3);
        if (dto.getStartDate().isBefore(earliestStartDate)) {
            throw new LeaveException(
                    "Leave must be submitted at least 3 days before start date. " +
                            "Earliest start date allowed: " + earliestStartDate
            );
        }

        // Validation 4: check quota
        LeaveBalance balance = getOrCreateBalance(currentUser, dto.getStartDate().getYear());
        if (balance.getRemainingDays() < totalDays) {
            throw new LeaveException(
                    "Insufficient leave quota. Requested: " + totalDays +
                            " days, Available: " + balance.getRemainingDays() + " days"
            );
        }

        // Validation 5: check overlapping approved leaves
        List<LeaveRequest> overlapping = leaveRequestRepository.findOverlappingApprovedLeaves(
                currentUser.getId(), dto.getStartDate(), dto.getEndDate()
        );
        if (!overlapping.isEmpty()) {
            throw new LeaveException("Leave request overlaps with an existing approved leave");
        }

        LeaveRequest leaveRequest = LeaveRequest.builder()
                .employee(currentUser)
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .totalDays(totalDays)
                .reason(dto.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        LeaveRequest saved = leaveRequestRepository.save(leaveRequest);
        return LeaveResponse.from(saved);
    }

    @Cacheable(value = "leaveBalance", key = "#currentUser.id + '_' + T(java.time.LocalDate).now().year")
    public LeaveBalanceResponse getMyBalance(User currentUser) {
        int year = LocalDate.now().getYear();
        LeaveBalance balance = getOrCreateBalance(currentUser, year);
        return LeaveBalanceResponse.builder()
                .year(balance.getYear())
                .totalQuota(balance.getTotalQuota())
                .usedDays(balance.getUsedDays())
                .remainingDays(balance.getRemainingDays())
                .build();
    }

    public Page<LeaveResponse> getMyLeaveHistory(User currentUser, Pageable pageable) {
        return leaveRequestRepository
                .findByEmployeeId(currentUser.getId(), pageable)
                .map(LeaveResponse::from);
    }

    public Page<LeaveResponse> getAllLeaveRequests(LeaveStatus status, Pageable pageable) {
        if (status != null) {
            return leaveRequestRepository.findByStatus(status, pageable).map(LeaveResponse::from);
        }
        return leaveRequestRepository.findAll(pageable).map(LeaveResponse::from);
    }

    public LeaveResponse getLeaveById(UUID id) {
        LeaveRequest lr = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + id));
        return LeaveResponse.from(lr);
    }

    @Transactional
    @CacheEvict(value = "leaveBalance", allEntries = true)
    public LeaveResponse approveLeave(UUID id, User manager) {
        LeaveRequest lr = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + id));

        // Validation: manager tidak boleh approve leave miliknya sendiri
        if (lr.getEmployee().getId().equals(manager.getId())) {
            throw new LeaveException(
                    "Manager cannot approve their own leave request"
            );
        }

        // Validation: only PENDING can be processed
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new LeaveException(
                    "Only PENDING leave requests can be approved. Current status: " + lr.getStatus()
            );
        }

        // Deduct quota
        LeaveBalance balance = getOrCreateBalance(lr.getEmployee(), lr.getStartDate().getYear());
        if (balance.getRemainingDays() < lr.getTotalDays()) {
            throw new LeaveException("Employee has insufficient quota to approve this leave");
        }
        balance.setUsedDays(balance.getUsedDays() + lr.getTotalDays());
        balance.setRemainingDays(balance.getRemainingDays() - lr.getTotalDays());
        leaveBalanceRepository.save(balance);

        lr.setStatus(LeaveStatus.APPROVED);
        lr.setReviewedBy(manager);
        lr.setReviewedAt(LocalDateTime.now());

        return LeaveResponse.from(leaveRequestRepository.save(lr));
    }

    @Transactional
    public LeaveResponse rejectLeave(UUID id, RejectRequest request, User manager) {
        LeaveRequest lr = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: " + id));

        // Validation: only PENDING can be processed
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new LeaveException(
                    "Only PENDING leave requests can be rejected. Current status: " + lr.getStatus()
            );
        }

        lr.setStatus(LeaveStatus.REJECTED);
        lr.setReviewedBy(manager);
        lr.setRejectionReason(request.getReason());
        lr.setReviewedAt(LocalDateTime.now());

        return LeaveResponse.from(leaveRequestRepository.save(lr));
    }

    private LeaveBalance getOrCreateBalance(User employee, int year) {
        return leaveBalanceRepository
                .findByEmployeeIdAndYear(employee.getId(), year)
                .orElseGet(() -> {
                    LeaveBalance newBalance = LeaveBalance.builder()
                            .employee(employee)
                            .year(year)
                            .totalQuota(annualQuota)
                            .usedDays(0)
                            .remainingDays(annualQuota)
                            .build();
                    return leaveBalanceRepository.save(newBalance);
                });
    }
}