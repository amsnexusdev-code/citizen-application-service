package com.citizen.applicationservice;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;

@Component
public class JavaVersionChecker {

    @Scheduled(fixedRate = 60_000) // every 1 minute
    public void checkJavaVersion() {
        try {
            int required = readPomJavaVersion();
            int running = Runtime.version().feature();

            if (running < required) {
                System.err.println("[" + LocalDateTime.now() + "] ERROR: Incompatible Java version! "
                        + "pom.xml requires Java " + required + " but runtime is Java " + running);
            } else {
                System.out.println("[" + LocalDateTime.now() + "] Java version OK: pom=" + required
                        + ", runtime=" + running);
            }
        } catch (Exception e) {
            System.err.println("ERROR: Could not check Java version: " + e.getMessage());
        }
    }

    private int readPomJavaVersion() throws Exception {
        Document doc;
        File pom = new File("pom.xml");
        if (pom.exists()) {
            doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(pom);
        } else {
            // fallback: pom bundled in the jar; replace groupId/artifactId with the values from your pom.xml
            try (InputStream is = getClass().getClassLoader()
                    .getResourceAsStream("META-INF/maven/com.citizen/application-service/pom.xml")) {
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
