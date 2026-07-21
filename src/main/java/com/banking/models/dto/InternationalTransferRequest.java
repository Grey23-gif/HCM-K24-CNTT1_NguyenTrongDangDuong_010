package com.banking.models.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InternationalTransferRequest {

    @NotNull(message = "Customer ID không được để trống")
    private Long customerId;

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "0.01", message = "Số tiền chuyển khoản phải lớn hơn 0")
    private BigDecimal amount;

    @NotBlank(message = "Đơn vị tiền tệ không được để trống")
    private String currency; // "USD", "VND"...
}
