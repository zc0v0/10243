package com.logistics.event;

import com.logistics.model.Node;
import com.logistics.model.Edge;

import java.util.ArrayList;
import java.util.List;

public class DisasterEvent extends GameEvent {
    private DisasterType disasterType;
    private List<Node> affectedNodes;
    private List<Edge> affectedEdges;
    private String regionName;

    public enum DisasterType {
        FLOOD("洪水"),
        EARTHQUAKE("地震"),
        STORM("风暴"),
        FIRE("火灾"),
        REGION_BLOCKADE("区域封锁"),
        POWER_OUTAGE("停电");

        private final String name;

        DisasterType(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    public DisasterEvent(String id, String description, EventSeverity severity,
                         DisasterType disasterType, String regionName) {
        super(id, EventType.DISASTER, description, severity);
        this.disasterType = disasterType;
        this.affectedNodes = new ArrayList<>();
        this.affectedEdges = new ArrayList<>();
        this.regionName = regionName;
    }

    public static DisasterEvent createFloodEvent(String regionName, 
            List<Node> affectedNodes, List<Edge> affectedEdges) {
        String desc = String.format("洪水灾害! 区域: %s, 影响节点: %d个, 影响连接: %d条",
            regionName, affectedNodes.size(), affectedEdges.size());
        DisasterEvent event = new DisasterEvent(
            "EVT_" + System.currentTimeMillis(),
            desc,
            EventSeverity.CRITICAL,
            DisasterType.FLOOD,
            regionName
        );
        event.affectedNodes.addAll(affectedNodes);
        event.affectedEdges.addAll(affectedEdges);
        return event;
    }

    public static DisasterEvent createEarthquakeEvent(String regionName,
            List<Node> affectedNodes, List<Edge> affectedEdges) {
        String desc = String.format("地震灾害! 区域: %s, 影响节点: %d个, 影响连接: %d条",
            regionName, affectedNodes.size(), affectedEdges.size());
        DisasterEvent event = new DisasterEvent(
            "EVT_" + System.currentTimeMillis(),
            desc,
            EventSeverity.CRITICAL,
            DisasterType.EARTHQUAKE,
            regionName
        );
        event.affectedNodes.addAll(affectedNodes);
        event.affectedEdges.addAll(affectedEdges);
        return event;
    }

    public static DisasterEvent createStormEvent(String regionName,
            List<Node> affectedNodes, List<Edge> affectedEdges) {
        String desc = String.format("风暴灾害! 区域: %s, 影响节点: %d个, 影响连接: %d条",
            regionName, affectedNodes.size(), affectedEdges.size());
        DisasterEvent event = new DisasterEvent(
            "EVT_" + System.currentTimeMillis(),
            desc,
            EventSeverity.WARNING,
            DisasterType.STORM,
            regionName
        );
        event.affectedNodes.addAll(affectedNodes);
        event.affectedEdges.addAll(affectedEdges);
        return event;
    }

    public static DisasterEvent createRegionBlockadeEvent(String regionName,
            List<Node> affectedNodes, List<Edge> affectedEdges) {
        String desc = String.format("区域封锁! 区域: %s, 封锁节点: %d个, 封锁连接: %d条",
            regionName, affectedNodes.size(), affectedEdges.size());
        DisasterEvent event = new DisasterEvent(
            "EVT_" + System.currentTimeMillis(),
            desc,
            EventSeverity.WARNING,
            DisasterType.REGION_BLOCKADE,
            regionName
        );
        event.affectedNodes.addAll(affectedNodes);
        event.affectedEdges.addAll(affectedEdges);
        return event;
    }

    public static DisasterEvent createPowerOutageEvent(String regionName,
            List<Node> affectedNodes) {
        String desc = String.format("电力中断! 区域: %s, 影响节点: %d个",
            regionName, affectedNodes.size());
        DisasterEvent event = new DisasterEvent(
            "EVT_" + System.currentTimeMillis(),
            desc,
            EventSeverity.WARNING,
            DisasterType.POWER_OUTAGE,
            regionName
        );
        event.affectedNodes.addAll(affectedNodes);
        return event;
    }

    public DisasterType getDisasterType() { return disasterType; }
    public List<Node> getAffectedNodes() { return new ArrayList<>(affectedNodes); }
    public List<Edge> getAffectedEdges() { return new ArrayList<>(affectedEdges); }
    public String getRegionName() { return regionName; }
}
