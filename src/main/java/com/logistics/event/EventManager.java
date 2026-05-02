package com.logistics.event;

import java.util.*;

public class EventManager {
    private List<GameEvent> events;
    private int maxEvents;
    private List<EventListener> listeners;

    public interface EventListener {
        void onEvent(GameEvent event);
    }

    public EventManager() {
        this.events = new LinkedList<>();
        this.maxEvents = 100;
        this.listeners = new ArrayList<>();
    }

    public void addEventListener(EventListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeEventListener(EventListener listener) {
        listeners.remove(listener);
    }

    public void fireEvent(GameEvent event) {
        events.add(event);
        
        if (events.size() > maxEvents) {
            events.remove(0);
        }

        for (EventListener listener : listeners) {
            listener.onEvent(event);
        }
    }

    public List<GameEvent> getAllEvents() {
        return new ArrayList<>(events);
    }

    public List<GameEvent> getEventsByType(GameEvent.EventType type) {
        List<GameEvent> result = new ArrayList<>();
        for (GameEvent event : events) {
            if (event.getType() == type) {
                result.add(event);
            }
        }
        return result;
    }

    public List<GameEvent> getEventsBySeverity(GameEvent.EventSeverity severity) {
        List<GameEvent> result = new ArrayList<>();
        for (GameEvent event : events) {
            if (event.getSeverity() == severity) {
                result.add(event);
            }
        }
        return result;
    }

    public List<GameEvent> getCriticalEvents() {
        List<GameEvent> result = new ArrayList<>();
        for (GameEvent event : events) {
            if (event.getSeverity() == GameEvent.EventSeverity.CRITICAL ||
                event.getSeverity() == GameEvent.EventSeverity.ERROR) {
                result.add(event);
            }
        }
        return result;
    }

    public List<GameEvent> getSuccessEvents() {
        return getEventsBySeverity(GameEvent.EventSeverity.SUCCESS);
    }

    public List<GameEvent> getWarningEvents() {
        return getEventsBySeverity(GameEvent.EventSeverity.WARNING);
    }

    public void clearEvents() {
        events.clear();
    }

    public int getEventCount() {
        return events.size();
    }

    public GameEvent getLatestEvent() {
        if (events.isEmpty()) {
            return null;
        }
        return events.get(events.size() - 1);
    }

    public List<String> getEventLog() {
        List<String> log = new ArrayList<>();
        for (GameEvent event : events) {
            log.add(event.toString());
        }
        return log;
    }

    public void setMaxEvents(int maxEvents) {
        this.maxEvents = maxEvents;
    }
}
