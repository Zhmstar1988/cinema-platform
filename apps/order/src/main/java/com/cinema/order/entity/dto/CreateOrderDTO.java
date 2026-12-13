package com.cinema.order.entity.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderDTO {
    @NotNull private Long userId;
    @NotNull private Long screeningId;
    @NotEmpty private List<String> seatCodes;
    @NotNull private BigDecimal totalAmount;
    @NotNull private BigDecimal payAmount;
    private String payType = "ALIPAY";
}
