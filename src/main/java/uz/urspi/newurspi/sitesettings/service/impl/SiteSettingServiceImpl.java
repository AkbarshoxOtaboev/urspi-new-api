package uz.urspi.newurspi.sitesettings.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import uz.urspi.newurspi.audit.AuditAction;
import uz.urspi.newurspi.audit.Auditable;
import uz.urspi.newurspi.exceptions.BadRequestException;
import uz.urspi.newurspi.sitesettings.SiteSetting;
import uz.urspi.newurspi.sitesettings.dto.SeasonDTO;
import uz.urspi.newurspi.sitesettings.repository.SiteSettingRepository;
import uz.urspi.newurspi.sitesettings.response.SeasonResponse;
import uz.urspi.newurspi.sitesettings.service.SiteSettingService;
import uz.urspi.newurspi.utils.CacheNames;
import uz.urspi.newurspi.utils.Status;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class SiteSettingServiceImpl implements SiteSettingService {

    public static final String SEASON_KEY = "app_season";
    private static final List<String> ALLOWED_SEASONS = List.of("bahor", "yoz", "kuz", "qish");

    private final SiteSettingRepository repository;

    @Override
    @Cacheable(value = CacheNames.SITE_SETTINGS, key = "'season'")
    public SeasonResponse getSeason() {
        return repository.findBySettingKey(SEASON_KEY)
                .map(this::toResponse)
                .orElseGet(() -> SeasonResponse.builder().season(null).updatedAt(null).build());
    }

    @Override
    @CacheEvict(value = CacheNames.SITE_SETTINGS, allEntries = true)
    @Auditable(action = AuditAction.UPDATE, entity = "SiteSetting")
    public SeasonResponse updateSeason(SeasonDTO dto) {
        String season = normalize(dto.getSeason());
        String username = currentUsername();

        SiteSetting setting = repository.findBySettingKey(SEASON_KEY)
                .orElseGet(() -> SiteSetting.builder()
                        .settingKey(SEASON_KEY)
                        .status(Status.ACTIVE)
                        .createdUsername(username)
                        .build());

        setting.setSettingValue(season);
        setting.setUpdatedBy(username);

        SiteSetting saved = repository.save(setting);
        log.info("Site season set to {} by {}", season, username);
        return toResponse(saved);
    }

    /** null yoki bo'sh satr — o'chirish (null); aks holda faqat ruxsat etilgan qiymatlar. */
    private String normalize(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String season = raw.trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_SEASONS.contains(season)) {
            throw new BadRequestException("Season must be one of: bahor, yoz, kuz, qish");
        }
        return season;
    }

    private SeasonResponse toResponse(SiteSetting setting) {
        return SeasonResponse.builder()
                .season(setting.getSettingValue())
                .updatedAt(setting.getUpdatedAt())
                .build();
    }

    private String currentUsername() {
        return Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName();
    }
}
