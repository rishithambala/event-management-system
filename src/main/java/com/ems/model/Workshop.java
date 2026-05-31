package com.ems.model;
import java.time.LocalDateTime;
public class Workshop extends Event {
    private String skillLevel;
    private boolean materialsProvided;
    public Workshop(String eventId, String name, LocalDateTime start, LocalDateTime end, int capacity, String skillLevel, boolean materialsProvided) {
        super(eventId, name, start, end, capacity);
        this.skillLevel = skillLevel;
        this.materialsProvided = materialsProvided;
    }
    @Override public String getEventType() { return "WORKSHOP"; }
    @Override public String getDescription() { return super.getDescription() + String.format(" | Level: %s | Materials: %s", skillLevel, materialsProvided ? "Yes" : "No"); }
    public String getSkillLevel() { return skillLevel; }
    public boolean isMaterialsProvided() { return materialsProvided; }
}
