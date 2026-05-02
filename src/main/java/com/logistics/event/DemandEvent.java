package com.logistics.event;

import com.logistics.model.Demand;
import com.logistics.model.Route;

public class DemandEvent extends GameEvent {
    private Demand demand;
    private Route route;
    private DemandEventType demandEventType;

    public enum DemandEventType {
        GENERATED, ASSIGNED, IN_TRANSIT, DELIVERED, FAILED, EXPIRED
    }

    public DemandEvent(String id, EventType eventType, String description,
                       EventSeverity severity, Demand demand, 
                       DemandEventType demandEventType) {
        super(id, eventType, description, severity);
        this.demand = demand;
        this.demandEventType = demandEventType;
        this.route = null;
    }

    public static DemandEvent createGeneratedEvent(Demand demand) {
        String desc = String.format("新需求生成: %s -> %s, 数量: %d, 时限: %d",
            demand.getOrigin().getName(), 
            demand.getDestination().getName(),
            demand.getAmount(),
            demand.getTimeLimit());
        return new DemandEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.DEMAND_GENERATED,
            desc,
            EventSeverity.INFO,
            demand,
            DemandEventType.GENERATED
        );
    }

    public static DemandEvent createAssignedEvent(Demand demand, Route route) {
        String desc = String.format("需求分配路线: %s -> %s, 路线长度: %.1f",
            demand.getOrigin().getName(),
            demand.getDestination().getName(),
            route.getTotalDistance());
        DemandEvent event = new DemandEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.DEMAND_GENERATED,
            desc,
            EventSeverity.INFO,
            demand,
            DemandEventType.ASSIGNED
        );
        event.route = route;
        return event;
    }

    public static DemandEvent createDeliveredEvent(Demand demand, Route route, int reward) {
        String desc = String.format("配送成功: %s -> %s, 获得奖励: %d",
            demand.getOrigin().getName(),
            demand.getDestination().getName(),
            reward);
        DemandEvent event = new DemandEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.DELIVERY_SUCCESS,
            desc,
            EventSeverity.SUCCESS,
            demand,
            DemandEventType.DELIVERED
        );
        event.route = route;
        return event;
    }

    public static DemandEvent createFailedEvent(Demand demand, String reason) {
        String desc = String.format("配送失败: %s -> %s, 原因: %s",
            demand.getOrigin().getName(),
            demand.getDestination().getName(),
            reason);
        return new DemandEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.DELIVERY_FAILED,
            desc,
            EventSeverity.ERROR,
            demand,
            DemandEventType.FAILED
        );
    }

    public static DemandEvent createExpiredEvent(Demand demand) {
        String desc = String.format("需求过期: %s -> %s, 数量: %d",
            demand.getOrigin().getName(),
            demand.getDestination().getName(),
            demand.getAmount());
        return new DemandEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.DELIVERY_FAILED,
            desc,
            EventSeverity.WARNING,
            demand,
            DemandEventType.EXPIRED
        );
    }

    public Demand getDemand() { return demand; }
    public Route getRoute() { return route; }
    public DemandEventType getDemandEventType() { return demandEventType; }
}
