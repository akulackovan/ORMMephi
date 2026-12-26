package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.QuizRequest;
import org.orm_project.dto.response.QuizResponse;
import org.orm_project.entity.Module;
import org.orm_project.entity.Quiz;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.ModuleRepository;
import org.orm_project.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {

    private final QuizRepository quizRepository;
    private final ModuleRepository moduleRepository;

    @Transactional
    public QuizResponse createQuiz(QuizRequest request) {
        Module module = moduleRepository.findById(request.moduleId())
                .orElseThrow(() -> new ResourceNotFoundException("Module not found with id: " + request.moduleId()));

        if (quizRepository.findByModuleId(request.moduleId()).isPresent()) {
            throw new BusinessLogicException("Module already has a quiz");
        }

        Quiz quiz = new Quiz();
        quiz.setModule(module);
        quiz.setTitle(request.title());
        quiz.setTimeLimit(request.timeLimit());

        Quiz savedQuiz = quizRepository.save(quiz);

        return DtoMapper.toQuizResponse(savedQuiz);
    }

    public QuizResponse getQuizById(Long id) {

        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));

        return DtoMapper.toQuizResponse(quiz);
    }

    public QuizResponse getQuizByModuleId(Long moduleId) {

        if (!moduleRepository.existsById(moduleId)) {
            throw new ResourceNotFoundException("Module not found with id: " + moduleId);
        }

        Quiz quiz = quizRepository.findByModuleId(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found for module with id: " + moduleId));

        return DtoMapper.toQuizResponse(quiz);
    }

    @Transactional
    public void deleteQuiz(Long id) {

        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));

        quizRepository.delete(quiz);
    }

    @Transactional
    public QuizResponse updateQuiz(Long id, QuizRequest request) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + id));

        quiz.setTitle(request.title());
        quiz.setTimeLimit(request.timeLimit());

        return DtoMapper.toQuizResponse(quizRepository.save(quiz));
    }

}
