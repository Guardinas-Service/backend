package com.guardians.infrastructure.mail;

import com.guardians.domain.user.port.EmailVerificationPort;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class EmailVerificationAdapter implements EmailVerificationPort {

    // 코드 6자리(100000~999999) 전수조사는 90만 가지라, 시도 횟수를 제한해야
    // 코드 TTL 안에 무차별 대입으로 뚫리지 않는다.
    private static final int MAX_ATTEMPTS = 5;
    private static final long CODE_TTL_MINUTES = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final JavaMailSender mailSender;
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    @Async
    public void sendVerificationCode(String email, String templatePath) {
        String code = generateCode();
        String htmlContent = loadTemplate(templatePath, code);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(email);
            helper.setSubject("Guardians 이메일 인증 코드");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            redisTemplate.opsForValue().set(codeKey(email), code, CODE_TTL_MINUTES, TimeUnit.MINUTES);
            // 새 코드를 보내면 이전 코드에 대한 시도 횟수는 리셋한다.
            redisTemplate.delete(attemptsKey(email));

        } catch (MessagingException e) {
            System.err.println("이메일 전송 실패: " + e.getMessage());
        }
    }

    @Override
    public boolean verifyCode(String email, String code) {
        Long attempts = redisTemplate.opsForValue().increment(attemptsKey(email));
        if (attempts != null && attempts == 1L) {
            redisTemplate.expire(attemptsKey(email), CODE_TTL_MINUTES, TimeUnit.MINUTES);
        }
        if (attempts != null && attempts > MAX_ATTEMPTS) {
            return false;
        }

        String storedCode = redisTemplate.opsForValue().get(codeKey(email));
        boolean matched = storedCode != null && storedCode.equals(code);
        if (matched) {
            // 재사용/재생 공격 방지: 검증에 성공한 코드는 즉시 폐기한다.
            redisTemplate.delete(codeKey(email));
            redisTemplate.delete(attemptsKey(email));
        }
        return matched;
    }

    private String codeKey(String email) {
        return "verify:code:" + email;
    }

    private String attemptsKey(String email) {
        return "verify:attempts:" + email;
    }

    private String generateCode() {
        return String.valueOf(SECURE_RANDOM.nextInt(900000) + 100000);
    }

    private String loadTemplate(String path, String code) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            if (is == null) throw new IllegalArgumentException("템플릿 파일 없음: " + path);
            String html = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return html.replace("%CODE%", code);
        } catch (IOException e) {
            throw new RuntimeException("템플릿 읽기 실패", e);
        }
    }
}
