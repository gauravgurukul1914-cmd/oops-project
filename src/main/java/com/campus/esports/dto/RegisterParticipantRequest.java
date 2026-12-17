package com.campus.esports.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Polymorphic sealed registration request contract dispatched via {@code type} ({@code SOLO} or {@code SQUAD}).
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
    @JsonSubTypes.Type(value = RegisterSoloPlayerRequest.class, name = "SOLO"),
    @JsonSubTypes.Type(value = RegisterSquadRequest.class, name = "SQUAD")
})
public sealed interface RegisterParticipantRequest
        permits RegisterSoloPlayerRequest, RegisterSquadRequest {

    /**
     * Returns the participant display name.
     *
     * @return name
     */
    String name();

    /**
     * Returns the contact email address.
     *
     * @return email
     */
    String contactEmail();

    /**
     * Returns the academic department.
     *
     * @return department
     */
    String department();
}
