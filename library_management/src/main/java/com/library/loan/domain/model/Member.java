package com.library.loan.domain.model;

/**
 * Pure domain entity representing a library member who can request
 * book loans. A member can be deactivated (e.g. suspended) which
 * blocks new loan requests, enforced by the domain service.
 */
public class Member {

    private final String memberId;
    private final String name;
    private boolean active;

    public Member(String memberId, String name) {
        if (memberId == null) {
            throw new IllegalArgumentException("Member id must not be null");
        }
        if (memberId.isBlank()) {
            throw new IllegalArgumentException("Member id must not be blank");
        }
        if (name == null) {
            throw new IllegalArgumentException("Member name must not be null");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Member name must not be blank");
        }

        this.memberId = memberId;
        this.name = name;
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public boolean isActive() {
        return active;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }
}
