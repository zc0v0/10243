package com.logistics.event;

import java.time.LocalDateTime;

public abstract class GameEvent {
    private String id;
    private EventType type;
    private String description;
    private LocalDateTime timestamp;
    private EventSeverity severity;

    public enum EventType {
        NODE_GENERATED,
        DEMAND_GENERATED,
        REGION_BLOCKED,
        DISASTER,
        NODE_DAMAGED,
        EDGE_DAMAGED,
        ROUTE_DISRUPTED,
        DELIVERY_SUCCESS,
        DELIVERY_FAILED,
        NODE_BUILT,
        EDGE_BUILT,
        NODE_REMOVED,
        EDGE_REMOVED,
        REPAIR_PERFORMED,
        MAINTENANCE_PAID,
        GAME_OVER
    }

    public enum EventSeverity {
        INFO, WARNING, CRITICAL, SUCCESS, ERROR
    }

    public GameEvent(String id, EventType type, String description, EventSeverity severity) {
        this.id = id;
        this.type = type;
        this.description = description;
        this.timestamp = LocalDateTime.now();
        this.severity = severity;
    }

    public String getId() { return id; }
    public EventType getType() { return type; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public EventSeverity getSeverity() { return severity; }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s", 
            timestamp.toLocalTime(), 
            type, 
            description);
    }
}
