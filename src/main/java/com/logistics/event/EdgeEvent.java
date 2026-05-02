package com.logistics.event;

import com.logistics.model.Edge;

public class EdgeEvent extends GameEvent {
    private Edge edge;
    private EdgeEventType edgeEventType;

    public enum EdgeEventType {
        BUILT, REMOVED, DAMAGED, RESTORED
    }

    public EdgeEvent(String id, EventType eventType, String description,
                     EventSeverity severity, Edge edge, EdgeEventType edgeEventType) {
        super(id, eventType, description, severity);
        this.edge = edge;
        this.edgeEventType = edgeEventType;
    }

    public static EdgeEvent createBuiltEvent(Edge edge, int cost) {
        String desc = String.format("建造连接: %s <-> %s, 距离: %.1f, 花费: %d",
            edge.getFrom().getName(),
            edge.getTo().getName(),
            edge.getDistance(),
            cost);
        return new EdgeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.EDGE_BUILT,
            desc,
            EventSeverity.SUCCESS,
            edge,
            EdgeEventType.BUILT
        );
    }

    public static EdgeEvent createRemovedEvent(Edge edge) {
        String desc = String.format("移除连接: %s <-> %s",
            edge.getFrom().getName(),
            edge.getTo().getName());
        return new EdgeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.EDGE_REMOVED,
            desc,
            EventSeverity.INFO,
            edge,
            EdgeEventType.REMOVED
        );
    }

    public static EdgeEvent createDamagedEvent(Edge edge, String reason) {
        String desc = String.format("连接受损: %s <-> %s, 原因: %s, 修复费用: %d",
            edge.getFrom().getName(),
            edge.getTo().getName(),
            reason,
            edge.getBuildCost() / 2);
        return new EdgeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.EDGE_DAMAGED,
            desc,
            EventSeverity.CRITICAL,
            edge,
            EdgeEventType.DAMAGED
        );
    }

    public static EdgeEvent createRestoredEvent(Edge edge, int cost) {
        String desc = String.format("连接已修复: %s <-> %s, 花费: %d",
            edge.getFrom().getName(),
            edge.getTo().getName(),
            cost);
        return new EdgeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.REPAIR_PERFORMED,
            desc,
            EventSeverity.SUCCESS,
            edge,
            EdgeEventType.RESTORED
        );
    }

    public Edge getEdge() { return edge; }
    public EdgeEventType getEdgeEventType() { return edgeEventType; }
}
