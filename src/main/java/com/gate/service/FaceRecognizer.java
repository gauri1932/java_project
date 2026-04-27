package com.gate.service;

import com.gate.entity.AuthorizedPerson;

/**
 * Interface defining the contract for a facial recognition service.
 * Demonstrates Abstraction.
 */
public interface FaceRecognizer {
    /**
     * Checks if the given face feature corresponds to an authorized person.
     * @param query The encoded face array.
     * @return The AuthorizedPerson if recognized, null otherwise.
     */
    AuthorizedPerson recognize(double[] query);
}
