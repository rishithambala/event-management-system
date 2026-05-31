package com.ems.model;
import java.time.LocalDateTime;
public class Seminar extends Event {
    private String presenter;
    private boolean isOnline;
    public Seminar(String eventId, String name, LocalDateTime start, LocalDateTime end, int capacity, String presenter, boolean isOnline) {
        super(eventId, name, start, end, capacity);
        this.presenter = presenter;
        this.isOnline = isOnline;
    }
    @Override public String getEventType() { return "SEMINAR"; }
    @Override public String getDescription() { return super.getDescription() + String.format(" | Presenter: %s | Mode: %s", presenter, isOnline ? "Online" : "In-Person"); }
    public String getPresenter() { return presenter; }
    public boolean isOnline() { return isOnline; }
}
