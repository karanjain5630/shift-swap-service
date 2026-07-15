package com.ukg.shiftSwap.dto;

import com.ukg.shiftSwap.model.RequestStatus;
import com.ukg.shiftSwap.model.ShiftType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class SwapResponseDto {

    private Long requestId;

    private String requesterName;

    private String targetEmployeeName;

    private LocalDate shiftDate;

    private ShiftType requesterShift;

    private ShiftType targetShift;

    private RequestStatus status;

    private String managerRemarks;
}