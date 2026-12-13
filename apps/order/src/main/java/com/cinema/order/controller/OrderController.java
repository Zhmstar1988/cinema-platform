package com.cinema.order.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cinema.common.core.context.CinemaContext;
import com.cinema.common.core.result.Result;
import com.cinema.order.entity.do.OrderDO;
import com.cinema.order.entity.dto.CreateOrderDTO;
import com.cinema.order.mapper.OrderMapper;
import com.cinema.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderMapper orderMapper;
    private final OrderService orderService;

    @PostMapping("")
    public Result<OrderDO> create(@Valid @RequestBody CreateOrderDTO dto) {
        CinemaContext ctx = CinemaContext.get();
        if (ctx.getUserId() != null) dto.setUserId(ctx.getUserId());
        return Result.success(orderService.createOrder(dto));
    }

    @GetMapping("/list")
    public Result<Page<OrderDO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Long userId = CinemaContext.getUserId();
        LambdaQueryWrapper<OrderDO> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) wrapper.eq(OrderDO::getUserId, userId);
        if (status != null) wrapper.eq(OrderDO::getOrderStatus, status);
        wrapper.orderByDesc(OrderDO::getCreateTime);
        return Result.success(orderMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/{orderNo}")
    public Result<OrderDO> detail(@PathVariable String orderNo) {
        return Result.success(orderMapper.selectOne(
            new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo)));
    }

    @PostMapping("/{orderNo}/refund")
    public Result<OrderDO> refund(@PathVariable String orderNo,
                                   @RequestBody java.util.Map<String, Object> body) {
        BigDecimal amount = new BigDecimal(body.getOrDefault("amount", "0").toString());
        String reason = (String) body.getOrDefault("reason", "");
        return Result.success(orderService.refundOrder(orderNo, amount, reason));
    }
}
