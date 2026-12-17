package com.campus.esports.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.Instant;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Abstract base entity representing any eligible competitor (individual or team)
 * in campus esports tournaments. Enforces common identity, contact validation,
 * and polymorphic eligibility checks.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = SoloPlayer.class, name = "SOLO"),
    @JsonSubTypes.Type(value = Squad.class, name = "SQUAD")
})
public abstract class Participant {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private String id;
    private String name;
    private String contactEmail;
    private String department;
    private Instant registeredAt;

    /**
     * Default constructor required for Jackson polymorphic deserialization.
     */
    protected Participant() {
    }

    /**
     * Constructs and validates a participant record.
     *
     * @param id           unique participant identifier
     * @param name         display name of the player or squad
     * @param contactEmail valid campus or personal contact email
     * @param department   academic department (e.g., CSE, ECE, Mechanical)
     * @param registeredAt registration timestamp
     */
    protected Participant(String id, String name, String contactEmail, String department, Instant registeredAt) {
        setId(id);
        setName(name);
        setContactEmail(contactEmail);
        setDepartment(department);
        setRegisteredAt(registeredAt != null ? registeredAt : Instant.now());
    }

    /**
     * Returns the polymorphic participant discriminator (e.g., {@code SOLO} or {@code SQUAD}).
     *
     * @return participant type identifier
     */
    @JsonIgnore
    public abstract String getParticipantType();

    /**
     * Returns the active number of human players on this participant's roster.
     *
     * @return roster size count
     */
    @JsonIgnore
    public abstract int getRosterSize();

    /**
     * Validates subtype-specific tournament eligibility rules.
     *
     * @throws IllegalArgumentException if eligibility criteria are not met
     */
    public abstract void validateEligibility();

    /**
     * Returns the unique participant identifier.
     *
     * @return participant id
     */
    public String getId() {
        return id;
    }

    /**
     * Sets and validates the participant identifier.
     *
     * @param id non-blank identifier
     */
    public final void setId(String id) {
        this.id = requireNonBlank(id, "Participant ID must not be blank.");
    }

    /**
     * Returns the display name of the participant.
     *
     * @return participant display name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets and validates the participant display name.
     *
     * @param name non-blank display name
     */
    public final void setName(String name) {
        this.name = requireNonBlank(name, "Participant name must not be blank.");
    }

    /**
     * Returns the verified contact email.
     *
     * @return contact email address
     */
    public String getContactEmail() {
        return contactEmail;
    }

    /**
     * Sets and validates the contact email format.
     *
     * @param contactEmail valid email address
     */
    public final void setContactEmail(String contactEmail) {
        String trimmed = requireNonBlank(contactEmail, "Contact email must not be blank.");
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Contact email must be a valid email address: " + contactEmail);
        }
        this.contactEmail = trimmed;
    }

    /**
     * Returns the academic department.
     *
     * @return department name
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Sets and validates the academic department.
     *
     * @param department non-blank department name
     */
    public final void setDepartment(String department) {
        this.department = requireNonBlank(department, "Department must not be blank.");
    }

    /**
     * Returns the registration timestamp.
     *
     * @return instant of registration
     */
    public Instant getRegisteredAt() {
        return registeredAt;
    }

    /**
     * Sets and validates the registration timestamp.
     *
     * @param registeredAt non-null registration timestamp
     */
    public final void setRegisteredAt(Instant registeredAt) {
        this.registeredAt = Objects.requireNonNull(registeredAt, "Registration timestamp must not be null.");
    }

    /**
     * Validates that a string value is non-null and non-blank.
     *
     * @param value   input string
     * @param message exception message on failure
     * @return trimmed non-blank string
     */
    protected static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
