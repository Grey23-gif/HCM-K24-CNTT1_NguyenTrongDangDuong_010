package com.banking.controllers;

import com.banking.advice.ApiResponse;
import com.banking.models.dto.InternationalTransferRequest;
import com.banking.models.dto.InternationalTransferResponse;
import com.banking.models.services.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping("/international")
    public ResponseEntity<ApiResponse<InternationalTransferResponse>> initiateInternationalTransfer(
            @Valid @RequestBody InternationalTransferRequest request) {
        InternationalTransferResponse response = transferService.initiateInternationalTransfer(request);
        return ResponseEntity.ok(ApiResponse.success(response, "International transfer initiated successfully"));
    }
}
