package com.citizen.applicationservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.InputStream;

@Component
public class JavaVersionChecker {

    private static final Logger log = LoggerFactory.getLogger(JavaVersionChecker.class);

    @Scheduled(fixedRate = 60_000) // every 1 minute
    public void checkJavaVersion() {
        try {
            int required = readPomJavaVersion();
            int running = Runtime.version().feature();

            // Optional test override: set env var TEST_REQUIRED_JAVA_VERSION=21 on Render to simulate a mismatch
            String override = System.getenv("TEST_REQUIRED_JAVA_VERSION");
            if (override != null && !override.isBlank()) {
                required = Integer.parseInt(override.trim());
            }

            if (running < required) {
                log.error("INCOMPATIBLE JAVA VERSION: pom.xml requires Java {} but runtime is Java {}",
                        required, running);
            } else {
                log.info("Java version OK: pom={}, runtime={}", required, running);
            }
        } catch (Exception e) {
            log.error("Could not check Java version: {}", e.getMessage());
        }
    }

    private int readPomJavaVersion() throws Exception {
        Document doc;
        File pom = new File("pom.xml");
        if (pom.exists()) {
            doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(pom);
        } else {
            try (InputStream is = getClass().getClassLoader().getResourceAsStream("pom.xml")) {
                if (is == null) throw new IllegalStateException("pom.xml not found");
                doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(is);
            }
        }

        for (String tag : new String[]{"java.version", "maven.compiler.release",
                "maven.compiler.source", "maven.compiler.target"}) {
            NodeList nodes = doc.getElementsByTagName(tag);
            if (nodes.getLength() > 0) {
                String v = nodes.item(0).getTextContent().trim();
                if (v.startsWith("1.")) v = v.substring(2);
                return Integer.parseInt(v);
            }
        }
        throw new IllegalStateException("No Java version found in pom.xml");
    }
}
