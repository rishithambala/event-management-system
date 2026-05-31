package com.ems.model;

/**
 * Attendee model — demonstrates Encapsulation.
 */
public class Attendee {

    private String attendeeId;
    private String name;
    private String email;
    private String phone;

    public Attendee(String attendeeId, String name, String email, String phone) {
        if (attendeeId == null || attendeeId.isEmpty()) throw new IllegalArgumentException("Attendee ID required");
        if (name == null || name.isEmpty())             throw new IllegalArgumentException("Name required");
        if (email == null || !email.contains("@"))      throw new IllegalArgumentException("Valid email required");
        this.attendeeId = attendeeId;
        this.name       = name;
        this.email      = email;
        this.phone      = phone;
    }

    public String getAttendeeId() { return attendeeId; }
    public String getName()       { return name; }
    public String getEmail()      { return email; }
    public String getPhone()      { return phone; }

    @Override
    public String toString() {
        return String.format("Attendee[%s | %s | %s]", attendeeId, name, email);
    }
}
