package uz.urspi.newurspi.sitesettings.service;

import uz.urspi.newurspi.sitesettings.dto.SeasonDTO;
import uz.urspi.newurspi.sitesettings.response.SeasonResponse;

public interface SiteSettingService {

    SeasonResponse getSeason();

    SeasonResponse updateSeason(SeasonDTO dto);
}
