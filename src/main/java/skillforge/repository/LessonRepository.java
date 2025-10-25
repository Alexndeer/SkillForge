package skillforge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import skillforge.model.CourseLesson;

import java.util.List;

public interface LessonRepository extends JpaRepository<CourseLesson, Long> {
    List<CourseLesson> findByCourseModuleIdOrderByOrderIdx(Long moduleId);
}
