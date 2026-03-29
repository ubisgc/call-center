package dk.sgc.callcenter.adapter.in.rest.common;

import java.util.UUID;

public record ErrorResponse(String code, String message, UUID incidentId) {

    public ErrorResponse(String code, String message) {
        this(code, message, null);
    }
}
