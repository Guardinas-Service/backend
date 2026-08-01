package com.guardians.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Getter
@Configuration
@ConfigurationProperties(prefix = "worknet")
public class WorknetProperties {
    private String baseUrl;
    private String authKey;
    private Import importConfig = new Import();

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void setAuthKey(String authKey) {
        this.authKey = authKey;
    }

    public void setImportConfig(Import importConfig) {
        this.importConfig = importConfig;
    }

    @Getter
    public static class Import {
        private List<String> keywords = List.of();

        public void setKeywords(List<String> keywords) {
            this.keywords = keywords;
        }
    }
}
