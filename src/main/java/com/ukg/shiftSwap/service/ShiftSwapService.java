package com.ukg.shiftSwap.service;

import com.ukg.shiftSwap.dto.CreateSwapRequestDto;
import com.ukg.shiftSwap.dto.RejectRequestDto;
import com.ukg.shiftSwap.dto.SwapResponseDto;

import java.util.List;

public interface ShiftSwapService {

    SwapResponseDto createRequest(CreateSwapRequestDto request);

    List<SwapResponseDto> getAllRequests();

    List<SwapResponseDto> getPendingRequests();

    SwapResponseDto approveRequest(Long requestId, Long managerId);

    SwapResponseDto rejectRequest(Long requestId,
                                  Long managerId,
                                  RejectRequestDto request);
}
