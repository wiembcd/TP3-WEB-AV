package com.novastack.promptpulse.service;

import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.model.Engineer;
import com.novastack.promptpulse.repository.EngineerRepository;
import com.novastack.promptpulse.repository.UsageLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class QuotaService {

    private final EngineerRepository engineerRepository;
    private final UsageLogRepository usageLogRepository;

    public QuotaService(EngineerRepository engineerRepository,
                        UsageLogRepository usageLogRepository) {
        this.engineerRepository = engineerRepository;
        this.usageLogRepository = usageLogRepository;
    }

    @Transactional(readOnly = true)
    public QuotaResponse getQuota(Long engineerId) {
        Engineer engineer = engineerRepository.findById(engineerId)
                .orElseThrow(() -> new ResourceNotFoundException("Engineer not found: " + engineerId));

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        long consumed = usageLogRepository.sumTokensForPeriod(engineerId, start, end);
        long limit = engineer.getMonthlyTokenLimit();
        long remaining = Math.max(0, limit - consumed);

        double percentage = limit > 0 ? Math.round(consumed * 1000.0 / limit) / 10.0 : 0;

        String status;
        if (limit > 0 && consumed >= limit) {
            status = "Quota reached";
        } else if (limit > 0 && consumed * 100 >= limit * 80) {
            status = "Near limit";
        } else {
            status = "Normal";
        }

        return new QuotaResponse(engineer.getId(), engineer.getFullName(),
                limit, consumed, remaining, percentage, status);
    }
}