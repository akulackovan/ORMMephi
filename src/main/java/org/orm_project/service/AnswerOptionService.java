package org.orm_project.service;

import lombok.RequiredArgsConstructor;
import org.orm_project.dto.request.AnswerOptionRequest;
import org.orm_project.dto.response.AnswerOptionResponse;
import org.orm_project.entity.AnswerOption;
import org.orm_project.entity.Question;
import org.orm_project.entity.enums.QuestionType;
import org.orm_project.exceptions.BusinessLogicException;
import org.orm_project.exceptions.ResourceNotFoundException;
import org.orm_project.mapper.DtoMapper;
import org.orm_project.repository.AnswerOptionRepository;
import org.orm_project.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnswerOptionService {

    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;

    @Transactional
    public AnswerOptionResponse createAnswerOption(AnswerOptionRequest request) {

        Question question = questionRepository.findById(request.questionId()).orElseThrow(
                () -> new ResourceNotFoundException("Question not found with id: " + request.questionId()));

        if (Boolean.TRUE.equals(request.isCorrect()) && question.getType() == QuestionType.SINGLE_CHOICE) {
            boolean alreadyHasCorrect = question.getOptions().stream()
                    .anyMatch(opt -> Boolean.TRUE.equals(opt.getIsCorrect()));
            if (alreadyHasCorrect) {
                throw new BusinessLogicException("SINGLE_CHOICE question cannot have more than one correct option");
            }
        }

        AnswerOption option = new AnswerOption();
        option.setQuestion(question);
        option.setText(request.text());
        option.setIsCorrect(request.isCorrect());

        AnswerOption savedOption = answerOptionRepository.save(option);

        return DtoMapper.toAnswerOptionResponse(savedOption);
    }

    public List<AnswerOptionResponse> getAnswerOptionsByQuestion(Long questionId) {

        if (!questionRepository.existsById(questionId)) {
            throw new ResourceNotFoundException("Question not found with id: " + questionId);
        }

        return answerOptionRepository.findByQuestionId(questionId).stream().map(DtoMapper::toAnswerOptionResponse)
                .toList();
    }

    @Transactional
    public AnswerOptionResponse updateAnswerOption(Long id, AnswerOptionRequest request) {

        AnswerOption option = answerOptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Answer option not found with id: " + id));

        Question question = questionRepository.findById(request.questionId()).orElseThrow(
                () -> new ResourceNotFoundException("Question not found with id: " + request.questionId()));

        option.setQuestion(question);
        option.setText(request.text());
        option.setIsCorrect(request.isCorrect());

        return DtoMapper.toAnswerOptionResponse(option);
    }

    @Transactional
    public void deleteAnswerOption(Long id) {

        AnswerOption option = answerOptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Answer option not found with id: " + id));

        answerOptionRepository.delete(option);
    }

    public AnswerOptionResponse getAnswerOptionById(Long id) {
        AnswerOption option = answerOptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AnswerOption not found with id: " + id));
        return DtoMapper.toAnswerOptionResponse(option);
    }


}
