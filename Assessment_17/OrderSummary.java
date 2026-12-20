package com.training.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummary(long orderId, String productName, int quantity,
                           BigDecimal unitPrice, BigDecimal totalAmount,
                           String status, LocalDateTime createdAt) {}
