package skillforge.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skillforge.model.Course;
import skillforge.model.CourseModule;
import skillforge.repository.CourseRepository;
import skillforge.repository.ModuleRepository;
import static skillforge.service.util.SecurityUtils.assertCourseOwner;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ModuleServiceImpl implements ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final CourseService courseService;

    @Override
    public CourseModule create(Long courseId, Long actorUserId, String title, Integer orderIdx) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course not found " + courseId));
        assertCourseOwner(course, actorUserId);

        CourseModule courseModule = CourseModule.builder()
                .course(course)
                .title(title)
                .orderIdx(orderIdx)
                .build();

        return moduleRepository.save(courseModule);
    }

    @Override
    public CourseModule update(Long moduleId, Long actorUserId, String title, Integer orderIdx) {
        CourseModule courseModule = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Module not found " + moduleId));

        Course course = courseModule.getCourse();
        assertCourseOwner(course, actorUserId);

        if (title != null) courseModule.setTitle(title);
        if (orderIdx != null) courseModule.setOrderIdx(orderIdx);

        return moduleRepository.save(courseModule);
    }

    @Override
    public void delete(Long moduleId, Long actorUserId) {
        CourseModule courseModule = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new EntityNotFoundException("Module not found " + moduleId));

        Course course = courseModule.getCourse();
        assertCourseOwner(course, actorUserId);

        moduleRepository.delete(courseModule);
    }

    //Метод возвращает список модулей курса, если курс доступен тому, кто его запрашивает.
    @Override
    @Transactional(readOnly = true)
    public List<CourseModule> listByCourse(Long courseId, Long viewerUserIdOrNull) {
        Course course = courseService.getForViewer(courseId, viewerUserIdOrNull);

        return moduleRepository.findByCourseIdOrderByOrderIdx(course.getId());
    }
}
