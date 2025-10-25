package skillforge.service;
import static skillforge.service.util.SecurityUtils.assertCourseOwner;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skillforge.model.Course;
import skillforge.model.User;
import skillforge.repository.CourseRepository;
import skillforge.repository.UserRepository;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    public Course create(Long instructorId, String title, String description, boolean published) {
        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new EntityNotFoundException("Instructor Not Found " + instructorId));

        Course newCourse = Course.builder()
                .instructor(instructor)
                .title(title)
                .description(description)
                .published(published)
                .build();

        return courseRepository.save(newCourse);
    }

    @Override
    public Course update(Long courseId, Long actorUserId, String title, String description, Boolean published) {
        Course updateCourse = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course Not Found " + courseId));

        assertCourseOwner(updateCourse, actorUserId);

        if (title != null) updateCourse.setTitle(title);
        if (description != null) updateCourse.setDescription(description);
        if (published != null) updateCourse.setPublished(published);

        return courseRepository.save(updateCourse);
    }

    @Override
    public void delete(Long courseId, Long actorUserId) {
        Course courseToDelete = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course Not Found " + courseId));

        assertCourseOwner(courseToDelete, actorUserId);
        courseRepository.delete(courseToDelete);
    }

    //Возвращаем курс, если он опубликован или его просматривает владелец
    @Override
    @Transactional(readOnly = true)
    public Course getForViewer(Long courseId, Long viewerUserIdOrNull) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course Not Found " + courseId));

        //Проверяем, является ли текущий пользователь владельцем курса
        boolean ownerView = viewerUserIdOrNull != null // Проверка авторизации
                && course.getInstructor() != null // Наличие препода у курса
                && viewerUserIdOrNull.equals(course.getInstructor().getId()); // Текущее Id совпадает с Преподом

        if (course.isPublished() || ownerView) {
            return course;
        }

        throw new EntityNotFoundException("ТЫ ЧЕРВЯЧОК ПОШЁЛ НАХУЙ");
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> listPublished() {
        return courseRepository.findByPublishedTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Course> listByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId);
    }

}
