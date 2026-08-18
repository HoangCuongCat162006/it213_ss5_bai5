package com.example.it213_ss5_bai5.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(@NotBlank String conversationId, @NotBlank String message) {}
