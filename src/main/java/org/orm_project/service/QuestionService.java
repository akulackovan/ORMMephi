package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.QuestionRequest;
import org.orm_project.dto.response.QuestionResponse;
import org.orm_project.entity.Question;
import org.orm_project.entity.Quiz;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.QuestionRepository;
import org.orm_project.repository.QuizRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final QuizRepository quizRepository;

    @Transactional
    public QuestionResponse createQuestion(QuestionRequest request) {

        Quiz quiz = quizRepository.findById(request.quizId())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found with id: " + request.quizId()));

        Question question = new Question();
        question.setQuiz(quiz);
        question.setText(request.text());
        question.setType(request.type());

        Question savedQuestion = questionRepository.save(question);

        return DtoMapper.toQuestionResponse(savedQuestion);
    }

    public List<QuestionResponse> getQuestionsByQuiz(Long quizId) {

        if (!quizRepository.existsById(quizId)) {
            throw new ResourceNotFoundException("Quiz not found with id: " + quizId);
        }

        return questionRepository.findByQuizId(quizId).stream().map(DtoMapper::toQuestionResponse).toList();
    }

    public QuestionResponse getQuestionById(Long id) {

        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + id));

        return DtoMapper.toQuestionResponse(question);
    }

    @Transactional
    public void deleteQuestion(Long id) {

        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + id));

        questionRepository.delete(question);
    }

    @Transactional
    public QuestionResponse updateQuestion(Long id, QuestionRequest request) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with id: " + id));

        question.setText(request.text());
        question.setType(request.type());

        return DtoMapper.toQuestionResponse(questionRepository.save(question));
    }

}
