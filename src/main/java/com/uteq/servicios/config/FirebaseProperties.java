package com.uteq.servicios.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "firebase")
public class FirebaseProperties {

    private String keyPath;
    private Rtdb rtdb = new Rtdb(); // Initialize to avoid NullPointerException

    public String getKeyPath() {
        return keyPath;
    }

    public void setKeyPath(String keyPath) {
        this.keyPath = keyPath;
    }

    public Rtdb getRtdb() {
        return rtdb;
    }

    public void setRtdb(Rtdb rtdb) {
        this.rtdb = rtdb;
    }

    // Inner class for rtdb properties
    public static class Rtdb {
        private String baseUrl;
        private String root;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getRoot() {
            return root;
        }

        public void setRoot(String root) {
            this.root = root;
        }
    }
}
