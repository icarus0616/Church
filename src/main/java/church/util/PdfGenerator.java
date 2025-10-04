package church.util;

import church.domain.Song;
import com.lowagie.text.*;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;
@Component
public class PdfGenerator {

    // 리소스/폰트 경로 예: src/main/resources/fonts/NanumGothic.ttf
    private static final String KOREAN_TTF = "/fonts/NanumGothic.ttf";

    public byte[] generateSongsPdf(List<Song> songs) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4); // A4
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            writer.setCompressionLevel(9);                 // 파일 압축
            document.setMargins(36, 36, 48, 48);           // 좌우 0.5", 위아래 ~0.65"

            // 한글 폰트 준비
            BaseFont bf = BaseFont.createFont(
                    KOREAN_TTF, BaseFont.IDENTITY_H, BaseFont.EMBEDDED
            );
            Font titleFont = new Font(bf, 16, Font.BOLD);
            Font normalFont = new Font(bf, 12);

            document.open();

            for (int i = 0; i < songs.size(); i++) {
                Song song = songs.get(i);

                // 제목
                Paragraph title = new Paragraph(song.getTitle(), titleFont);
                title.setAlignment(Element.ALIGN_CENTER);
                title.setSpacingAfter(8f);
                document.add(title);

                // 송폼
                Paragraph form = new Paragraph("Song Form: " + safe(song.getSongForm()), normalFont);
                form.setSpacingAfter(12f);
                document.add(form);

                // 이미지
                byte[] imgBytes = song.getImageData();
                if (imgBytes != null && imgBytes.length > 0) {
                    try {
                        Image img = Image.getInstance(imgBytes);

                        // 여백을 고려한 최대 영역
                        float maxW = document.getPageSize().getWidth()
                                - document.leftMargin() - document.rightMargin();
                        float maxH = document.getPageSize().getHeight()
                                - document.topMargin() - document.bottomMargin() - 60; // 텍스트 공간 조금 제외

                        img.scaleToFit(maxW, maxH);
                        img.setAlignment(Element.ALIGN_CENTER);
                        document.add(img);
                    } catch (Exception e) {
                        document.add(new Paragraph("⚠ 이미지 로드 실패", normalFont));
                    }
                }

                // twoPages가 true면 한 페이지 더(빈 페이지) 보장
                if (song.isTwoPages()) {
                    document.newPage();
                }

                // 마지막 곡이 아니면 페이지 넘김
                if (i < songs.size() - 1) {
                    document.newPage();
                }
            }

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("PDF 생성 중 오류", e);
        }
    }

    private String safe(String s) {
        return (s == null) ? "" : s;
    }
}
