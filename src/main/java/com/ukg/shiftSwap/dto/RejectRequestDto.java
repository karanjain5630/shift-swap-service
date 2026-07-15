package com.ukg.shiftSwap.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RejectRequestDto {

    @NotBlank
    private String remarks;
}
