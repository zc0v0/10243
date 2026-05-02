package com.logistics.logic;

import com.logistics.model.Demand;
import com.logistics.model.Edge;
import com.logistics.model.Node;
import com.logistics.model.Route;

public class CostManager {
    private int money;
    private int totalIncome;
    private int totalExpense;
    private int successfulDeliveries;
    private int failedDeliveries;

    public CostManager(int initialMoney) {
        this.money = initialMoney;
        this.totalIncome = 0;
        this.totalExpense = 0;
        this.successfulDeliveries = 0;
        this.failedDeliveries = 0;
    }

    public boolean canAfford(int amount) {
        return money >= amount;
    }

    public boolean buildNode(Node node) {
        int cost = node.getBuildCost();
        if (canAfford(cost)) {
            money -= cost;
            totalExpense += cost;
            return true;
        }
        return false;
    }

    public boolean buildEdge(Edge edge) {
        int cost = edge.getBuildCost();
        if (canAfford(cost)) {
            money -= cost;
            totalExpense += cost;
            return true;
        }
        return false;
    }

    public void collectMaintenanceCosts(Iterable<Node> nodes, Iterable<Edge> edges) {
        int totalMaintenance = 0;
        
        for (Node node : nodes) {
            if (node.isOperational()) {
                totalMaintenance += node.getMaintenanceCost();
            }
        }
        
        for (Edge edge : edges) {
            if (edge.isOperational()) {
                totalMaintenance += edge.getMaintenanceCost();
            }
        }
        
        money -= totalMaintenance;
        totalExpense += totalMaintenance;
    }

    public int calculateDeliveryReward(Demand demand, Route route) {
        int baseReward = demand.getAmount() * 10;
        double distanceBonus = Math.max(0, 1000 - route.getTotalDistance());
        double timeBonus = demand.getTimeRemaining() * 5;
        
        return (int) (baseReward + distanceBonus + timeBonus);
    }

    public void deliverSuccess(Demand demand, Route route) {
        int reward = calculateDeliveryReward(demand, route);
        money += reward;
        totalIncome += reward;
        successfulDeliveries++;
    }

    public void deliverFailed(Demand demand) {
        int penalty = demand.getAmount() * 5;
        money -= penalty;
        totalExpense += penalty;
        failedDeliveries++;
    }

    public int repairNode(Node node) {
        int repairCost = node.getBuildCost() / 2;
        if (canAfford(repairCost)) {
            money -= repairCost;
            totalExpense += repairCost;
            return repairCost;
        }
        return -1;
    }

    public int repairEdge(Edge edge) {
        int repairCost = edge.getBuildCost() / 2;
        if (canAfford(repairCost)) {
            money -= repairCost;
            totalExpense += repairCost;
            return repairCost;
        }
        return -1;
    }

    public void addIncome(int amount) {
        money += amount;
        totalIncome += amount;
    }

    public void addExpense(int amount) {
        money -= amount;
        totalExpense += amount;
    }

    public int getMoney() { return money; }
    public int getTotalIncome() { return totalIncome; }
    public int getTotalExpense() { return totalExpense; }
    public int getNetProfit() { return totalIncome - totalExpense; }
    public int getSuccessfulDeliveries() { return successfulDeliveries; }
    public int getFailedDeliveries() { return failedDeliveries; }
    public double getSuccessRate() {
        int total = successfulDeliveries + failedDeliveries;
        if (total == 0) return 100.0;
        return (double) successfulDeliveries / total * 100;
    }

    public void setMoney(int money) {
        this.money = money;
    }
}
