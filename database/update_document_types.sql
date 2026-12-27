ALTER TABLE dokuman
    DROP CONSTRAINT dokuman_dokuman_tipi_check,
    ADD CONSTRAINT dokuman_dokuman_tipi_check
    CHECK (dokuman_tipi IN ('NORMAL','ANSWER_KEY','COURSE_NOTE','SLIDE','EXAM_QUESTION','LAB_SHEET','OTHER'));
