package skillforge.service;

import skillforge.model.CourseModule;

import java.util.List;

public interface ModuleService {
    CourseModule create(Long courseId, Long actorUserId, String title, Integer orderIdx);

    CourseModule update(Long moduleId, Long actorUserId, String title, Integer orderIdx);

    void delete(Long moduleId, Long actorUserId);

    List<CourseModule> listByCourse(Long courseId, Long viewerUserIdOrNull);
}
