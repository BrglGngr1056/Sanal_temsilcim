package com.sanaltemsilcim.common;

public class CourseEvent {
    private long olayId;

    public CourseEvent() {}

    public CourseEvent(long olayId) {
        this.olayId = olayId;
    }

    public long getOlayId() {
        return olayId;
    }

    public void setOlayId(long olayId) {
        this.olayId = olayId;
    }
}
