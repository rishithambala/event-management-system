package com.ems.model;
import java.time.LocalDateTime;
public class Conference extends Event {
    private String topic;
    private String speaker;
    public Conference(String eventId, String name, LocalDateTime start, LocalDateTime end, int capacity, String topic, String speaker) {
        super(eventId, name, start, end, capacity);
        this.topic = topic;
        this.speaker = speaker;
    }
    @Override public String getEventType() { return "CONFERENCE"; }
    @Override public String getDescription() { return super.getDescription() + String.format(" | Topic: %s | Speaker: %s", topic, speaker); }
    public String getTopic() { return topic; }
    public String getSpeaker() { return speaker; }
}
