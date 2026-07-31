package com.guardians.controller;

import com.guardians.dto.common.ResWrapper;
import com.guardians.application.ranking.RankingFacade;
import com.guardians.util.SessionUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}")
@RequiredArgsConstructor
@Tag(name = "Mypage API", description = "마이페이지 조회 관련 API")
public class MypageController {

    private final RankingFacade rankingFacade;

    // 게시글 작성자 카드/랭킹 클릭 시 다른 유저의 프로필을 보여주는 기존 기능이라
    // 의도적으로 세션 검사 없이 열려 있다. (이메일 노출 범위는 별도 검토 필요)
    @Operation(summary = "마이페이지 프로필 조회", description = "닉네임, 이메일, 가입일자 같은 기본 정보 조회")
    @GetMapping
    public ResponseEntity<ResWrapper<?>> getProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(ResWrapper.resSuccess("마이페이지 조회 성공", rankingFacade.getProfile(userId)));
    }

    @Operation(summary = "푼 문제 리스트 조회", description = "내가 푼 문제 목록")
    @GetMapping("/solved")
    public ResponseEntity<ResWrapper<?>> getSolvedProblems(@PathVariable Long userId, HttpSession session) {
        SessionUtil.requireSameUserOrAdmin(session, userId);
        var result = rankingFacade.getSolvedProblems(userId);
        int count = result.getSolvedList().size();
        return ResponseEntity.ok(ResWrapper.resList("푼 문제 조회 성공", result, count));
    }

    @Operation(summary = "북마크한 문제 리스트 조회", description = "내가 북마크한 문제 목록")
    @GetMapping("/bookmarks")
    public ResponseEntity<ResWrapper<?>> getBookmarks(@PathVariable Long userId, HttpSession session) {
        SessionUtil.requireSameUserOrAdmin(session, userId);
        var result = rankingFacade.getBookmarks(userId);
        int count = result.getBookmarks().size();
        return ResponseEntity.ok(ResWrapper.resList("북마크 조회 성공", result, count));
    }

    @Operation(summary = "작성한 게시글 리스트 조회", description = "내가 작성한 자유게시판 글 목록")
    @GetMapping("/boards")
    public ResponseEntity<ResWrapper<?>> getBoards(@PathVariable Long userId, HttpSession session) {
        SessionUtil.requireSameUserOrAdmin(session, userId);
        var result = rankingFacade.getBoards(userId);
        int count = result.getBoards().size();
        return ResponseEntity.ok(ResWrapper.resList("내 게시글 조회 성공", result, count));
    }

    @Operation(summary = "작성한 리뷰 리스트 조회", description = "내가 작성한 워게임 리뷰 목록")
    @GetMapping("/reviews")
    public ResponseEntity<ResWrapper<?>> getReviews(@PathVariable Long userId, HttpSession session) {
        SessionUtil.requireSameUserOrAdmin(session, userId);
        var result = rankingFacade.getReviews(userId);
        int count = result.getReviews().size();
        return ResponseEntity.ok(ResWrapper.resList("내 리뷰 조회 성공", result, count));
    }

    @Operation(summary = "내 랭킹 조회", description = "현재 내 랭킹 정보 조회")
    @GetMapping("/rank")
    public ResponseEntity<ResWrapper<?>> getRank(@PathVariable Long userId, HttpSession session) {
        SessionUtil.requireSameUserOrAdmin(session, userId);
        return ResponseEntity.ok(ResWrapper.resSuccess("내 랭킹 조회 성공", rankingFacade.getRank(userId)));
    }

    // /stats 는 랭킹/게시판/QnA의 다른 유저 프로필 카드에서도 호출되는 공개 API라
    // 세션 검사를 걸지 않는다(점수/티어/푼 문제 수는 랭킹 페이지에서도 이미 공개됨).
    @Operation(summary = "내 통계 정보 조회", description = "점수, 랭킹, 푼 문제 수 조회")
    @GetMapping("/stats")
    public ResponseEntity<ResWrapper<?>> getUserStats(@PathVariable Long userId) {
        return ResponseEntity.ok(
                ResWrapper.resSuccess("내 통계 정보 조회 성공", rankingFacade.getUserStats(userId))
        );
    }

}
