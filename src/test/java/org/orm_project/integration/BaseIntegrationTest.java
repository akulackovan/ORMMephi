package org.orm_project.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.orm_project.dto.request.CategoryRequest;
import org.orm_project.dto.request.UserRequest;
import org.orm_project.dto.response.CategoryResponse;
import org.orm_project.dto.response.UserResponse;
import org.orm_project.entity.enums.Role;
import org.orm_project.repository.*;
import org.orm_project.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected ObjectMapper objectMapper;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    protected UserService userService;
    @Autowired
    protected CategoryService categoryService;
    @Autowired
    protected CourseRepository courseRepository;
    @Autowired
    protected SubmissionRepository submissionRepository;
    @Autowired
    protected EnrollmentRepository enrollmentRepository;
    @Autowired
    protected LessonRepository lessonRepository;
    @Autowired
    protected ModuleRepository moduleRepository;

    protected UserResponse teacher;
    protected UserResponse teacher1;
    protected UserResponse student;
    protected CategoryResponse category;

    @BeforeEach
    void baseSetUp() {
        jdbcTemplate.execute("""
        TRUNCATE TABLE 
            quiz_submissions, submissions, enrollments, answer_options, 
            questions, quizzes, assignments, lessons, modules, 
            courses, categories, profiles, users 
        RESTART IDENTITY CASCADE
        """);

        teacher = userService.createUser(
                new UserRequest("Иван", "teacher@test.com", Role.TEACHER, "Преподаватель", null));
        teacher1 = userService.createUser(
                new UserRequest("Екатерина", "teacher1@test.com", Role.TEACHER, "Преподаватель", null));
        student = userService.createUser(new UserRequest("Анна", "student@test.com", Role.STUDENT, "Студент", null));
        category = categoryService.createCategory(new CategoryRequest("Backend Development"));
    }

    protected <T> T postJson(String url, Object body, int expectedStatus, Class<T> responseType) throws Exception {
        String json = mockMvc.perform(
                        post(url).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is(expectedStatus)).andReturn().getResponse().getContentAsString();
        return responseType == Void.class ? null : objectMapper.readValue(json, responseType);
    }

    protected <T> T putJson(String url, Object body, int expectedStatus, Class<T> responseType) throws Exception {
        String json = mockMvc.perform(
                        put(url).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is(expectedStatus)).andReturn().getResponse().getContentAsString();
        return responseType == Void.class ? null : objectMapper.readValue(json, responseType);
    }

    protected <T> T getJson(String url, int expectedStatus, Class<T> responseType) throws Exception {
        String json = mockMvc.perform(get(url)).andExpect(status().is(expectedStatus)).andReturn().getResponse()
                .getContentAsString();
        return responseType == Void.class ? null : objectMapper.readValue(json, responseType);
    }

    protected void deleteUrl(String url, int expectedStatus) throws Exception {
        mockMvc.perform(delete(url)).andExpect(status().is(expectedStatus));
    }

    protected <T> T patchJson(String url, Object body, int expectedStatus, Class<T> responseType) throws Exception {
        String json = mockMvc.perform(
                        patch(url).contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body)))
                .andExpect(status().is(expectedStatus)).andReturn().getResponse().getContentAsString();
        return responseType == Void.class ? null : objectMapper.readValue(json, responseType);
    }


}
