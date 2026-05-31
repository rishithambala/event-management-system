package com.ems.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all event types.
 * Demonstrates: Abstraction, Encapsulation
 */
public abstract class Event {

    private String eventId;
    private String name;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int capacity;
    private List<Attendee> attendees;
    private EventStatus status;

    public Event(String eventId, String name, LocalDateTime startTime, LocalDateTime endTime, int capacity) {
        if (eventId == null || eventId.isEmpty()) throw new IllegalArgumentException("Event ID cannot be null or empty");
        if (name == null || name.isEmpty())    throw new IllegalArgumentException("Event name cannot be null or empty");
        if (startTime == null || endTime == null) throw new IllegalArgumentException("Start/end time cannot be null");
        if (!endTime.isAfter(startTime))       throw new IllegalArgumentException("End time must be after start time");
        if (capacity <= 0)                     throw new IllegalArgumentException("Capacity must be positive");

        this.eventId   = eventId;
        this.name      = name;
        this.startTime = startTime;
        this.endTime   = endTime;
        this.capacity  = capacity;
        this.attendees = new ArrayList<>();
        this.status    = EventStatus.SCHEDULED;
    }

    // Abstract method — each subclass defines its own type label
    public abstract String getEventType();

    // Polymorphic method — subclasses can override for custom descriptions
    public String getDescription() {
        return String.format("[%s] %s | %s to %s | Capacity: %d",
                getEventType(), name, startTime, endTime, capacity);
    }

    public boolean registerAttendee(Attendee attendee) {
        if (attendee == null) throw new IllegalArgumentException("Attendee cannot be null");
        if (status != EventStatus.SCHEDULED) return false;
        if (attendees.size() >= capacity) return false;
        if (attendees.stream().anyMatch(a -> a.getEmail().equals(attendee.getEmail()))) return false;
        attendees.add(attendee);
        return true;
    }

    public boolean removeAttendee(String email) {
        return attendees.removeIf(a -> a.getEmail().equals(email));
    }

    public boolean overlaps(Event other) {
        return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);
    }

    public boolean isFull() { return attendees.size() >= capacity; }

    // Getters
    public String getEventId()          { return eventId; }
    public String getName()             { return name; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime()   { return endTime; }
    public int getCapacity()            { return capacity; }
    public int getRegisteredCount()     { return attendees.size(); }
    public List<Attendee> getAttendees(){ return new ArrayList<>(attendees); }
    public EventStatus getStatus()      { return status; }
    public void setStatus(EventStatus s){ this.status = s; }

    public enum EventStatus { SCHEDULED, ONGOING, COMPLETED, CANCELLED }
}
