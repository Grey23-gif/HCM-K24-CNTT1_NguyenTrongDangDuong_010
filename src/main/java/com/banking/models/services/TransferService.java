package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.exceptions.KycRequiredException;
import com.banking.models.constant.KycStatus;
import com.banking.models.dto.InternationalTransferRequest;
import com.banking.models.dto.InternationalTransferResponse;
import com.banking.models.entities.Customer;
import com.banking.models.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CustomerRepository customerRepository;
    private static final BigDecimal EXCHANGE_RATE_VND_USD = new BigDecimal("25000");
    private static final BigDecimal LIMIT_USD = new BigDecimal("1000");

    public InternationalTransferResponse initiateInternationalTransfer(InternationalTransferRequest request) {
        // 1. Tìm thông tin khách hàng
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new BusinessException(404, "Customer not found with ID: " + request.getCustomerId()));

        // 2. Quy đổi sang USD
        BigDecimal amountUSD;
        if ("VND".equalsIgnoreCase(request.getCurrency())) {
            amountUSD = request.getAmount().divide(EXCHANGE_RATE_VND_USD, 4, RoundingMode.HALF_UP);
        } else if ("USD".equalsIgnoreCase(request.getCurrency())) {
            amountUSD = request.getAmount();
        } else {
            throw new BusinessException(400, "Unsupported currency: " + request.getCurrency());
        }

        // 3. Kiểm tra hạn mức & trạng thái eKYC
        if (amountUSD.compareTo(LIMIT_USD) > 0 && customer.getKycStatus() != KycStatus.VERIFIED) {
            throw new KycRequiredException("Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC");
        }

        // 4. Khởi tạo kết quả thành công
        return InternationalTransferResponse.builder()
                .transactionId(UUID.randomUUID().toString())
                .amountUSD(amountUSD)
                .status("SUCCESS")
                .build();
    }
}
