package com.ems;

import com.ems.exception.EventCapacityException;
import com.ems.exception.EventConflictException;
import com.ems.factory.EventFactory;
import com.ems.model.*;
import com.ems.service.EventManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Interactive Console Demo — run this to manually demo the system.
 * Place this file in: src/main/java/com/ems/Demo.java
 */
public class Demo {

    static EventManager manager = EventManager.getInstance();
    static Scanner sc = new Scanner(System.in);
    static DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    static int eventCounter = 1;
    static int attendeeCounter = 1;

    public static void main(String[] args) {
        printBanner();
        seedSampleData();

        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> listAllEvents();
                case "2" -> addEvent();
                case "3" -> registerAttendee();
                case "4" -> viewEventDetails();
                case "5" -> cancelEvent();
                case "6" -> removeAttendee();
                case "7" -> runTestScenarios();
                case "0" -> { System.out.println("\n  Goodbye! 👋\n"); return; }
                default  -> System.out.println("  ❌ Invalid option. Try again.");
            }
        }
    }

    // ── MENU ─────────────────────────────────────────────────────────────

    static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║       EVENT MANAGEMENT SYSTEM — DEMO         ║");
        System.out.println("  ║       Rishith Ambala | SDET Interview         ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
        System.out.println();
    }

    static void printMenu() {
        System.out.println();
        System.out.println("  ┌─────────────────────────────────┐");
        System.out.println("  │           MAIN MENU             │");
        System.out.println("  ├─────────────────────────────────┤");
        System.out.println("  │  1. List all events             │");
        System.out.println("  │  2. Add new event               │");
        System.out.println("  │  3. Register attendee           │");
        System.out.println("  │  4. View event details          │");
        System.out.println("  │  5. Cancel event                │");
        System.out.println("  │  6. Remove attendee             │");
        System.out.println("  │  7. Run test scenarios          │");
        System.out.println("  │  0. Exit                        │");
        System.out.println("  └─────────────────────────────────┘");
        System.out.print("  Enter choice: ");
    }

    // ── 1. LIST EVENTS ────────────────────────────────────────────────────

    static void listAllEvents() {
        System.out.println("\n  ══ ALL EVENTS ══════════════════════════════");
        List<Event> events = manager.getAllEventsSorted();
        if (events.isEmpty()) {
            System.out.println("  No events found.");
            return;
        }
        System.out.printf("  %-6s %-28s %-12s %-8s %-12s%n",
                "ID", "Name", "Type", "Seats", "Status");
        System.out.println("  " + "─".repeat(70));
        for (Event e : events) {
            int avail = e.getCapacity() - e.getRegisteredCount();
            System.out.printf("  %-6s %-28s %-12s %2d/%-5d %-12s%n",
                    e.getEventId(),
                    truncate(e.getName(), 27),
                    e.getEventType(),
                    e.getRegisteredCount(), e.getCapacity(),
                    e.getStatus());
        }
        System.out.println("  " + "─".repeat(70));
        System.out.println("  Total: " + events.size() + " event(s)");
    }

    // ── 2. ADD EVENT ──────────────────────────────────────────────────────

    static void addEvent() {
        System.out.println("\n  ══ ADD NEW EVENT ════════════════════════════");

        System.out.print("  Event name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("  ❌ Name cannot be empty."); return; }

        System.out.println("  Type: 1=CONFERENCE  2=WORKSHOP  3=SEMINAR");
        System.out.print("  Choose type: ");
        String typeChoice = sc.nextLine().trim();
        String type = switch (typeChoice) {
            case "1" -> "CONFERENCE";
            case "2" -> "WORKSHOP";
            case "3" -> "SEMINAR";
            default  -> "";
        };
        if (type.isEmpty()) { System.out.println("  ❌ Invalid type."); return; }

        System.out.print("  Capacity: ");
        int cap;
        try { cap = Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("  ❌ Invalid number."); return; }
        if (cap < 1) { System.out.println("  ❌ Capacity must be at least 1."); return; }

        System.out.println("  Start time (dd-MM-yyyy HH:mm) e.g. 01-06-2024 09:00");
        System.out.print("  Start: ");
        LocalDateTime start;
        try { start = LocalDateTime.parse(sc.nextLine().trim(), fmt); }
        catch (Exception e) { System.out.println("  ❌ Invalid date format."); return; }

        System.out.print("  End:   ");
        LocalDateTime end;
        try { end = LocalDateTime.parse(sc.nextLine().trim(), fmt); }
        catch (Exception e) { System.out.println("  ❌ Invalid date format."); return; }

        if (!end.isAfter(start)) { System.out.println("  ❌ End must be after start."); return; }

        Map<String, String> params = new HashMap<>();
        params.put("name", name);

        if (type.equals("CONFERENCE")) {
            System.out.print("  Topic: ");   params.put("topic", sc.nextLine().trim());
            System.out.print("  Speaker: "); params.put("speaker", sc.nextLine().trim());
        } else if (type.equals("WORKSHOP")) {
            System.out.println("  Skill level: 1=BEGINNER  2=INTERMEDIATE  3=ADVANCED");
            System.out.print("  Choose: ");
            String sl = sc.nextLine().trim();
            params.put("skillLevel", sl.equals("2") ? "INTERMEDIATE" : sl.equals("3") ? "ADVANCED" : "BEGINNER");
            System.out.print("  Materials provided? (y/n): ");
            params.put("materialsProvided", sc.nextLine().trim().equalsIgnoreCase("y") ? "true" : "false");
        } else {
            System.out.print("  Presenter: "); params.put("presenter", sc.nextLine().trim());
            System.out.print("  Online? (y/n): ");
            params.put("isOnline", sc.nextLine().trim().equalsIgnoreCase("y") ? "true" : "false");
        }

        String id = "E" + String.format("%03d", eventCounter++);
        try {
            Event event = EventFactory.createEvent(type, id, start, end, cap, params);
            manager.addEvent(event);
            System.out.println("\n  ✅ Event created successfully!");
            System.out.println("     ID   : " + id);
            System.out.println("     Name : " + name);
            System.out.println("     Type : " + type);
            System.out.println("     Seats: " + cap);
        } catch (EventConflictException e) {
            System.out.println("\n  ❌ Conflict: " + e.getMessage());
        }
    }

    // ── 3. REGISTER ATTENDEE ──────────────────────────────────────────────

    static void registerAttendee() {
        System.out.println("\n  ══ REGISTER ATTENDEE ════════════════════════");
        listAllEvents();

        System.out.print("\n  Enter Event ID to register for: ");
        String eventId = sc.nextLine().trim().toUpperCase();
        Event event = manager.getEventById(eventId);
        if (event == null) { System.out.println("  ❌ Event not found."); return; }
        if (event.isFull()) { System.out.println("  ❌ Event is full (" + event.getCapacity() + "/" + event.getCapacity() + ")."); return; }
        if (event.getStatus() != Event.EventStatus.SCHEDULED) {
            System.out.println("  ❌ Event is " + event.getStatus() + " — cannot register."); return;
        }

        System.out.print("  Attendee name:  ");  String name  = sc.nextLine().trim();
        System.out.print("  Email address:  ");  String email = sc.nextLine().trim();
        System.out.print("  Phone number:   ");  String phone = sc.nextLine().trim();

        if (name.isEmpty() || !email.contains("@")) {
            System.out.println("  ❌ Invalid name or email."); return;
        }

        String attId = "A" + String.format("%03d", attendeeCounter++);
        try {
            Attendee attendee = new Attendee(attId, name, email, phone);
            manager.registerAttendee(eventId, attendee);
            System.out.println("\n  ✅ Registered successfully!");
            System.out.println("     Attendee : " + name);
            System.out.println("     Event    : " + event.getName());
            System.out.println("     Seats left: " + (event.getCapacity() - event.getRegisteredCount()));
        } catch (EventCapacityException e) {
            System.out.println("\n  ❌ " + e.getMessage());
        } catch (EventConflictException e) {
            System.out.println("\n  ❌ Already registered: " + e.getMessage());
        }
    }

    // ── 4. VIEW EVENT DETAILS ─────────────────────────────────────────────

    static void viewEventDetails() {
        System.out.println("\n  ══ EVENT DETAILS ════════════════════════════");
        listAllEvents();
        System.out.print("\n  Enter Event ID: ");
        String id = sc.nextLine().trim().toUpperCase();
        Event event = manager.getEventById(id);
        if (event == null) { System.out.println("  ❌ Event not found."); return; }

        System.out.println("\n  ┌─────────────────────────────────────────────");
        System.out.println("  │  " + event.getName());
        System.out.println("  ├─────────────────────────────────────────────");
        System.out.println("  │  ID       : " + event.getEventId());
        System.out.println("  │  Type     : " + event.getEventType());
        System.out.println("  │  Status   : " + event.getStatus());
        System.out.println("  │  Start    : " + event.getStartTime().format(fmt));
        System.out.println("  │  End      : " + event.getEndTime().format(fmt));
        System.out.println("  │  Capacity : " + event.getRegisteredCount() + " / " + event.getCapacity());
        System.out.println("  ├─────────────────────────────────────────────");
        System.out.println("  │  ATTENDEES (" + event.getRegisteredCount() + ")");
        if (event.getAttendees().isEmpty()) {
            System.out.println("  │  (none registered)");
        } else {
            for (Attendee a : event.getAttendees()) {
                System.out.println("  │  • " + a.getName() + " — " + a.getEmail());
            }
        }
        System.out.println("  └─────────────────────────────────────────────");
    }

    // ── 5. CANCEL EVENT ───────────────────────────────────────────────────

    static void cancelEvent() {
        System.out.println("\n  ══ CANCEL EVENT ═════════════════════════════");
        listAllEvents();
        System.out.print("\n  Enter Event ID to cancel: ");
        String id = sc.nextLine().trim().toUpperCase();
        Event event = manager.getEventById(id);
        if (event == null) { System.out.println("  ❌ Event not found."); return; }
        if (event.getStatus() == Event.EventStatus.CANCELLED) {
            System.out.println("  ❌ Already cancelled."); return;
        }
        System.out.print("  Confirm cancel '" + event.getName() + "'? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            manager.cancelEvent(id);
            System.out.println("  ✅ Event cancelled.");
        } else {
            System.out.println("  Cancelled — no changes made.");
        }
    }

    // ── 6. REMOVE ATTENDEE ────────────────────────────────────────────────

    static void removeAttendee() {
        System.out.println("\n  ══ REMOVE ATTENDEE ══════════════════════════");
        System.out.print("  Enter Event ID: ");
        String id = sc.nextLine().trim().toUpperCase();
        Event event = manager.getEventById(id);
        if (event == null) { System.out.println("  ❌ Event not found."); return; }
        if (event.getAttendees().isEmpty()) { System.out.println("  No attendees to remove."); return; }

        System.out.println("  Attendees:");
        event.getAttendees().forEach(a -> System.out.println("    • " + a.getName() + " — " + a.getEmail()));
        System.out.print("  Enter email to remove: ");
        String email = sc.nextLine().trim();
        boolean removed = event.removeAttendee(email);
        System.out.println(removed ? "  ✅ Attendee removed." : "  ❌ Email not found.");
    }

    // ── 7. TEST SCENARIOS ─────────────────────────────────────────────────

    static void runTestScenarios() {
        System.out.println("\n  ══ TEST SCENARIOS ═══════════════════════════");
        System.out.println("  These demonstrate the same logic your JUnit tests verify.\n");

        // Scenario 1: Conflict detection
        System.out.println("  [TEST 1] Scheduling conflict detection");
        try {
            Map<String,String> p = Map.of("name","Overlap Test","topic","T","speaker","S");
            Event existing = manager.getAllEventsSorted().get(0);
            Event conflict = EventFactory.createEvent("CONFERENCE","TEST1",
                    existing.getStartTime().plusMinutes(30),
                    existing.getEndTime().plusMinutes(60), 10, p);
            manager.addEvent(conflict);
            System.out.println("  ❌ FAIL — conflict should have been caught!");
        } catch (EventConflictException e) {
            System.out.println("  ✅ PASS — Conflict caught: " + e.getMessage());
        }

        // Scenario 2: Capacity enforcement
        System.out.println("\n  [TEST 2] Capacity enforcement (capacity=1 event)");
        try {
            Map<String,String> p = Map.of("name","Tiny Event","topic","T","speaker","S");
            Event tiny = EventFactory.createEvent("CONFERENCE","TCAP",
                    LocalDateTime.now().plusDays(10),
                    LocalDateTime.now().plusDays(10).plusHours(1), 1, p);
            manager.addEvent(tiny);
            manager.registerAttendee("TCAP", new Attendee("TX1","Alice","alice@t.com","111"));
            System.out.println("  ✅ First attendee registered.");
            manager.registerAttendee("TCAP", new Attendee("TX2","Bob","bob@t.com","222"));
            System.out.println("  ❌ FAIL — capacity exceeded should have been caught!");
        } catch (EventCapacityException e) {
            System.out.println("  ✅ PASS — Capacity enforced: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("  ❌ Unexpected: " + e.getMessage());
        }

        // Scenario 3: Duplicate attendee
        System.out.println("\n  [TEST 3] Duplicate attendee detection");
        try {
            Event e = manager.getAllEventsSorted().stream()
                    .filter(ev -> ev.getStatus() == Event.EventStatus.SCHEDULED && !ev.isFull())
                    .findFirst().orElse(null);
            if (e == null) { System.out.println("  ⚠ No available event found for test."); }
            else {
                Attendee dup = new Attendee("DUP1","DupUser","dup@test.com","000");
                manager.registerAttendee(e.getEventId(), dup);
                manager.registerAttendee(e.getEventId(), dup); // should fail
                System.out.println("  ❌ FAIL — duplicate should have been caught!");
            }
        } catch (EventConflictException ex) {
            System.out.println("  ✅ PASS — Duplicate caught: " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("  Note: " + ex.getMessage());
        }

        // Scenario 4: Singleton
        System.out.println("\n  [TEST 4] Singleton pattern");
        EventManager m1 = EventManager.getInstance();
        EventManager m2 = EventManager.getInstance();
        System.out.println(m1 == m2
                ? "  ✅ PASS — Same instance: " + System.identityHashCode(m1)
                : "  ❌ FAIL — Different instances!");

        System.out.println("\n  All scenarios complete. ══════════════════════");
    }

    // ── SEED ──────────────────────────────────────────────────────────────

    static void seedSampleData() {
        try {
            LocalDateTime base = LocalDateTime.now().withHour(9).withMinute(0).withSecond(0);

            Map<String,String> p1 = new HashMap<>();
            p1.put("name","Cloud Computing Summit"); p1.put("topic","AWS & Azure"); p1.put("speaker","Dr. Priya Sharma");
            Event e1 = EventFactory.createEvent("CONFERENCE","E001", base, base.plusHours(2), 50, p1);
            manager.addEvent(e1);
            manager.registerAttendee("E001", new Attendee("A001","Alice Thomas","alice@test.com","9876543210"));
            manager.registerAttendee("E001", new Attendee("A002","Bob Kumar","bob@test.com","9123456780"));

            Map<String,String> p2 = new HashMap<>();
            p2.put("name","Java OOP Workshop"); p2.put("skillLevel","INTERMEDIATE"); p2.put("materialsProvided","true");
            Event e2 = EventFactory.createEvent("WORKSHOP","E002", base.plusHours(3), base.plusHours(5), 20, p2);
            manager.addEvent(e2);
            manager.registerAttendee("E002", new Attendee("A003","Carol Singh","carol@test.com","9012345678"));

            Map<String,String> p3 = new HashMap<>();
            p3.put("name","Agile & DevOps Seminar"); p3.put("presenter","Rahul Mehta"); p3.put("isOnline","false");
            Event e3 = EventFactory.createEvent("SEMINAR","E003", base.plusHours(6), base.plusHours(8), 40, p3);
            manager.addEvent(e3);

            eventCounter = 4;
            attendeeCounter = 4;

            System.out.println("  ✅ Sample data loaded — 3 events, 3 attendees pre-registered.");
        } catch (Exception e) {
            System.out.println("  ⚠ Seed warning: " + e.getMessage());
        }
    }

    static String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}