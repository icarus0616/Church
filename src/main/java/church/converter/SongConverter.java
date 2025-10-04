package church.converter;

import church.domain.Song;
import church.wep.dto.SongRequestDTO;
import church.wep.dto.SongResponseDTO;
import org.springframework.stereotype.Component;

import java.util.Base64;

@Component
public class SongConverter {

    public Song SongToEntity(SongRequestDTO.SongDTO req) {
        byte[] imageBytes = null;
        try {
            if (req.getImageFile() != null && !req.getImageFile().isEmpty()) {
                imageBytes = req.getImageFile().getBytes();
            }
        } catch (Exception e) {
            throw new RuntimeException("이미지 변환 실패", e);
        }

        return Song.builder()
                .title(req.getTitle())
                .songForm(req.getSongForm())
                .imageData(imageBytes)
                .build();
    }

    public SongResponseDTO.SongResponse SongToResponseDTO(Song song) {
        String base64Image = null;
        if (song.getImageData() != null) {
            base64Image = Base64.getEncoder().encodeToString(song.getImageData());
        }

        return SongResponseDTO.SongResponse.builder()
                .id(song.getId())
                .title(song.getTitle())
                .songForm(song.getSongForm())
                .imageBase64(base64Image)
                .twoPages(song.isTwoPages())
                .build();
    }
}
