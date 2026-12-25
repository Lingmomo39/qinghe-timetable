package com.qinghe.timetable

import com.qinghe.timetable.platform.UpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Test

class UpdateCheckerTest {
    @Test fun parseShortTag() {
        assertEquals("6.0.1", UpdateChecker.parseVersion("v6.0.1"))
    }
    @Test fun parseLongTagDropsBuildNumber() {
        assertEquals("6.1.0", UpdateChecker.parseVersion("v6.1.0.51"))
    }
    @Test fun parseFromName() {
        assertEquals("6.0.1", UpdateChecker.parseVersion("课程表 v6.0.1 (build 49)"))
    }
    @Test fun compareBasic() {
        assertEquals(1, UpdateChecker.compare("6.1.1", "6.1.0"))
        assertEquals(-1, UpdateChecker.compare("6.0.1", "6.0.2"))
        assertEquals(0, UpdateChecker.compare("6.0", "6.0.0"))
    }
}
