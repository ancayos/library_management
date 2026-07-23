package com.library.loan.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MemberTest {

    @Test
    @DisplayName("Creates an active member with valid data")
    void constructor_validData_createsActiveMember() {
        // Arrange
        String memberId = "M-001";
        String name = "Ada Lovelace";

        // Act
        Member member = new Member(memberId, name);

        // Assert
        assertEquals(memberId, member.getMemberId());
        assertEquals(name, member.getName());
        assertTrue(member.isActive());
    }

    @Test
    @DisplayName("Rejects a null member id")
    void constructor_nullMemberId_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class, () -> new Member(null, "Ada Lovelace"));
    }

    @Test
    @DisplayName("Rejects a blank member id")
    void constructor_blankMemberId_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class, () -> new Member("   ", "Ada Lovelace"));
    }

    @Test
    @DisplayName("Rejects a null name")
    void constructor_nullName_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class, () -> new Member("M-001", null));
    }

    @Test
    @DisplayName("Rejects a blank name")
    void constructor_blankName_throwsIllegalArgumentException() {
        // Arrange / Act / Assert
        assertThrows(IllegalArgumentException.class, () -> new Member("M-001", "   "));
    }

    @Test
    @DisplayName("Deactivating a member sets active to false")
    void deactivate_activeMember_setsInactive() {
        // Arrange
        Member member = new Member("M-001", "Ada Lovelace");

        // Act
        member.deactivate();

        // Assert
        assertFalse(member.isActive());
    }

    @Test
    @DisplayName("Activating a previously deactivated member sets active to true")
    void activate_inactiveMember_setsActive() {
        // Arrange
        Member member = new Member("M-001", "Ada Lovelace");
        member.deactivate();

        // Act
        member.activate();

        // Assert
        assertTrue(member.isActive());
    }
}
