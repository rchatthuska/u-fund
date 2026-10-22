package com.ufund.api.ufundapi.controller;

import java.util.Map;

/**
 * Builds the JSON body every endpoint uses for messages and errors,
 * e.g. {"message": "Need not found"}, so the UI can always show
 * {@code err.error.message} to the user.
 *
 * @author Team 1A
 */
final class ApiMessage {

    private ApiMessage() {
    }

    /**
     * Wraps a message in a small JSON object.
     *
     * @param text the message to send back
     * @return a map that Spring turns into JSON
     */
    static Map<String, String> of(String text) {
        return Map.of("message", text);
    }
}
