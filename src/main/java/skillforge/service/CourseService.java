package skillforge.service;

import skillforge.model.Course;

import java.util.List;

public interface CourseService {
    Course create(Long instructorId, String title, String description, boolean published);

    Course update(Long courseId, Long actorUserId, String title, String description, Boolean published);

    void delete(Long courseId, Long actorUserId);

    Course getForViewer(Long courseId, Long viewerUserIdOrNull);

    List<Course> listPublished();

    List<Course> listByInstructor(Long instructorId);

}
