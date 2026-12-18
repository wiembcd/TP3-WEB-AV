package com.novastack.promptpulse.mcpserver.tools;

import com.novastack.promptpulse.mcpserver.model.Engineer;
import com.novastack.promptpulse.mcpserver.repository.EngineerRepository;
import com.novastack.promptpulse.mcpserver.repository.UsageLogRepository;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class MonthlyUsageTools {

    public record MonthlyUsage(String engineer, long consumedTokens, long monthlyLimit,
                               long remainingTokens, String status) {
    }

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public MonthlyUsageTools(EngineerRepository engineerRepository,
                             UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @McpTool(name = "getMonthlyUsage",
             description = "Returns the AI token usage of an engineer for the current calendar month: "
                         + "consumed tokens, monthly quota, remaining tokens and status. Read-only.")
    public MonthlyUsage getMonthlyUsage(
            @McpToolParam(description = "Full name of the engineer, for example the first and last name",
                          required = true) String fullName) {

        debug("CALLED with [" + fullName + "]");

        Optional<Engineer> found = findEngineer(fullName);
        if (found.isEmpty()) {
            String known = engineerRepository.findAll().stream()
                    .map(Engineer::getFullName)
                    .collect(Collectors.joining(", "));
            debug("NOT FOUND [" + fullName + "]");
            return new MonthlyUsage(fullName, -1, -1, -1,
                    "Engineer not found. Retry with one of these exact names: " + known);
        }
        Engineer engineer = found.get();
        debug("MATCHED [" + engineer.getFullName() + "]");

        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        long consumed = usageLogRepository.sumTokensForPeriod(engineer.getId(), start, end);
        long limit = engineer.getMonthlyTokenLimit();
        long remaining = Math.max(0, limit - consumed);

        String status;
        if (limit > 0 && consumed >= limit) {
            status = "Quota reached";
        } else if (limit > 0 && consumed * 100 >= limit * 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }
        return new MonthlyUsage(engineer.getFullName(), consumed, limit, remaining, status);
    }

    private Optional<Engineer> findEngineer(String name) {
        String wanted = name == null ? "" : name.trim().toLowerCase();
        if (wanted.isEmpty()) {
            return Optional.empty();
        }

        List<Engineer> all = engineerRepository.findAll();

        // 1. Exact match
        for (Engineer e : all) {
            if (e.getFullName().equalsIgnoreCase(wanted)) {
                return Optional.of(e);
            }
        }
        // 2. The received text contains a full engineer name (e.g. "engineer Nour Ben Salem")
        for (Engineer e : all) {
            if (wanted.contains(e.getFullName().toLowerCase())) {
                return Optional.of(e);
            }
        }
        // 3. Closest name (typos such as "Miemer Jlassi")
        Engineer best = null;
        int bestScore = Integer.MAX_VALUE;
        for (Engineer e : all) {
            String full = e.getFullName().toLowerCase();
            int score = Math.min(distance(wanted, full), wordScore(wanted, full));
            if (score < bestScore) {
                bestScore = score;
                best = e;
            }
        }
        int allowed = Math.max(3, wanted.length() / 3);
        if (best != null && bestScore <= allowed) {
            return Optional.of(best);
        }
        return Optional.empty();
    }

    /** Sum of the best edit distance for each word of the wanted name. */
    private int wordScore(String wanted, String full) {
        int total = 0;
        for (String w : wanted.split("\\s+")) {
            int min = Integer.MAX_VALUE;
            for (String f : full.split("\\s+")) {
                min = Math.min(min, distance(w, f));
            }
            total += min;
        }
        return total;
    }

    /** Levenshtein edit distance. */
    private int distance(String a, String b) {
        int[] prev = new int[b.length() + 1];
        int[] cur = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            cur[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                cur[j] = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
            }
            int[] tmp = prev; prev = cur; cur = tmp;
        }
        return prev[b.length()];
    }

    /** TEMPORARY: trace written to a file (remove once everything works). */
    private void debug(String text) {
        try {
            Files.writeString(Path.of("C:/Users/lowie/mcp-debug.txt"),
                    java.time.LocalTime.now() + " " + text + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            // ignore
        }
    }
}