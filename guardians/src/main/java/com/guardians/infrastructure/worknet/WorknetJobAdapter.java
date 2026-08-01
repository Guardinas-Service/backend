package com.guardians.infrastructure.worknet;

import com.guardians.config.WorknetProperties;
import com.guardians.domain.job.port.WorknetJobItem;
import com.guardians.domain.job.port.WorknetJobPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.web.reactive.function.client.WebClient;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
public class WorknetJobAdapter implements WorknetJobPort {

    private static final DateTimeFormatter DEADLINE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final int MAX_DISPLAY = 100;

    private final WorknetProperties worknetProperties;

    @Override
    public List<WorknetJobItem> searchJobs(String keyword) {
        if (worknetProperties.getAuthKey() == null || worknetProperties.getAuthKey().isBlank()) {
            log.warn("WORKNET_AUTH_KEY가 설정되지 않아 워크넷 채용공고 수집을 건너뜁니다.");
            return List.of();
        }

        try {
            // baseUrl이 설정값이라(고용24 통합 이후 엔드포인트가 바뀔 수 있음), 매 호출마다
            // worknetProperties에서 읽어 WebClient를 만든다 - 배치가 하루 한 번, 키워드 수십 개
            // 수준으로만 호출되므로 매번 새로 만드는 비용은 무시할 만하다.
            WebClient webClient = WebClient.create(worknetProperties.getBaseUrl());

            String xml = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("authKey", worknetProperties.getAuthKey())
                            .queryParam("callTp", "L")
                            .queryParam("returnType", "XML")
                            .queryParam("startPage", 1)
                            .queryParam("display", MAX_DISPLAY)
                            .queryParam("keyword", keyword)
                            .build())
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseXml(xml);
        } catch (Exception e) {
            log.error("워크넷 채용공고 조회 실패: keyword={}", keyword, e);
            return List.of();
        }
    }

    /**
     * package-private이 아니라 public static인 이유: WebClient 없이 파싱 로직만 단위 테스트하기 위함
     * (WorknetJobAdapterTest 참고). 응답 래퍼 엘리먼트 이름(wantedRoot 등)은 확정되지 않아, 래퍼와
     * 무관하게 문서 전체에서 <wanted> 엘리먼트를 찾는다.
     */
    public static List<WorknetJobItem> parseXml(String xml) {
        List<WorknetJobItem> items = new ArrayList<>();
        if (xml == null || xml.isBlank()) {
            return items;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

            NodeList wantedNodes = document.getElementsByTagName("wanted");
            for (int i = 0; i < wantedNodes.getLength(); i++) {
                Element wanted = (Element) wantedNodes.item(i);
                items.add(toItem(wanted));
            }
        } catch (Exception e) {
            throw new IllegalStateException("워크넷 응답 XML 파싱 실패", e);
        }

        return items;
    }

    private static WorknetJobItem toItem(Element wanted) {
        return new WorknetJobItem(
                text(wanted, "wantedAuthNo"),
                text(wanted, "company"),
                text(wanted, "title"),
                text(wanted, "region"),
                text(wanted, "sal"),
                text(wanted, "empTpNm"),
                text(wanted, "career"),
                parseDeadline(text(wanted, "closeDt")),
                text(wanted, "wantedInfoUrl")
        );
    }

    private static String text(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() == 0) {
            return null;
        }
        String value = nodes.item(0).getTextContent();
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static LocalDate parseDeadline(String closeDt) {
        if (closeDt == null) {
            return null;
        }
        try {
            return LocalDate.parse(closeDt, DEADLINE_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }
}
