package com.bcms.modules.ai.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.ai.service.AiCategorizationService;
import com.bcms.modules.ai.service.AiCategorizationService.Suggestion;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiCategorizationService service;

    public record CategorizeRequest(@NotBlank String title, String summary) {}

    @PostMapping("/categorize")
    public ApiResponse<List<Suggestion>> categorize(@RequestBody CategorizeRequest req) {
        return ApiResponse.ok(service.suggest(req.title(), req.summary()));
    }
}
