package church.wep.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;


public class SongRequestDTO {

    @Getter
    @Setter
    public static class SongDTO {
        @NotBlank
        String title;
        @NotBlank
        String songForm;
        @Schema(type = "string", format = "binary", description = "곡 이미지 파일")
        private MultipartFile imageFile;

        // 양쪽 두 페이지 여부 (옵션)
        private boolean twoPages;
    }
}
