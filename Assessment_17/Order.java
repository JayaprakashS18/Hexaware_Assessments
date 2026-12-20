package com.training.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Order(long orderId, int productId, int quantity, BigDecimal unitPrice,
                    BigDecimal totalAmount, String status, LocalDateTime createdAt) {}
