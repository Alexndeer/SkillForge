package skillforge.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skillforge.model.Course;
import skillforge.model.CourseLesson;
import skillforge.model.CourseModule;
import skillforge.repository.LessonRepository;
import skillforge.repository.ModuleRepository;

import java.util.List;

import static skillforge.service.util.SecurityUtils.assertCourseOwner;

@Service
@Transactional
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;
    private final ModuleService moduleService;

    @Override
    public CourseLesson create(Long moduleId, Long actorUserId, String title, String content, Integer orderIdx) {
        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Module not found: " + moduleId));

        Course course = module.getCourse();
        assertCourseOwner(course, actorUserId);

        CourseLesson courseLesson = CourseLesson.builder()
                .courseModule(module)
                .content(content)
                .orderIdx(orderIdx)
                .build();

        return lessonRepository.save(courseLesson);
    }

    @Override
    public CourseLesson update(Long lessonId, Long actorUserId, String title, String content, Integer orderIdx) {
        CourseLesson courseLesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + lessonId));

        Course course = courseLesson.getCourseModule().getCourse();
        assertCourseOwner(course, actorUserId);

        if (title != null) courseLesson.setTitle(title);
        if (content != null) courseLesson.setContent(content);
        if (orderIdx != null) courseLesson.setOrderIdx(orderIdx);

        return lessonRepository.save(courseLesson);
    }

    @Override
    public void delete(Long lessonId, Long actorUserId) {
        CourseLesson courseLesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + lessonId));

        Course course = courseLesson.getCourseModule().getCourse();
        assertCourseOwner(course, actorUserId);

        lessonRepository.delete(courseLesson);

    }

    @Override
    public List<CourseLesson> listByModule(Long moduleId, Long viewerUserIdOrNull) {
        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Module not found: " + moduleId));

        Course course = module.getCourse();
        moduleService.listByCourse(course.getId(), viewerUserIdOrNull); // проверка доступа через CourseService

        return lessonRepository.findByCourseModuleIdOrderByOrderIdx(moduleId);
    }
}
