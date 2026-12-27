package com.sanaltemsilcim.gorev2_resource.notification.observer;

import java.util.List;

public class AnnouncementPublishedEvent {

    private final Long announcementId;
    private final Long courseOfferingId;
    private final String announcementType;
    private final String title;
    private final String content;
    private final List<Long> recipientUserIds;

    public AnnouncementPublishedEvent(
            Long announcementId,
            Long courseOfferingId,
            String announcementType,
            String title,
            String content,
            List<Long> recipientUserIds
    ) {
        this.announcementId = announcementId;
        this.courseOfferingId = courseOfferingId;
        this.announcementType = announcementType;
        this.title = title;
        this.content = content;
        this.recipientUserIds = recipientUserIds;
    }

    public Long getAnnouncementId() {
        return announcementId;
    }

    public Long getCourseOfferingId() {
        return courseOfferingId;
    }

    public String getAnnouncementType() {
        return announcementType;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public List<Long> getRecipientUserIds() {
        return recipientUserIds;
    }
}