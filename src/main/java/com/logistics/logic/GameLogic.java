package com.logistics.logic;

import com.logistics.model.*;

import java.util.*;

public class GameLogic {
    private NetworkManager networkManager;
    private PathFinder pathFinder;
    private CostManager costManager;
    private List<Demand> demands;
    private int demandCounter;
    private int tickCount;
    private boolean gameOver;
    private int gameOverThreshold;

    public GameLogic() {
        this.networkManager = new NetworkManager();
        this.pathFinder = new PathFinder(networkManager);
        this.costManager = new CostManager(5000);
        this.demands = new ArrayList<>();
        this.demandCounter = 0;
        this.tickCount = 0;
        this.gameOver = false;
        this.gameOverThreshold = -1000;
    }

    public void tick() {
        if (gameOver) return;

        tickCount++;

        for (Demand demand : demands) {
            demand.tick();
        }

        processDemands();

        if (tickCount % 10 == 0) {
            costManager.collectMaintenanceCosts(
                networkManager.getAllNodes(),
                networkManager.getAllEdges()
            );
        }

        checkGameOver();
    }

    private void processDemands() {
        Iterator<Demand> iterator = demands.iterator();
        while (iterator.hasNext()) {
            Demand demand = iterator.next();

            if (demand.getStatus() == Demand.DemandStatus.PENDING) {
                assignRoute(demand);
            }

            if (demand.getStatus() == Demand.DemandStatus.ASSIGNED) {
                Route route = demand.getAssignedRoute();
                if (route != null && !route.isValid()) {
                    Route alternative = pathFinder.findAlternativePath(route);
                    if (alternative != null) {
                        demand.assignRoute(alternative);
                    } else {
                        demand.setStatus(Demand.DemandStatus.FAILED);
                        costManager.deliverFailed(demand);
                    }
                }
            }

            if (demand.getStatus() == Demand.DemandStatus.DELIVERED) {
                Route route = demand.getAssignedRoute();
                if (route != null) {
                    costManager.deliverSuccess(demand, route);
                }
                iterator.remove();
            }

            if (demand.getStatus() == Demand.DemandStatus.EXPIRED ||
                demand.getStatus() == Demand.DemandStatus.FAILED) {
                if (demand.getStatus() == Demand.DemandStatus.EXPIRED) {
                    costManager.deliverFailed(demand);
                }
                iterator.remove();
            }
        }
    }

    private void assignRoute(Demand demand) {
        Node origin = demand.getOrigin();
        Node destination = demand.getDestination();

        if (!origin.isOperational() || !destination.isOperational()) {
            return;
        }

        Route route = pathFinder.findShortestPath(origin, destination);
        if (route != null) {
            demand.assignRoute(route);
        }
    }

    public Demand generateDemand() {
        List<Node> producers = new ArrayList<>();
        List<Node> consumers = new ArrayList<>();

        for (Node node : networkManager.getAllNodes()) {
            if (node.isOperational()) {
                if (node.getType() == Node.NodeType.PRODUCER) {
                    producers.add(node);
                } else if (node.getType() == Node.NodeType.CONSUMER) {
                    consumers.add(node);
                }
            }
        }

        if (producers.isEmpty() || consumers.isEmpty()) {
            return null;
        }

        Node origin = producers.get(new Random().nextInt(producers.size()));
        Node destination = consumers.get(new Random().nextInt(consumers.size()));

        while (origin.equals(destination)) {
            destination = consumers.get(new Random().nextInt(consumers.size()));
        }

        String id = "D" + (++demandCounter);
        int amount = 10 + new Random().nextInt(40);
        int timeLimit = 20 + new Random().nextInt(30);

        Demand demand = new Demand(id, origin, destination, amount, timeLimit);
        demands.add(demand);

        return demand;
    }

    public Node addNode(String name, double x, double y, Node.NodeType type) {
        if (gameOver) return null;

        Node tempNode = new Node("TEMP", name, x, y, type);
        
        if (costManager.buildNode(tempNode)) {
            return networkManager.addNode(name, x, y, type);
        }
        return null;
    }

    public Edge addEdge(Node from, Node to) {
        if (gameOver) return null;

        if (networkManager.edgeExists(from, to)) {
            return null;
        }

        Edge tempEdge = new Edge("TEMP", from, to);

        if (costManager.buildEdge(tempEdge)) {
            return networkManager.addEdge(from, to);
        }
        return null;
    }

    public boolean removeNode(Node node) {
        if (gameOver) return false;
        networkManager.removeNode(node);
        return true;
    }

    public boolean removeEdge(Edge edge) {
        if (gameOver) return false;
        networkManager.removeEdge(edge);
        return true;
    }

    public void blockRandomNode() {
        List<Node> operationalNodes = networkManager.getOperationalNodes();
        if (!operationalNodes.isEmpty()) {
            Node node = operationalNodes.get(new Random().nextInt(operationalNodes.size()));
            networkManager.blockNode(node);
        }
    }

    public void damageRandomNode() {
        List<Node> operationalNodes = networkManager.getOperationalNodes();
        if (!operationalNodes.isEmpty()) {
            Node node = operationalNodes.get(new Random().nextInt(operationalNodes.size()));
            networkManager.damageNode(node);
        }
    }

    public void damageRandomEdge() {
        List<Edge> operationalEdges = networkManager.getOperationalEdges();
        if (!operationalEdges.isEmpty()) {
            Edge edge = operationalEdges.get(new Random().nextInt(operationalEdges.size()));
            networkManager.damageEdge(edge);
        }
    }

    public boolean repairNode(Node node) {
        if (gameOver) return false;
        if (node.isOperational()) return false;

        int cost = costManager.repairNode(node);
        if (cost >= 0) {
            networkManager.restoreNode(node);
            return true;
        }
        return false;
    }

    public boolean repairEdge(Edge edge) {
        if (gameOver) return false;
        if (edge.isOperational()) return false;

        int cost = costManager.repairEdge(edge);
        if (cost >= 0) {
            networkManager.restoreEdge(edge);
            return true;
        }
        return false;
    }

    private void checkGameOver() {
        if (costManager.getMoney() <= gameOverThreshold) {
            gameOver = true;
        }
    }

    public void completeDemand(Demand demand) {
        demand.setStatus(Demand.DemandStatus.DELIVERED);
    }

    public NetworkManager getNetworkManager() { return networkManager; }
    public PathFinder getPathFinder() { return pathFinder; }
    public CostManager getCostManager() { return costManager; }
    public List<Demand> getDemands() { return new ArrayList<>(demands); }
    public int getTickCount() { return tickCount; }
    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }

    public int getNetworkRedundancyScore() {
        int totalRedundancy = 0;
        int validPairs = 0;

        List<Node> producers = new ArrayList<>();
        List<Node> consumers = new ArrayList<>();

        for (Node node : networkManager.getAllNodes()) {
            if (node.isOperational()) {
                if (node.getType() == Node.NodeType.PRODUCER) {
                    producers.add(node);
                } else if (node.getType() == Node.NodeType.CONSUMER) {
                    consumers.add(node);
                }
            }
        }

        for (Node producer : producers) {
            for (Node consumer : consumers) {
                if (!producer.equals(consumer)) {
                    int redundancy = pathFinder.calculateNetworkRedundancy(producer, consumer);
                    if (redundancy > 0) {
                        totalRedundancy += redundancy;
                        validPairs++;
                    }
                }
            }
        }

        return validPairs > 0 ? totalRedundancy / validPairs : 0;
    }
}
