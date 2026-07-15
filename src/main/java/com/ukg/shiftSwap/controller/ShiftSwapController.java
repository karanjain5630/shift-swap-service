package com.ukg.shiftSwap.controller;

import com.ukg.shiftSwap.dto.CreateSwapRequestDto;
import com.ukg.shiftSwap.dto.RejectRequestDto;
import com.ukg.shiftSwap.dto.SwapResponseDto;
import com.ukg.shiftSwap.service.ShiftSwapService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/swaps")
@RequiredArgsConstructor
public class ShiftSwapController {

    private final ShiftSwapService shiftSwapService;

    @PostMapping
    public ResponseEntity<SwapResponseDto> createRequest(
            @Valid @RequestBody CreateSwapRequestDto request) {

        SwapResponseDto response = shiftSwapService.createRequest(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<SwapResponseDto>> getAllRequests() {

        return ResponseEntity.ok(
                shiftSwapService.getAllRequests());
    }

    @GetMapping("/pending")
    public ResponseEntity<List<SwapResponseDto>> getPendingRequests() {

        return ResponseEntity.ok(
                shiftSwapService.getPendingRequests());
    }

    @PutMapping("/{requestId}/approve")
    public ResponseEntity<SwapResponseDto> approveRequest(
            @PathVariable Long requestId,
            @RequestParam Long managerId) {

        return ResponseEntity.ok(
                shiftSwapService.approveRequest(requestId, managerId));
    }

    @PutMapping("/{requestId}/reject")
    public ResponseEntity<SwapResponseDto> rejectRequest(
            @PathVariable Long requestId,
            @RequestParam Long managerId,
            @RequestBody RejectRequestDto request) {

        return ResponseEntity.ok(
                shiftSwapService.rejectRequest(
                        requestId,
                        managerId,
                        request));
    }
}