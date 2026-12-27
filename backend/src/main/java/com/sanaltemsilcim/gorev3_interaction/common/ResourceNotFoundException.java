package com.sanaltemsilcim.gorev3_interaction.common;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Object id) {
        super("%s bulunamadı (id=%s)".formatted(resource, id));
    }
}
