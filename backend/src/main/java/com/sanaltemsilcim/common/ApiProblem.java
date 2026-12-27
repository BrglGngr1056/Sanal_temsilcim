package com.sanaltemsilcim.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class ApiProblem {
    private ApiProblem() {}
    public static ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "Bu işlem için yetkiniz yok.");
    }
    public static ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Kayıt bulunamadı.");
    }
    public static ResponseStatusException invalid(String mesaj) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, mesaj);
    }
    public static ResponseStatusException conflict(String mesaj) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mesaj);
    }
}
