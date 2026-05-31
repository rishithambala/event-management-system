package com.ems.service;

import com.ems.exception.EventCapacityException;
import com.ems.exception.EventConflictException;
import com.ems.model.Attendee;
import com.ems.model.Event;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service class — manages all events.
 * Demonstrates: Singleton Pattern, business logic, validation.
 *
 * Singleton ensures only one instance manages the event registry —
 * prevents duplicate state across the application.
 */
public class EventManager {

    // Singleton instance
    private static EventManager instance;

    // In-memory store: eventId -> Event
    private final Map<String, Event> eventRegistry;

    // Private constructor — prevents external instantiation
    private EventManager() {
        eventRegistry = new LinkedHashMap<>();
    }

    // Thread-safe lazy singleton
    public static synchronized EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }

    // Reset for testing purposes
    public static synchronized void resetInstance() {
        instance = null;
    }

    /**
     * Add a new event, checking for scheduling conflicts.
     */
    public void addEvent(Event event) throws EventConflictException {
        if (event == null) throw new IllegalArgumentException("Event cannot be null");
        if (eventRegistry.containsKey(event.getEventId())) {
            throw new EventConflictException("Event with ID " + event.getEventId() + " already exists");
        }

        // Check for time conflicts
        for (Event existing : eventRegistry.values()) {
            if (existing.overlaps(event)) {
                throw new EventConflictException(
                    String.format("Event '%s' conflicts with existing event '%s'",
                        event.getName(), existing.getName())
                );
            }
        }

        eventRegistry.put(event.getEventId(), event);
    }

    /**
     * Register an attendee to an event.
     */
    public boolean registerAttendee(String eventId, Attendee attendee)
            throws EventCapacityException, EventConflictException {

        Event event = getEventById(eventId);
        if (event == null) throw new IllegalArgumentException("Event not found: " + eventId);

        if (event.isFull()) {
            throw new EventCapacityException("Event '" + event.getName() + "' is at full capacity");
        }

        boolean registered = event.registerAttendee(attendee);
        if (!registered) {
            throw new EventConflictException("Attendee already registered or event not in SCHEDULED state");
        }
        return true;
    }

    /**
     * Cancel an event by ID.
     */
    public boolean cancelEvent(String eventId) {
        Event event = getEventById(eventId);
        if (event == null) return false;
        event.setStatus(Event.EventStatus.CANCELLED);
        return true;
    }

    /**
     * Get all events sorted by start time.
     */
    public List<Event> getAllEventsSorted() {
        return eventRegistry.values().stream()
                .sorted(Comparator.comparing(Event::getStartTime))
                .collect(Collectors.toList());
    }

    /**
     * Get events filtered by type (CONFERENCE, WORKSHOP, SEMINAR).
     */
    public List<Event> getEventsByType(String type) {
        return eventRegistry.values().stream()
                .filter(e -> e.getEventType().equalsIgnoreCase(type))
                .collect(Collectors.toList());
    }

    /**
     * Get events with available seats.
     */
    public List<Event> getAvailableEvents() {
        return eventRegistry.values().stream()
                .filter(e -> !e.isFull() && e.getStatus() == Event.EventStatus.SCHEDULED)
                .collect(Collectors.toList());
    }

    public Event getEventById(String eventId) {
        return eventRegistry.get(eventId);
    }

    public int getTotalEventCount() {
        return eventRegistry.size();
    }

    public void clearAll() {
        eventRegistry.clear();
    }
}
