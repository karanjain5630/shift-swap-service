package com.ukg.shiftSwap.service.impl;

import com.ukg.shiftSwap.dto.CreateSwapRequestDto;
import com.ukg.shiftSwap.dto.RejectRequestDto;
import com.ukg.shiftSwap.dto.SwapResponseDto;
import com.ukg.shiftSwap.entity.Employee;
import com.ukg.shiftSwap.entity.Shift;
import com.ukg.shiftSwap.entity.ShiftSwapRequest;
import com.ukg.shiftSwap.exception.DuplicateSwapRequestException;
import com.ukg.shiftSwap.exception.EmployeeNotFoundException;
import com.ukg.shiftSwap.exception.InvalidSwapRequestException;
import com.ukg.shiftSwap.exception.ShiftNotFoundException;
import com.ukg.shiftSwap.model.RequestStatus;
import com.ukg.shiftSwap.repository.EmployeeRepository;
import com.ukg.shiftSwap.repository.ShiftRepository;
import com.ukg.shiftSwap.repository.ShiftSwapRequestRepository;
import com.ukg.shiftSwap.service.ShiftSwapService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.ukg.shiftSwap.model.Role;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftSwapServiceImpl implements ShiftSwapService {

    private final EmployeeRepository employeeRepository;
    private final ShiftRepository shiftRepository;
    private final ShiftSwapRequestRepository shiftSwapRequestRepository;


    @Override
    public SwapResponseDto createRequest(CreateSwapRequestDto request) {
        Employee requester = getEmployee(request.getRequesterId());

        Employee targetEmployee = getEmployee(request.getTargetEmployeeId());
        if (requester.getId().equals(targetEmployee.getId())) {
            throw new InvalidSwapRequestException(
                    "Requester and target employee cannot be the same.");
        }

        if (requester.getDesignation() != targetEmployee.getDesignation()) {
            throw new InvalidSwapRequestException(
                    "Shift swap is allowed only between employees having same designation.");
        }

        Shift requesterShift =
                getShift(requester, request.getShiftDate());

        Shift targetShift =
                getShift(targetEmployee, request.getShiftDate());

        boolean exists =
                shiftSwapRequestRepository
                        .existsByRequesterIdAndTargetEmployeeIdAndShiftDateAndStatus(
                                requester.getId(),
                                targetEmployee.getId(),
                                request.getShiftDate(),
                                RequestStatus.PENDING);

        if (exists) {
            throw new DuplicateSwapRequestException(
                    "A pending swap request already exists.");
        }
        ShiftSwapRequest swapRequest =
                ShiftSwapRequest.builder()
                        .requester(requester)
                        .targetEmployee(targetEmployee)
                        .shiftDate(request.getShiftDate())
                        .requestedAt(LocalDateTime.now())
                        .status(RequestStatus.PENDING)
                        .requesterShiftType(requesterShift.getShiftType())
                        .targetShiftType(targetShift.getShiftType())
                        .build();

        ShiftSwapRequest savedRequest =
                shiftSwapRequestRepository.save(swapRequest);

        return mapToDto(savedRequest);
    }

    @Override
    public List<SwapResponseDto> getAllRequests() {
        return shiftSwapRequestRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    public List<SwapResponseDto> getPendingRequests() {
        return shiftSwapRequestRepository
                .findByStatus(RequestStatus.PENDING)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    @Transactional
    public SwapResponseDto approveRequest(Long requestId, Long managerId) {
        log.info("Approving shift swap request {} by manager {}",
                requestId,
                managerId);

        ShiftSwapRequest swapRequest = shiftSwapRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new InvalidSwapRequestException(
                                "Shift swap request not found."));
        if (swapRequest.getStatus() != RequestStatus.PENDING) {
            throw new InvalidSwapRequestException(
                    "Only pending requests can be approved.");
        }
        Employee manager = getEmployee(managerId);

        validateManager(manager);
        Shift requesterShift = getShift(
                swapRequest.getRequester(),
                swapRequest.getShiftDate());

        Shift targetShift = getShift(
                swapRequest.getTargetEmployee(),
                swapRequest.getShiftDate());
        Employee requester = requesterShift.getEmployee();

        Employee target = targetShift.getEmployee();

        requesterShift.setEmployee(target);

        targetShift.setEmployee(requester);
        shiftRepository.save(requesterShift);

        shiftRepository.save(targetShift);
        swapRequest.setStatus(RequestStatus.APPROVED);

        swapRequest.setManager(manager);

        swapRequest.setProcessedAt(LocalDateTime.now());
        ShiftSwapRequest updatedRequest =
                shiftSwapRequestRepository.save(swapRequest);

        log.info("Shift swap request {} approved successfully",
                requestId);

        return mapToDto(updatedRequest);
    }

    @Override
    @Transactional
    public SwapResponseDto rejectRequest(Long requestId,
                                         Long managerId,
                                         RejectRequestDto request) {

        log.info("Rejecting shift swap request...");

        ShiftSwapRequest swapRequest = shiftSwapRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new InvalidSwapRequestException(
                                "Shift Swap Request not found with id : " + requestId));

        if (swapRequest.getStatus() != RequestStatus.PENDING) {
            throw new InvalidSwapRequestException(
                    "Only pending requests can be rejected.");
        }

        Employee manager = getEmployee(managerId);
        validateManager(manager);

        swapRequest.setStatus(RequestStatus.REJECTED);
        swapRequest.setProcessedAt(LocalDateTime.now());
        swapRequest.setManager(manager);
        swapRequest.setManagerRemarks(request.getRemarks());

        ShiftSwapRequest updatedRequest =
                shiftSwapRequestRepository.save(swapRequest);

        log.info("Shift swap request rejected successfully");
        return mapToDto(updatedRequest);
    }

    private Employee getEmployee(Long employeeId) {

        return employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with id : " + employeeId));
    }

    private Shift getShift(Employee employee,
                           LocalDate shiftDate) {

        return shiftRepository.findByEmployeeAndShiftDate(employee, shiftDate)
                .orElseThrow(() ->
                        new ShiftNotFoundException(
                                "Shift not found for employee : "
                                        + employee.getName()));
    }

    private void validateManager(Employee manager) {

        if (manager.getRole() != Role.MANAGER) {

            throw new InvalidSwapRequestException(
                    "Only managers can approve or reject requests.");
        }
    }

    private SwapResponseDto mapToDto(ShiftSwapRequest request) {
        return SwapResponseDto.builder()
                .requestId(request.getId())
                .requesterName(request.getRequester().getName())
                .targetEmployeeName(request.getTargetEmployee().getName())
                .shiftDate(request.getShiftDate())
                .requesterShift(request.getRequesterShiftType())
                .targetShift(request.getTargetShiftType())
                .status(request.getStatus())
                .managerRemarks(request.getManagerRemarks())
                .build();
    }
}

