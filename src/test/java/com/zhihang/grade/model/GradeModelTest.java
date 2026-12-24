package com.zhihang.grade.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradeModelTest {

    @Test
    void lockedGradeShowsReviewLabelAndTone() {
        GradeRow row = new GradeRow();
        row.setScore(88.5);
        row.setLocked(true);
        assertTrue(row.isLocked());
        assertEquals("已复核", row.getLockLabel());
        assertEquals("良好", row.getLevel());
    }

    @Test
    void gradeLogDistinguishesLockAndUnlock() {
        GradeLog lock = new GradeLog();
        lock.setActionType("LOCK");
        assertEquals("复核锁定", lock.getActionLabel());
        assertEquals("warning", lock.getActionTone());

        GradeLog unlock = new GradeLog();
        unlock.setActionType("UNLOCK");
        assertEquals("解锁", unlock.getActionLabel());
        assertEquals("success", unlock.getActionTone());
        assertFalse("LOCK".equals(unlock.getActionType()));
    }
}
