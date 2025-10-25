package skillforge.service.util;

import skillforge.model.Course;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static void assertCourseOwner(Course course, Long actorUserId) {
        Long ownerId = course.getInstructor() != null ? course.getInstructor().getId() : null;
        if (ownerId == null || !ownerId.equals(actorUserId)) {
            throw new SecurityException("ТЫ ШМЕГМА ПРОБИТАЯ ИДИ НАХУЙ ОТСЮДА");
        }
    }
}
