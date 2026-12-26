package org.orm_project.integration;

import org.junit.jupiter.api.Test;
import org.orm_project.dto.request.CourseRequest;
import org.orm_project.dto.request.EnrollmentRequest;
import org.orm_project.dto.response.CourseResponse;
import org.orm_project.dto.response.EnrollmentResponse;
import org.orm_project.entity.enums.EnrollmentStatus;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EnrollmentIT extends BaseIntegrationTest {

    @Test
    void shouldEnrollStudentAndCancelEnrollment() throws Exception {
        CourseResponse course = postJson("/api/courses",
                new CourseRequest("Основы Java", "Описание", 20, LocalDate.now(), category.id(), teacher.id()),
                201, CourseResponse.class);

        EnrollmentResponse enrolled = postJson("/api/enrollments",
                new EnrollmentRequest(student.id(), course.id()),
                201, EnrollmentResponse.class);
        assertNotNull(enrolled.id());
        assertEquals(EnrollmentStatus.ACTIVE.name(), enrolled.status());

        EnrollmentResponse[] courseStudents = getJson(
                "/api/enrollments/course/" + course.id(), 200, EnrollmentResponse[].class);
        assertEquals(1, courseStudents.length);
        assertEquals(student.id(), courseStudents[0].user().id());

        postJson("/api/enrollments",
                new EnrollmentRequest(student.id(), course.id()),
                409, Void.class);

        EnrollmentResponse[] studentCourses = getJson(
                "/api/enrollments/student/" + student.id(), 200, EnrollmentResponse[].class);
        assertEquals(1, studentCourses.length);
        assertEquals(course.id(), studentCourses[0].course().id());

        EnrollmentResponse cancelled = putJson("/api/enrollments/cancel",
                new EnrollmentRequest(student.id(), course.id()),
                200, EnrollmentResponse.class);
        assertEquals(EnrollmentStatus.CANCELLED.name(), cancelled.status());

        EnrollmentResponse reEnrolled = postJson("/api/enrollments",
                new EnrollmentRequest(student.id(), course.id()),
                201, EnrollmentResponse.class);
        assertEquals(EnrollmentStatus.ACTIVE.name(), reEnrolled.status());
    }

    @Test
    void shouldReturn404WhenEnrollingToNonExistentCourse() throws Exception {
        postJson("/api/enrollments",
                new EnrollmentRequest(student.id(), 99999L),
                404, Void.class);
    }
}
