package church.wep.controller;

import church.service.BugsLyricsService;
import church.wep.dto.PptRequestDTO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@RestController
@RequestMapping("/ppt")
public class BugsLyricsController {
    private final BugsLyricsService bugsLyricsService;

    // ✅ 생성자에서 주입
    public BugsLyricsController(BugsLyricsService bugsLyricsService) {
        this.bugsLyricsService = bugsLyricsService;
    }

    @PostMapping("/bugs")
    public ResponseEntity<byte[]> createPptFromBugs(@RequestBody PptRequestDTO.BugsPptRequestDto request) throws Exception {
        byte[] pptBytes = bugsLyricsService.createPptFromBugs(request);

        // 파일명 생성 (LocalDate 포함)
        String rawFilename = LocalDate.now() + "_본청년부_예배.pptx";
        String encodedFilename = URLEncoder.encode(rawFilename, StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(pptBytes);

    }
}
