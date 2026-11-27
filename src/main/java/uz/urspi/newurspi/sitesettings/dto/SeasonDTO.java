package uz.urspi.newurspi.sitesettings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Sayt fasli: bahor, yoz, kuz, qish yoki null (o'chirish)")
public class SeasonDTO {

    @Schema(example = "qish", nullable = true, allowableValues = {"bahor", "yoz", "kuz", "qish"})
    private String season;
}
