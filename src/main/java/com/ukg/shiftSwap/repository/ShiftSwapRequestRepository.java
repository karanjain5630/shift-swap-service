package com.ukg.shiftSwap.repository;

import com.ukg.shiftSwap.entity.ShiftSwapRequest;
import com.ukg.shiftSwap.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ShiftSwapRequestRepository
        extends JpaRepository<ShiftSwapRequest, Long> {

    boolean existsByRequesterIdAndTargetEmployeeIdAndShiftDateAndStatus(
            Long requesterId,
            Long targetEmployeeId,
            LocalDate shiftDate,
            RequestStatus status);

    List<ShiftSwapRequest> findByStatus(RequestStatus status);

    Optional<ShiftSwapRequest> findById(Long id);
}
