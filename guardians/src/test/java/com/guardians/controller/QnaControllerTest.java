package com.guardians.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guardians.dto.question.req.ReqCreateQuestionDto;
import com.guardians.dto.question.req.ReqUpdateQuestionDto;
import com.guardians.application.board.QnaFacade;
import com.guardians.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class QnaControllerTest {

    @Mock
    private QnaFacade qnaFacade;

    @InjectMocks
    private QnaController qnaController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(qnaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("질문 작성 성공")
    void createQuestion_success() throws Exception {
        ReqCreateQuestionDto request = new ReqCreateQuestionDto();
        request.setTitle("테스트 질문 제목");
        request.setContent("테스트 질문 내용입니다.");
        request.setWargameId(1L);

        mockMvc.perform(post("/api/qna/questions")
                        .sessionAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andDo(print());

        verify(qnaFacade).createQuestion(eq(1L), eq("테스트 질문 제목"), eq("테스트 질문 내용입니다."), eq(1L));
    }

    @Test
    @DisplayName("질문 수정 성공")
    void updateQuestion_success() throws Exception {
        long questionId = 1L;
        ReqUpdateQuestionDto request = new ReqUpdateQuestionDto();
        request.setTitle("수정된 제목");
        request.setContent("수정된 질문 내용입니다");

        mockMvc.perform(patch("/api/qna/questions/" + questionId)
                        .sessionAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andDo(print());

        verify(qnaFacade).updateQuestion(eq(1L), eq(questionId), eq("수정된 제목"), eq("수정된 질문 내용입니다"));
    }

    @Test
    @DisplayName("질문 삭제 성공")
    void deleteQuestion_success() throws Exception {
        long questionId = 1L;

        mockMvc.perform(delete("/api/qna/questions/" + questionId)
                        .sessionAttr("userId", 1L))
                .andExpect(status().isOk())
                .andDo(print());

        verify(qnaFacade).deleteQuestion(1L, questionId);
    }
}
