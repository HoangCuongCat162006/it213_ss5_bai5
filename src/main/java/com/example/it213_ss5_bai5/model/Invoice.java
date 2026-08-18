package com.example.it213_ss5_bai5.model;

public record Invoice(String invoiceId, String customerId, boolean paid, String appliedVoucherCode) {
    public Invoice withVoucher(String code) {
        return new Invoice(invoiceId, customerId, paid, code);
    }
}
