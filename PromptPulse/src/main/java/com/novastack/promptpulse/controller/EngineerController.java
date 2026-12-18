package com.novastack.promptpulse.controller;

import com.novastack.promptpulse.dto.EngineerResponse;
import com.novastack.promptpulse.dto.QuotaResponse;
import com.novastack.promptpulse.service.EngineerService;
import com.novastack.promptpulse.service.QuotaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/engineers")
public class EngineerController {

    private final EngineerService engineerService;
    private final QuotaService quotaService;

    public EngineerController(EngineerService engineerService, QuotaService quotaService) {
        this.engineerService = engineerService;
        this.quotaService = quotaService;
    }

    @GetMapping
    public List<EngineerResponse> getAll() {
        return engineerService.getAllEngineers();
    }

    @GetMapping("/{id}/quota")
    public QuotaResponse getQuota(@PathVariable Long id) {
        return quotaService.getQuota(id);
    }
}