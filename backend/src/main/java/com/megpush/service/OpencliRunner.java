package com.megpush.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

@Component
public class OpencliRunner {

    private static final Logger log = LoggerFactory.getLogger(OpencliRunner.class);
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonNode run(String args) {
        try {
            ProcessBuilder pb = new ProcessBuilder();
            pb.command("cmd", "/c", "opencli " + args);
            pb.redirectErrorStream(true);
            // 确保 opencli 和 node 在 PATH 中
            String path = System.getenv("PATH");
            String extraPaths = "C:\\Program Files\\nodejs;D:\\nodejs";
            pb.environment().put("PATH", extraPaths + ";" + (path != null ? path : ""));

            Process process = pb.start();
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), "UTF-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }

            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                log.error("opencli timeout: {}", args);
                return null;
            }

            if (process.exitValue() != 0) {
                log.error("opencli exit {} : {}", process.exitValue(), args);
                return null;
            }

            String raw = output.toString().trim();
            if (raw.isEmpty()) return null;

            return mapper.readTree(raw);
        } catch (Exception e) {
            log.error("opencli error: {} - {}", args, e.getMessage());
            return null;
        }
    }
}
