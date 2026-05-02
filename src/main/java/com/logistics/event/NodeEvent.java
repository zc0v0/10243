package com.logistics.event;

import com.logistics.model.Node;

public class NodeEvent extends GameEvent {
    private Node node;
    private NodeEventType nodeEventType;

    public enum NodeEventType {
        GENERATED, BUILT, REMOVED, BLOCKED, DAMAGED, RESTORED
    }

    public NodeEvent(String id, EventType eventType, String description, 
                     EventSeverity severity, Node node, NodeEventType nodeEventType) {
        super(id, eventType, description, severity);
        this.node = node;
        this.nodeEventType = nodeEventType;
    }

    public static NodeEvent createGeneratedEvent(Node node) {
        String desc = String.format("新节点生成: %s (%s) 在位置 (%.1f, %.1f)",
            node.getName(), node.getType(), node.getX(), node.getY());
        return new NodeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.NODE_GENERATED,
            desc,
            EventSeverity.INFO,
            node,
            NodeEventType.GENERATED
        );
    }

    public static NodeEvent createBuiltEvent(Node node, int cost) {
        String desc = String.format("建造节点: %s (%s), 花费: %d",
            node.getName(), node.getType(), cost);
        return new NodeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.NODE_BUILT,
            desc,
            EventSeverity.SUCCESS,
            node,
            NodeEventType.BUILT
        );
    }

    public static NodeEvent createRemovedEvent(Node node) {
        String desc = String.format("移除节点: %s (%s)",
            node.getName(), node.getType());
        return new NodeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.NODE_REMOVED,
            desc,
            EventSeverity.INFO,
            node,
            NodeEventType.REMOVED
        );
    }

    public static NodeEvent createBlockedEvent(Node node, String reason) {
        String desc = String.format("节点被封锁: %s, 原因: %s",
            node.getName(), reason);
        return new NodeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.REGION_BLOCKED,
            desc,
            EventSeverity.WARNING,
            node,
            NodeEventType.BLOCKED
        );
    }

    public static NodeEvent createDamagedEvent(Node node, String reason) {
        String desc = String.format("节点受损: %s, 原因: %s, 修复费用: %d",
            node.getName(), reason, node.getBuildCost() / 2);
        return new NodeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.NODE_DAMAGED,
            desc,
            EventSeverity.CRITICAL,
            node,
            NodeEventType.DAMAGED
        );
    }

    public static NodeEvent createRestoredEvent(Node node, int cost) {
        String desc = String.format("节点已修复: %s, 花费: %d",
            node.getName(), cost);
        return new NodeEvent(
            "EVT_" + System.currentTimeMillis(),
            EventType.REPAIR_PERFORMED,
            desc,
            EventSeverity.SUCCESS,
            node,
            NodeEventType.RESTORED
        );
    }

    public Node getNode() { return node; }
    public NodeEventType getNodeEventType() { return nodeEventType; }
}
