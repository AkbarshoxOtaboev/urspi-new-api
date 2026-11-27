package uz.urspi.newurspi.sitesettings.response;

import io.swagger.v3.oas.annotations.media.Schema;
import uz.urspi.newurspi.utils.RestApiResponse;

@Schema(description = "Rest api response wrapping the site season setting")
public class SeasonResponseApi extends RestApiResponse<SeasonResponse> {
}
