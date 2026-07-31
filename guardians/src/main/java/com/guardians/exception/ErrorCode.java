package com.guardians.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    // 유저 로그인 관련 (1000~)
    USER_NOT_FOUND(1001, "해당 유저를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    INVALID_PASSWORD(1002, "비밀번호가 일치하지 않습니다.", HttpStatus.UNAUTHORIZED),
    PERMISSION_DENIED(1003, "권한이 없습니다.", HttpStatus.FORBIDDEN),
    UNAUTHORIZED_ACCESS(1004, "잘못된 요청입니다.", HttpStatus.UNAUTHORIZED),

    // 회원 가입 관련 (1100~)
    DUPLICATE_EMAIL(1101, "이미 사용 중인 이메일입니다.", HttpStatus.BAD_REQUEST),
    DUPLICATE_USERNAME(1102, "이미 사용 중인 아이디입니다.", HttpStatus.BAD_REQUEST),

    // 게시판 관련 (1200~)
    BOARD_NOT_FOUND(1201, "해당 게시글을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    QUESTION_NOT_FOUND(1202, "해당 질문을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    ANSWER_NOT_FOUND(1203, "해당 답변을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    UNAUTHORIZED(1301, "해당 작업을 수행할 권한이 없습니다.", HttpStatus.UNAUTHORIZED),
    COMMENT_NOT_FOUND(1302, "해당 답변을 찾을 없습니다.", HttpStatus.NOT_FOUND),
    // Wargame 관련 (1400~)
    WARGAME_NOT_FOUND(1401, "해당 워게임을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    WARGAME_POD_ALREADY_RUNNING(1402, "이미 실행 중인 워게임 인스턴스가 있습니다. 먼저 종료해주세요.", HttpStatus.CONFLICT),
    KALI_POD_ALREADY_RUNNING(1403, "이미 실행 중인 Kali 인스턴스가 있습니다.", HttpStatus.CONFLICT),
    NO_ACTIVE_WARGAME_TARGET(1404, "Kali를 실행하려면 먼저 워게임 인스턴스를 시작하세요.", HttpStatus.CONFLICT),
    POD_NOT_RUNNING(1405, "실행 중인 인스턴스가 없습니다.", HttpStatus.CONFLICT),
    POD_MAX_LIFETIME_EXCEEDED(1406, "최대 사용 시간(2시간)을 초과하여 더 연장할 수 없습니다.", HttpStatus.CONFLICT),

    // 기타 (9000~)
    NOT_LOGGED_IN(9002, "로그인이 되지 않았습니다. 로그인을 해주세요.", HttpStatus.UNAUTHORIZED),
    NOT_VALID_ARGUMENT(9001, "입력 값이 유효하지 않습니다.", HttpStatus.BAD_REQUEST),
    JOB_NOT_FOUND(9003, "채용 공고를 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
    DUPLICATE_REQUEST(9004, "이미 처리된 요청입니다.", HttpStatus.CONFLICT),
    TOO_MANY_REQUESTS(9005, "요청이 너무 많습니다. 잠시 후 다시 시도해주세요.", HttpStatus.TOO_MANY_REQUESTS),
    INTERNAL_SERVER_ERROR(9999, "서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.", HttpStatus.INTERNAL_SERVER_ERROR);


    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

}
