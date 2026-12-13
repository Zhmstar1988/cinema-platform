package com.cinema.order.service.statemachine;

import java.util.Set;

/**
 * 订单状态机
 * PENDING → PAID → TICKETED → REFUNDED / EXPIRED
 */
public enum OrderState {
    PENDING, PAID, TICKETED, REFUNDED, EXPIRED;

    private static final java.util.Map<OrderState, Set<OrderState>> TRANSITIONS = java.util.Map.of(
        PENDING, Set.of(PAID, EXPIRED),
        PAID, Set.of(TICKETED, REFUNDED),
        TICKETED, Set.of(REFUNDED),
        REFUNDED, Set.of(),
        EXPIRED, Set.of()
    );

    public boolean canTransitTo(OrderState target) {
        return TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }
}
