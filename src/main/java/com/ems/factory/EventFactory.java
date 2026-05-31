package com.ems.factory;

import com.ems.model.*;
import com.ems.exception.InvalidEventTypeException;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Factory Pattern — creates Event objects without exposing creation logic.
 * Interviewers WILL ask: "What design pattern did you use and why?"
 *
 * Answer: "I used the Factory Pattern so the client code doesn't need to know
 * which concrete class to instantiate. Adding a new event type (e.g. Hackathon)
 * only requires adding a new case here — no change elsewhere."
 */
public class EventFactory {

    public static final String CONFERENCE = "CONFERENCE";
    public static final String WORKSHOP   = "WORKSHOP";
    public static final String SEMINAR    = "SEMINAR";

    /**
     * Creates an event based on type with provided parameters map.
     * Required keys: name, startTime, endTime, capacity
     * Optional keys depend on type (topic, speaker, skillLevel, etc.)
     */
    public static Event createEvent(String type, String eventId,
                                    LocalDateTime start, LocalDateTime end,
                                    int capacity, Map<String, String> params) {

        if (type == null) throw new InvalidEventTypeException("Event type cannot be null");

        switch (type.toUpperCase()) {
            case CONFERENCE:
                return new Conference(
                        eventId,
                        params.getOrDefault("name", "Unnamed Conference"),
                        start, end, capacity,
                        params.getOrDefault("topic", "General"),
                        params.getOrDefault("speaker", "TBD")
                );
            case WORKSHOP:
                return new Workshop(
                        eventId,
                        params.getOrDefault("name", "Unnamed Workshop"),
                        start, end, capacity,
                        params.getOrDefault("skillLevel", "BEGINNER"),
                        Boolean.parseBoolean(params.getOrDefault("materialsProvided", "false"))
                );
            case SEMINAR:
                return new Seminar(
                        eventId,
                        params.getOrDefault("name", "Unnamed Seminar"),
                        start, end, capacity,
                        params.getOrDefault("presenter", "TBD"),
                        Boolean.parseBoolean(params.getOrDefault("isOnline", "false"))
                );
            default:
                throw new InvalidEventTypeException("Unknown event type: " + type);
        }
    }
}
