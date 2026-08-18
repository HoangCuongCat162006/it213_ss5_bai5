package com.example.it213_ss5_bai5.model;

import java.util.List;

public record Customer(String customerId, String phoneNumber, List<Voucher> vouchers) {
    public Customer {
        vouchers = vouchers == null ? List.of() : List.copyOf(vouchers);
    }
}
