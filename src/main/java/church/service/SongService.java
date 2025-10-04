package church.service;


import church.converter.SongConverter;
import church.domain.Song;
import church.repository.SongRepository;
import church.wep.dto.SongRequestDTO;
import church.wep.dto.SongResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SongService {

    private final SongRepository songRepository;
    private final SongConverter songConverter;

    /** 생성 */
    @Transactional
    public SongResponseDTO.SongResponse create(SongRequestDTO.SongDTO req) {
        Song song = songConverter.SongToEntity(req);
        // twoPages는 Entity 기본값(false)로 둔다거나, 별도 업데이트 API에서 설정하도록 분리
        Song saved = songRepository.save(song);
        return songConverter.SongToResponseDTO(saved);
    }

    /** 단건 조회 */
    @Transactional(readOnly = true)
    public SongResponseDTO.SongResponse get(Long id) {
        Song song = getOrThrow(id);
        return songConverter.SongToResponseDTO(song);
    }

    /** 목록 조회 (페이지네이션) */
    @Transactional(readOnly = true)
    public Page<SongResponseDTO.SongResponse> list(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Song> result = songRepository.findAll(pageable);
        return result.map(songConverter::SongToResponseDTO);
    }

    /** 전체 수정 (title, songForm, imagePath) — twoPages는 별도 API로 분리 */
    @Transactional
    public SongResponseDTO.SongResponse update(Long id, SongRequestDTO.SongDTO req) {
        Song song = getOrThrow(id);
        // Converter를 다시 호출해서 imageFile → byte[] 변환
        Song updated = songConverter.SongToEntity(req);
        song.setTitle(updated.getTitle());
        song.setSongForm(updated.getSongForm());
        song.setImageData(updated.getImageData());
        // song.setTwoPages(...) 는 여기서 다루지 않음
        return songConverter.SongToResponseDTO(song);
    }

    /** twoPages 토글/설정 — UI에서 별도 스위치로 다루기 좋음 */
    @Transactional
    public SongResponseDTO.SongResponse updateTwoPages(Long id, boolean twoPages) {
        Song song = getOrThrow(id);
        song.setTwoPages(twoPages);
        return songConverter.SongToResponseDTO(song);
    }

    /** 삭제 */
    @Transactional
    public void delete(Long id) {
        Song song = getOrThrow(id);
        songRepository.delete(song);
    }

    /** 공통: 엔티티 로드 */
    private Song getOrThrow(Long id) {
        return songRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 곡입니다: " + id));
    }
}