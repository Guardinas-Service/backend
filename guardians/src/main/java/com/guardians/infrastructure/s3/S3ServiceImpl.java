package com.guardians.infrastructure.s3;

import com.guardians.config.AwsS3Properties;
import com.guardians.exception.CustomException;
import com.guardians.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3ServiceImpl implements S3Service {

    // svg는 일부러 뺀다 - <script>를 담을 수 있는 벡터 이미지라 다른 래스터 포맷과 위험도가 다르다.
    private static final Map<String, String> ALLOWED_IMAGE_EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/gif", "gif",
            "image/webp", "webp"
    );

    private final S3Client s3Client;
    private final AwsS3Properties awsS3Properties;

    @Override
    public String uploadProfileImage(MultipartFile file) throws IOException {
        // 클라이언트가 보낸 파일명/Content-Type은 둘 다 임의로 조작 가능하므로 신뢰하지 않는다.
        // 실제 파일 시그니처(매직 넘버)로 이미지 종류를 판별해서, text/html 같은 파일이
        // public-read ACL로 올라가 저장형 XSS로 악용되는 것을 막는다. 키도 서버가 UUID+검증된
        // 확장자로 새로 만들어서, 원본 파일명이 경로/확장자에 그대로 반영되지 않게 한다.
        String contentType = detectImageContentType(file);
        String extension = ALLOWED_IMAGE_EXTENSIONS.get(contentType);

        String key = "profile/" + UUID.randomUUID() + "." + extension;
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(awsS3Properties.getBucket())
                        .key(key)
                        .acl("public-read")
                        .contentType(contentType)
                        .build(),
                RequestBody.fromBytes(file.getBytes())
        );
        return String.format("https://%s.s3.%s.amazonaws.com/%s",
                awsS3Properties.getBucket(), awsS3Properties.getRegion(), key);
    }

    private String detectImageContentType(MultipartFile file) throws IOException {
        byte[] header;
        try (InputStream in = file.getInputStream()) {
            header = in.readNBytes(12);
        }

        if (matches(header, 0xFF, 0xD8, 0xFF)) return "image/jpeg";
        if (matches(header, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) return "image/png";
        if (matches(header, 0x47, 0x49, 0x46, 0x38)) return "image/gif";
        if (header.length == 12 && matches(header, 0x52, 0x49, 0x46, 0x46)
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P') {
            return "image/webp";
        }

        throw new CustomException(ErrorCode.NOT_VALID_ARGUMENT);
    }

    private boolean matches(byte[] data, int... expectedBytes) {
        if (data.length < expectedBytes.length) return false;
        for (int i = 0; i < expectedBytes.length; i++) {
            if ((data[i] & 0xFF) != expectedBytes[i]) return false;
        }
        return true;
    }

    @Override
    public void deleteImage(String imageUrl) {
        if (imageUrl == null || imageUrl.equals(getDefaultProfileUrl())) return;
        String key = imageUrl.substring(imageUrl.indexOf(".com/") + 5);
        s3Client.deleteObject(builder -> builder.bucket(awsS3Properties.getBucket()).key(key));
    }

    @Override
    public String getDefaultProfileUrl() {
        return awsS3Properties.getDefaultProfileUrl();
    }
}
