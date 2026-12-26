package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.TagRequest;
import org.orm_project.dto.response.TagResponse;
import org.orm_project.entity.Course;
import org.orm_project.entity.Tag;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.DuplicateResourceException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.CourseRepository;
import org.orm_project.repository.TagRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TagService {

    private final TagRepository tagRepository;
    private final CourseRepository courseRepository;

    @Transactional
    public TagResponse createTag(TagRequest request) {

        if (tagRepository.findByName(request.name()).isPresent()) {
            throw new DuplicateResourceException("Tag with name " + request.name() + " already exists");
        }

        Tag tag = new Tag();
        tag.setName(request.name());

        Tag savedTag = tagRepository.save(tag);

        return DtoMapper.toTagResponse(savedTag);
    }

    public TagResponse getTagById(Long id) {

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + id));

        return DtoMapper.toTagResponse(tag);
    }

    public List<TagResponse> getAllTags() {

        return tagRepository.findAll().stream().map(DtoMapper::toTagResponse).toList();
    }

    @Transactional
    public TagResponse updateTag(Long id, TagRequest request) {

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + id));

        if (!tag.getName().equals(request.name()) && tagRepository.findByName(request.name()).isPresent()) {
            throw new DuplicateResourceException("Tag with name " + request.name() + " already exists");
        }

        tag.setName(request.name());

        return DtoMapper.toTagResponse(tag);
    }

    @Transactional
    public void deleteTag(Long id) {

        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + id));

        if (!tag.getCourses().isEmpty()) {
            throw new BusinessLogicException("Cannot delete tag that is assigned to courses");
        }

        tagRepository.delete(tag);
    }

    @Transactional
    public void addTagToCourse(Long courseId, Long tagId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + tagId));

        course.getTags().add(tag);
        courseRepository.save(course);
    }

    @Transactional
    public void removeTagFromCourse(Long courseId, Long tagId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found with id: " + tagId));

        course.getTags().remove(tag);
        courseRepository.save(course);
    }


}
