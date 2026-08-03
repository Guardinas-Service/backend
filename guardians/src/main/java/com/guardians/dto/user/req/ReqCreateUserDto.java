package com.guardians.dto.user.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "회원가입 요청 DTO")
public class ReqCreateUserDto {

    @Schema(description = "사용자 ID (3~20자)", example = "guardian123")
    @NotBlank(message = "아이디는 필수입니다.")
    @Size(min = 1, max = 20)
    private String username;

    @Schema(description = "사용자 이메일", example = "user@example.com")
    @NotBlank
    @Email
    private String email;

    @Schema(description = "비밀번호 (6자 이상)", example = "secureP@ss1")
    @NotBlank
    @Size(min = 6)
    private String password;

    // 프론트에서 체크박스로만 막고 서버는 그냥 믿으면, 나중에 "동의를 받았다"는 걸 증명할 수 없다.
    // 서버에서도 다시 한번 검증해서 동의 없이는 가입 자체가 안 되게 한다.
    @Schema(description = "이용약관 동의 여부", example = "true")
    @AssertTrue(message = "이용약관에 동의해야 합니다.")
    private boolean agreedTerms;

    @Schema(description = "개인정보 수집·이용 동의 여부", example = "true")
    @AssertTrue(message = "개인정보 수집 및 이용에 동의해야 합니다.")
    private boolean agreedPrivacy;

    @Schema(description = "만 14세 이상 동의 여부", example = "true")
    @AssertTrue(message = "만 14세 이상만 가입할 수 있습니다.")
    private boolean agreedAge;

    @Builder
    public ReqCreateUserDto(String username, String email, String password,
                             boolean agreedTerms, boolean agreedPrivacy, boolean agreedAge) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.agreedTerms = agreedTerms;
        this.agreedPrivacy = agreedPrivacy;
        this.agreedAge = agreedAge;
    }
}
