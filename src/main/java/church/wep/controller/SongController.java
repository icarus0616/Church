package church.wep.controller;


import church.service.SongPdfService;
import church.service.SongService;
import church.wep.dto.SongRequestDTO;
import church.wep.dto.SongResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/")
public class SongController {

    private final SongPdfService songPdfService;
    private final SongService songService;

    /**
     * 곡 생성
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "곡 생성", description = "multipart/form-data로 곡 정보와 이미지를 업로드")
    public ResponseEntity<SongResponseDTO.SongResponse> create(
            @ModelAttribute SongRequestDTO.SongDTO req
    ) {
        return ResponseEntity.ok(songService.create(req));
    }

    /**
     * 단건 조회
     */
    @GetMapping("/{id}")
    @Operation(summary = "기존 곡 확인", description = "아이디 값으로 해당 곡 조회")
    public ResponseEntity<SongResponseDTO.SongResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(songService.get(id));
    }

    /**
     * 목록 조회 (페이지네이션)
     */
    @GetMapping
    @Operation(summary = "기존 모든 곡 확인", description = "기존 모든 곡 조회")
    public ResponseEntity<Page<SongResponseDTO.SongResponse>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(songService.list(page, size));
    }

    /**
     * 전체 수정 (title, songForm, imagePath)
     */
    @PutMapping("/{id}")
    @Operation(summary = "기존 곡 설정 후 수정", description = "아이디 값으로 해당 곡 설정 후 변경점 있을시 기입")
    public ResponseEntity<SongResponseDTO.SongResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SongRequestDTO.SongDTO req
    ) {
        return ResponseEntity.ok(songService.update(id, req));
    }

    /**
     * 삭제
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "아이디로 곡 설정 후 삭제", description = "아이디 값으로 해당 곡 설정 후 삭제")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        songService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(
            value = "/pdf",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_PDF_VALUE
    )
    @Operation(summary = "기존 곡명으로 PDF 생성", description = "제목 목록을 받아 곡 정보를 PDF로 반환")
    public ResponseEntity<byte[]> generateSongsPdf(@RequestBody List<String> titles) {
        if (titles == null || titles.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        byte[] pdfBytes = songPdfService.generatePdfByTitles(titles);
        if (pdfBytes == null || pdfBytes.length == 0) {
            return ResponseEntity.noContent().build();
        }

        String cd = "attachment; filename=\"songs.pdf\"; filename*=UTF-8''songs.pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, cd)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}