package com.example.it213_ss5_bai5.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VoucherDto(String code, String description, BigDecimal discountPercent, LocalDate expiryDate) {}
