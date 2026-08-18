package com.example.it213_ss5_bai5.dto;

import java.util.List;

public record GetVouchersResponse(boolean success, String message, List<VoucherDto> vouchers) {
    public GetVouchersResponse {
        vouchers = vouchers == null ? List.of() : List.copyOf(vouchers);
    }
}
