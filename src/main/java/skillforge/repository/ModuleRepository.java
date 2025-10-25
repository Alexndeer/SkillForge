package skillforge.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import skillforge.model.CourseModule;

import java.util.List;

public interface ModuleRepository extends JpaRepository<CourseModule, Long> {
    List<CourseModule> findByCourseIdOrderByOrderIdx(Long courseId);
}
