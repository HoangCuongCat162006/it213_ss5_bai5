package com.example.it213_ss5_bai5.dto;

public record ChatResponse(String conversationId, String answer, String customerId, String invoiceId,
                           String appliedVoucherCode, boolean success) {}
