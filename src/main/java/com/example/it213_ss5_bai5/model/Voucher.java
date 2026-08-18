package com.example.it213_ss5_bai5.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Voucher(String code, String description, BigDecimal discountPercent, LocalDate expiryDate) {
    public boolean isValidOn(LocalDate date) {
        return expiryDate != null && !expiryDate.isBefore(date)
                && discountPercent != null && discountPercent.signum() > 0;
    }
}
