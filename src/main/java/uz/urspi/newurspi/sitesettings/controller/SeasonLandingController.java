package uz.urspi.newurspi.sitesettings.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.urspi.newurspi.sitesettings.response.SeasonResponse;
import uz.urspi.newurspi.sitesettings.response.SeasonResponseApi;
import uz.urspi.newurspi.sitesettings.service.SiteSettingService;
import uz.urspi.newurspi.utils.RestApiResponse;

@RestController
@RequestMapping("/api/landing/season")
@RequiredArgsConstructor
@Tag(name = "Landing: site season (public)")
public class SeasonLandingController {

    private final SiteSettingService service;

    @GetMapping
    @Operation(summary = "Get active site season (no token required)")
    @ApiResponse(responseCode = "200", content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = SeasonResponseApi.class)))
    public ResponseEntity<RestApiResponse<SeasonResponse>> getSeason() {
        return ResponseEntity.ok(RestApiResponse.<SeasonResponse>builder()
                .message("Season fetched successfully")
                .data(service.getSeason())
                .build());
    }
}
