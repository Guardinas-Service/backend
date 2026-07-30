package com.guardians.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.guardians.dto.board.req.ReqCreateCommentDto;
import com.guardians.dto.board.req.ReqUpdateCommentDto;
import com.guardians.dto.board.res.ResCommentListDto;
import com.guardians.application.board.BoardFacade;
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

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class CommentControllerTest {

    @Mock
    private BoardFacade boardFacade;

    @InjectMocks
    private CommentController commentController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(commentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("댓글 작성 성공")
    void createComment_success() throws Exception {
        Long boardId = 1L;
        Long userId = 1L;
        ReqCreateCommentDto request = new ReqCreateCommentDto();
        request.setContent("테스트 댓글 내용");

        mockMvc.perform(post("/api/boards/{boardId}/comments", boardId)
                        .sessionAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andDo(print());

        verify(boardFacade).createComment(eq(userId), eq(boardId), eq("테스트 댓글 내용"));
    }

    @Test
    @DisplayName("댓글 목록 조회 성공")
    void getCommentList_success() throws Exception {
        Long boardId = 1L;
        LocalDateTime now = LocalDateTime.now();

        ResCommentListDto commentDto = ResCommentListDto.builder()
                .commentId(1L)
                .content("테스트 댓글입니다.")
                .username("testuser")
                .profileImageUrl("http://example.com/profile.jpg")
                .createdAt(now)
                .updatedAt(now)
                .userId(2L)
                .build();

        List<ResCommentListDto> resultList = Collections.singletonList(commentDto);

        given(boardFacade.getCommentsByBoard(boardId)).willReturn(resultList);

        mockMvc.perform(get("/api/boards/{boardId}/comments", boardId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.data").isArray())
                .andExpect(jsonPath("$.result.data[0].commentId").value(1L))
                .andExpect(jsonPath("$.result.data[0].content").value("테스트 댓글입니다."))
                .andExpect(jsonPath("$.result.data[0].username").value("testuser"))
                .andExpect(jsonPath("$.result.data[0].userId").value(2L))
                .andDo(print());

        verify(boardFacade).getCommentsByBoard(boardId);
    }

    @Test
    @DisplayName("댓글 수정 성공")
    void updateComment_success() throws Exception {
        Long boardId = 1L;
        Long commentId = 1L;
        Long userId = 1L;
        ReqUpdateCommentDto request = new ReqUpdateCommentDto();
        request.setContent("수정된 댓글 내용");

        mockMvc.perform(patch("/api/boards/{boardId}/comments/{commentId}", boardId, commentId)
                        .sessionAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andDo(print());

        verify(boardFacade).updateComment(eq(userId), eq(commentId), eq("수정된 댓글 내용"));
    }

    @Test
    @DisplayName("댓글 삭제 성공")
    void deleteComment_success() throws Exception {
        Long boardId = 1L;
        Long commentId = 1L;
        Long userId = 1L;

        mockMvc.perform(delete("/api/boards/{boardId}/comments/{commentId}", boardId, commentId)
                        .sessionAttr("userId", userId))
                .andExpect(status().isOk())
                .andDo(print());

        verify(boardFacade).deleteComment(userId, commentId);
    }
}
