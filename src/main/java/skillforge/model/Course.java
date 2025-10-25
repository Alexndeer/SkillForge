package skillforge.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(name = "courses", indexes =
        {@Index(name = "ix_courses_instructor", columnList = "instructor_id")})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private User instructor;

    @Column(name = "is_published", nullable = false)
    private boolean published = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMPTZ")
    private OffsetDateTime updatedAt;

}

final class SecurityUtils {

    private SecurityUtils() {} // утилитарный класс, приватный конструктор

    public static void assertCourseOwner(Course course, Long actorUserId) {
        Long ownerId = course.getInstructor() != null ? course.getInstructor().getId() : null;
        if (ownerId == null || !ownerId.equals(actorUserId)) {
            throw new SecurityException("Only the course owner can modify this resource");
        }
    }
}
