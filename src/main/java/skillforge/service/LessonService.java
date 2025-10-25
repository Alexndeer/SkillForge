package skillforge.service;

import skillforge.model.CourseLesson;

import java.util.List;

public interface LessonService {
    CourseLesson create(Long moduleId, Long actorUserId, String title, String content, Integer orderIdx);

    CourseLesson update(Long lessonId, Long actorUserId, String title, String content, Integer orderIdx);

    void delete(Long lessonId, Long actorUserId);

    List<CourseLesson> listByModule(Long moduleId, Long viewerUserIdOrNull);
}
