package uz.urspi.newurspi.sitesettings.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uz.urspi.newurspi.sitesettings.dto.SeasonDTO;
import uz.urspi.newurspi.sitesettings.response.SeasonResponse;
import uz.urspi.newurspi.sitesettings.response.SeasonResponseApi;
import uz.urspi.newurspi.sitesettings.service.SiteSettingService;
import uz.urspi.newurspi.utils.RestApiResponse;

@RestController
@RequestMapping("/api/settings/season")
@RequiredArgsConstructor
@Tag(name = "Site settings: season (admin)")
public class SeasonSettingsController {

    private final SiteSettingService service;

    @GetMapping
    @PreAuthorize("hasAuthority('SITE_SETTING_VIEW')")
    @Operation(summary = "Get active site season (admin)")
    @ApiResponse(responseCode = "200", content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = SeasonResponseApi.class)))
    public ResponseEntity<RestApiResponse<SeasonResponse>> getSeason() {
        return ResponseEntity.ok(RestApiResponse.<SeasonResponse>builder()
                .message("Season fetched successfully")
                .data(service.getSeason())
                .build());
    }

    @PutMapping
    @PreAuthorize("hasAuthority('SITE_SETTING_EDIT')")
    @Operation(summary = "Set or clear active site season (season: bahor|yoz|kuz|qish|null)")
    @ApiResponse(responseCode = "200", content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = SeasonResponseApi.class)))
    public ResponseEntity<RestApiResponse<SeasonResponse>> updateSeason(@Valid @RequestBody SeasonDTO dto) {
        return ResponseEntity.ok(RestApiResponse.<SeasonResponse>builder()
                .message("Season setting updated")
                .data(service.updateSeason(dto))
                .build());
    }
}
