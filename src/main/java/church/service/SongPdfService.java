package church.service;

import church.domain.Song;
import church.repository.SongRepository;
import church.util.PdfGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SongPdfService {

    private final SongRepository songRepository;
    private final PdfGenerator pdfGenerator;

    public byte[] generatePdfByTitles(List<String> titles) {
        List<Song> songs = songRepository.findByTitleIn(titles);
        if (songs.isEmpty()) {
            throw new IllegalArgumentException("해당 제목의 곡을 찾을 수 없습니다: " + titles);
        }
        return pdfGenerator.generateSongsPdf(songs);
    }
}
