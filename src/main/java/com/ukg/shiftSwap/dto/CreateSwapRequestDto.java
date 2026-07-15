package com.ukg.shiftSwap.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateSwapRequestDto {

    @NotNull
    private Long requesterId;

    @NotNull
    private Long targetEmployeeId;

    @NotNull
    private LocalDate shiftDate;
}
