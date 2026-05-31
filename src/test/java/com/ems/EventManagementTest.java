package com.ems;

import com.ems.exception.EventCapacityException;
import com.ems.exception.EventConflictException;
import com.ems.factory.EventFactory;
import com.ems.exception.InvalidEventTypeException;
import com.ems.model.*;
import com.ems.service.EventManager;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Automated Test Suite for Event Management System.
 *
 * Covers: positive tests, negative tests, boundary conditions,
 * edge cases — exactly what you'd describe in an SDET interview.
 *
 * Test categories:
 *  - Event creation validation
 *  - Scheduling conflict detection
 *  - Attendee registration (capacity + duplicate)
 *  - Factory pattern
 *  - Singleton pattern
 *  - Polymorphism verification
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EventManagementTest {

    private EventManager manager;

    // Shared test data
    static final LocalDateTime T1_START = LocalDateTime.of(2024, 6, 1, 9, 0);
    static final LocalDateTime T1_END   = LocalDateTime.of(2024, 6, 1, 11, 0);
    static final LocalDateTime T2_START = LocalDateTime.of(2024, 6, 1, 12, 0);
    static final LocalDateTime T2_END   = LocalDateTime.of(2024, 6, 1, 14, 0);

    @BeforeEach
    void setUp() {
        EventManager.resetInstance();
        manager = EventManager.getInstance();
    }

    // ─────────────────────────────────────────────
    // EVENT CREATION TESTS
    // ─────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("Create conference with valid data")
    void testCreateConference_ValidData() {
        Conference conf = new Conference("E001", "Tech Summit",
                T1_START, T1_END, 100, "Cloud Computing", "Dr. Smith");

        assertEquals("E001", conf.getEventId());
        assertEquals("Tech Summit", conf.getName());
        assertEquals("CONFERENCE", conf.getEventType());
        assertEquals(100, conf.getCapacity());
        assertEquals("Cloud Computing", conf.getTopic());
        assertEquals(Event.EventStatus.SCHEDULED, conf.getStatus());
    }

    @Test
    @Order(2)
    @DisplayName("Create workshop with valid data")
    void testCreateWorkshop_ValidData() {
        Workshop ws = new Workshop("E002", "Java Workshop",
                T1_START, T1_END, 30, "INTERMEDIATE", true);

        assertEquals("WORKSHOP", ws.getEventType());
        assertEquals("INTERMEDIATE", ws.getSkillLevel());
        assertTrue(ws.isMaterialsProvided());
    }

    @Test
    @Order(3)
    @DisplayName("Event creation fails with null event ID")
    void testCreateEvent_NullId_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Conference(null, "Test", T1_START, T1_END, 50, "Topic", "Speaker")
        );
    }

    @Test
    @Order(4)
    @DisplayName("Event creation fails when end time is before start time")
    void testCreateEvent_EndBeforeStart_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Conference("E003", "Bad Event", T1_END, T1_START, 50, "Topic", "Speaker")
        );
    }

    @Test
    @Order(5)
    @DisplayName("Event creation fails with zero capacity — boundary test")
    void testCreateEvent_ZeroCapacity_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Workshop("E004", "Zero Cap", T1_START, T1_END, 0, "BEGINNER", false)
        );
    }

    @Test
    @Order(6)
    @DisplayName("Event creation succeeds with capacity of 1 — boundary test")
    void testCreateEvent_CapacityOne_Succeeds() {
        assertDoesNotThrow(() ->
            new Seminar("E005", "Solo Seminar", T1_START, T1_END, 1, "Solo Speaker", false)
        );
    }

    // ─────────────────────────────────────────────
    // SCHEDULING CONFLICT TESTS
    // ─────────────────────────────────────────────

    @Test
    @Order(7)
    @DisplayName("Adding non-overlapping events succeeds")
    void testAddEvent_NoConflict_Succeeds() {
        Conference c1 = new Conference("E001", "Event A", T1_START, T1_END, 50, "T", "S");
        Conference c2 = new Conference("E002", "Event B", T2_START, T2_END, 50, "T", "S");

        assertDoesNotThrow(() -> {
            manager.addEvent(c1);
            manager.addEvent(c2);
        });
        assertEquals(2, manager.getTotalEventCount());
    }

    @Test
    @Order(8)
    @DisplayName("Adding overlapping events throws EventConflictException")
    void testAddEvent_Overlap_ThrowsConflict() {
        Conference c1 = new Conference("E001", "Event A",
                T1_START, T1_END, 50, "T", "S");
        // Starts during E001
        Conference c2 = new Conference("E002", "Event B",
                T1_START.plusMinutes(30), T1_END.plusHours(1), 50, "T", "S");

        assertDoesNotThrow(() -> manager.addEvent(c1));
        assertThrows(EventConflictException.class, () -> manager.addEvent(c2));
    }

    @Test
    @Order(9)
    @DisplayName("Duplicate event ID throws EventConflictException")
    void testAddEvent_DuplicateId_ThrowsConflict() {
        Conference c1 = new Conference("E001", "Event A", T1_START, T1_END, 50, "T", "S");
        Conference c2 = new Conference("E001", "Event B", T2_START, T2_END, 50, "T", "S");

        assertDoesNotThrow(() -> manager.addEvent(c1));
        assertThrows(EventConflictException.class, () -> manager.addEvent(c2));
    }

    // ─────────────────────────────────────────────
    // ATTENDEE REGISTRATION TESTS
    // ─────────────────────────────────────────────

    @Test
    @Order(10)
    @DisplayName("Register attendee to event with available capacity")
    void testRegisterAttendee_Success() throws Exception {
        Conference conf = new Conference("E001", "Summit", T1_START, T1_END, 50, "T", "S");
        manager.addEvent(conf);

        Attendee a = new Attendee("A001", "Rishith", "rishith@test.com", "9999999999");
        assertTrue(manager.registerAttendee("E001", a));
        assertEquals(1, manager.getEventById("E001").getRegisteredCount());
    }

    @Test
    @Order(11)
    @DisplayName("Register same attendee twice throws EventConflictException")
    void testRegisterAttendee_Duplicate_ThrowsConflict() throws Exception {
        Conference conf = new Conference("E001", "Summit", T1_START, T1_END, 50, "T", "S");
        manager.addEvent(conf);

        Attendee a = new Attendee("A001", "Rishith", "rishith@test.com", "9999999999");
        manager.registerAttendee("E001", a);

        assertThrows(EventConflictException.class, () ->
            manager.registerAttendee("E001", a)
        );
    }

    @Test
    @Order(12)
    @DisplayName("Register attendee when event is full throws EventCapacityException — boundary")
    void testRegisterAttendee_FullCapacity_ThrowsCapacityException() throws Exception {
        // Capacity of 1 — boundary condition test
        Conference conf = new Conference("E001", "Tiny Event", T1_START, T1_END, 1, "T", "S");
        manager.addEvent(conf);

        Attendee a1 = new Attendee("A001", "Alice", "alice@test.com", "111");
        Attendee a2 = new Attendee("A002", "Bob",   "bob@test.com",   "222");

        manager.registerAttendee("E001", a1);

        assertThrows(EventCapacityException.class, () ->
            manager.registerAttendee("E001", a2)
        );
    }

    @Test
    @Order(13)
    @DisplayName("Remove attendee from event")
    void testRemoveAttendee_Success() throws Exception {
        Conference conf = new Conference("E001", "Summit", T1_START, T1_END, 50, "T", "S");
        manager.addEvent(conf);

        Attendee a = new Attendee("A001", "Rishith", "rishith@test.com", "9999");
        manager.registerAttendee("E001", a);
        assertEquals(1, conf.getRegisteredCount());

        conf.removeAttendee("rishith@test.com");
        assertEquals(0, conf.getRegisteredCount());
    }

    // ─────────────────────────────────────────────
    // FACTORY PATTERN TESTS
    // ─────────────────────────────────────────────

    @Test
    @Order(14)
    @DisplayName("Factory creates correct event types")
    void testFactory_CreatesCorrectType() {
        Map<String, String> params = Map.of("name", "Factory Conf", "topic", "AI", "speaker", "Dr. X");
        Event event = EventFactory.createEvent("CONFERENCE", "E001", T1_START, T1_END, 100, params);

        assertInstanceOf(Conference.class, event);
        assertEquals("CONFERENCE", event.getEventType());
    }

    @Test
    @Order(15)
    @DisplayName("Factory throws exception for unknown event type")
    void testFactory_UnknownType_ThrowsException() {
        assertThrows(InvalidEventTypeException.class, () ->
            EventFactory.createEvent("HACKATHON", "E001", T1_START, T1_END, 50, Map.of())
        );
    }

    // ─────────────────────────────────────────────
    // SINGLETON PATTERN TEST
    // ─────────────────────────────────────────────

    @Test
    @Order(16)
    @DisplayName("EventManager is a Singleton — same instance returned")
    void testSingleton_SameInstance() {
        EventManager m1 = EventManager.getInstance();
        EventManager m2 = EventManager.getInstance();
        assertSame(m1, m2, "Both references should point to the same instance");
    }

    // ─────────────────────────────────────────────
    // POLYMORPHISM TEST
    // ─────────────────────────────────────────────

    @Test
    @Order(17)
    @DisplayName("Polymorphism — getEventType() returns correct type per subclass")
    void testPolymorphism_EventType() {
        Event conf = new Conference("E1", "C", T1_START, T1_END, 10, "T", "S");
        Event ws   = new Workshop("E2", "W",   T1_START, T1_END, 10, "BEG", false);
        Event sem  = new Seminar("E3", "S",    T1_START, T1_END, 10, "P", true);

        assertEquals("CONFERENCE", conf.getEventType());
        assertEquals("WORKSHOP",   ws.getEventType());
        assertEquals("SEMINAR",    sem.getEventType());
    }

    // ─────────────────────────────────────────────
    // CANCEL & QUERY TESTS
    // ─────────────────────────────────────────────

    @Test
    @Order(18)
    @DisplayName("Cancel event changes status to CANCELLED")
    void testCancelEvent() throws Exception {
        Conference conf = new Conference("E001", "Summit", T1_START, T1_END, 50, "T", "S");
        manager.addEvent(conf);

        assertTrue(manager.cancelEvent("E001"));
        assertEquals(Event.EventStatus.CANCELLED, manager.getEventById("E001").getStatus());
    }

    @Test
    @Order(19)
    @DisplayName("Get available events excludes full and cancelled events")
    void testGetAvailableEvents() throws Exception {
        Conference full      = new Conference("E001", "Full",      T1_START, T1_END, 1,  "T", "S");
        Conference available = new Conference("E002", "Available", T2_START, T2_END, 50, "T", "S");
        manager.addEvent(full);
        manager.addEvent(available);

        Attendee a = new Attendee("A001", "Alice", "alice@test.com", "111");
        manager.registerAttendee("E001", a);

        List<Event> avail = manager.getAvailableEvents();
        assertEquals(1, avail.size());
        assertEquals("E002", avail.get(0).getEventId());
    }

    @Test
    @Order(20)
    @DisplayName("Attendee with invalid email throws exception")
    void testAttendee_InvalidEmail_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
            new Attendee("A001", "Rishith", "not-an-email", "9999")
        );
    }
}
