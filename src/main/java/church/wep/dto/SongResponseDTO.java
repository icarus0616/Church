package church.wep.dto;

import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

public class SongResponseDTO {

    @Builder
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SongResponse{
        Long id;
        String title;
        String songForm;
        byte[] imageData;
        // Base64 인코딩된 이미지 (응답용)
        private String imageBase64;

        private boolean twoPages;
    }
}
