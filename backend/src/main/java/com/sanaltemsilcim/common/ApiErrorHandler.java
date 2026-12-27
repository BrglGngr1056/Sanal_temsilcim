package com.sanaltemsilcim.common;

import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Order(-100)
@RestControllerAdvice
public class ApiErrorHandler {
    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String,String>> problem(ResponseStatusException hata) {
        return ResponseEntity.status(hata.getStatusCode()).body(Map.of("error", hata.getReason()));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Map<String,String>> integrity() {
        return ResponseEntity.status(409).body(Map.of("error", "İşlem mevcut kayıtlarla veya veri kurallarıyla çakışıyor."));
    }
}
