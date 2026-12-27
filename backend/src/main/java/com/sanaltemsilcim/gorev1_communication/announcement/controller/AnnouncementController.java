package com.sanaltemsilcim.gorev1_communication.announcement.controller;

import com.sanaltemsilcim.gorev1_communication.facade.CommunicationFacade;

import com.sanaltemsilcim.gorev1_communication.announcement.dto.AnnouncementResponse;
import com.sanaltemsilcim.gorev1_communication.announcement.dto.CreateAnnouncementRequest;
import com.sanaltemsilcim.gorev1_communication.announcement.dto.UpdateAnnouncementRequest;
import com.sanaltemsilcim.gorev1_communication.announcement.service.AnnouncementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class AnnouncementController {
    private final CommunicationFacade facade;

    private final AnnouncementService service;

    public AnnouncementController(AnnouncementService service,CommunicationFacade facade) {
        this.service = service;
        this.facade=facade;
    }

    @PostMapping("/announcements")
    public ResponseEntity<AnnouncementResponse> create(
            @Valid @RequestBody CreateAnnouncementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                // TASARIM KALIBI | Facade | Controller duyuru oluşturma işini CommunicationFacade üzerinden servise iletir.
                .body(facade.publishAnnouncement(request));
    }

    @GetMapping("/groups/{groupId}/announcements")
    public List<AnnouncementResponse> listByGroup(@PathVariable Long groupId) {
        return service.getAnnouncementsByGroup(groupId);
    }

    @GetMapping("/announcements/{id}")
    public AnnouncementResponse getById(@PathVariable Long id) {
        return service.getAnnouncementById(id);
    }

    @PutMapping("/announcements/{id}")
    public AnnouncementResponse update(@PathVariable Long id,
                                       @Valid @RequestBody UpdateAnnouncementRequest request) {
        return service.updateAnnouncement(id, request);
    }

    @DeleteMapping("/announcements/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteAnnouncement(id);
        return ResponseEntity.noContent().build();
    }
}
