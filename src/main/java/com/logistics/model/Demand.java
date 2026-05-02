package com.logistics.model;

public class Demand {
    private String id;
    private Node origin;
    private Node destination;
    private int amount;
    private int timeLimit;
    private int timeRemaining;
    private DemandStatus status;
    private Route assignedRoute;
    private int priority;

    public enum DemandStatus {
        PENDING, ASSIGNED, IN_TRANSIT, DELIVERED, FAILED, EXPIRED
    }

    public Demand(String id, Node origin, Node destination, int amount, int timeLimit) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.amount = amount;
        this.timeLimit = timeLimit;
        this.timeRemaining = timeLimit;
        this.status = DemandStatus.PENDING;
        this.assignedRoute = null;
        this.priority = 1;
    }

    public void tick() {
        if (status == DemandStatus.PENDING || status == DemandStatus.ASSIGNED) {
            timeRemaining--;
            if (timeRemaining <= 0) {
                status = DemandStatus.EXPIRED;
            }
        }
    }

    public void assignRoute(Route route) {
        this.assignedRoute = route;
        this.status = DemandStatus.ASSIGNED;
    }

    public String getId() { return id; }
    public Node getOrigin() { return origin; }
    public Node getDestination() { return destination; }
    public int getAmount() { return amount; }
    public int getTimeLimit() { return timeLimit; }
    public int getTimeRemaining() { return timeRemaining; }
    public DemandStatus getStatus() { return status; }
    public void setStatus(DemandStatus status) { this.status = status; }
    public Route getAssignedRoute() { return assignedRoute; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
}
