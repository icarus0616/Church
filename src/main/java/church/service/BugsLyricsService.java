package church.service;

import church.wep.dto.PptRequestDTO;
import org.apache.poi.common.usermodel.fonts.FontGroup;
import org.apache.poi.sl.usermodel.ShapeType;
import org.apache.poi.sl.usermodel.TextParagraph;
import org.apache.poi.xslf.usermodel.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class BugsLyricsService {

    // ====== 여기만 바꾸면 폰트/사이즈 전체 적용 ======
    // 폰트 이름 예시: Windows → "Malgun Gothic"(맑은 고딕), "눈누 기초고딕 Regular"
    //                 macOS → "Apple SD Gothic Neo", "눈누 기초고딕 Regular"
    private static final String FONT_COVER = "눈누 기초고딕 Regular";
    private static final String FONT_LYLICS_TITLE = "눈누 기초고딕 Regular";

    // 사이즈: null이면 슬라이드 높이에 비례(자동). 숫자를 넣으면 pt 고정.
    private static final Double COVER_PT_OVERRIDE = 50.0;
    private static final Double TITLE_PT_OVERRIDE = 36.0;
    private static final Double LYRIC_PT_OVERRIDE = 36.0;

    private static final String COVER_TITLE = LocalDate.now().toString() + " 청년부 예배 찬양"; // ✅ 고정 표지 제목

    public byte[] createPptFromBugs(PptRequestDTO.BugsPptRequestDto request) throws Exception {
        XMLSlideShow ppt = new XMLSlideShow(); // ✅ 기본 슬라이드 크기 사용(720×540pt)
// ✅ 페이지 크기: 너비 25.4cm, 높이 14.29cm (대략 16:9 = 10in × 5.625in)
        ppt.setPageSize(new java.awt.Dimension(
                720,   // 25.4cm = 10in → 720pt
               405   // 14.29cm ≈ 5.626in → ≈405pt
        ));

        // 슬라이드 크기(POI는 pt단위). 파워포인트 기본: 10in×7.5in → 720×540pt
        Dimension sz = ppt.getPageSize();

        // 공통 레이아웃(비율 기반)
        int hMargin = (int) (sz.width * 0.05);           // 좌우 5% 여백
        int coverTop = (int) (sz.height * 0.30);         // 표지 텍스트 상단 Y(30%)
        int coverHeight = (int) (sz.height * 0.40);      // 표지 텍스트 높이(40%)

        int titleTop = (int) (sz.height * 0.30);         // 제목 슬라이드 상단(30%)
        int titleHeight = (int) (sz.height * 0.40);      // 제목 슬라이드 높이(40%)

        int lyricTop = (int) (sz.height * 0.28);         // 가사 슬라이드 상단(28%)
        int lyricHeight = (int) (sz.height * 0.44);      // 가사 슬라이드 높이(44%)
/*
        //글꼴 사이즈는 따로 수정할 수 있게 빼둠
        // 글꼴 크기도 슬라이드 높이에 비례
        double coverFontSize = sz.height * 0.13; // 대략 70pt @540pt 기준
        double titleFontSize = sz.height * 0.11; // 대략 60pt
        double lyricFontSize = sz.height * 0.074; // 대략 40pt
*/
// 자동 폰트 크기(슬라이드 높이 비례)
        double coverAutoPt = sz.height * 0.13;  // ~70pt
        double titleAutoPt = sz.height * 0.11;  // ~60pt
        double lyricAutoPt = sz.height * 0.074; // ~40pt
        double coverPt = (COVER_PT_OVERRIDE != null) ? COVER_PT_OVERRIDE : coverAutoPt;
        double titlePt = (TITLE_PT_OVERRIDE != null) ? TITLE_PT_OVERRIDE : titleAutoPt;
        double lyricPt = (LYRIC_PT_OVERRIDE != null) ? LYRIC_PT_OVERRIDE : lyricAutoPt;


        // 0) 표지
        XSLFSlide cover = ppt.createSlide();
        cover.getBackground().setFillColor(Color.white);

        XSLFTextBox coverBox = cover.createTextBox();
        coverBox.setAnchor(new Rectangle(hMargin, coverTop, sz.width - hMargin * 2, coverHeight));
        XSLFTextParagraph cp = coverBox.addNewTextParagraph();
        cp.setTextAlign(TextParagraph.TextAlign.CENTER);
        XSLFTextRun cr = cp.addNewTextRun();
        cr.setText(COVER_TITLE);
        cr.setFontFamily(FONT_COVER);     // ✅ 표지 폰트
        cr.setFontColor(Color.WHITE);
        cr.setFontSize(coverPt);          // ✅ 표지 폰트 크기

        // 1) 곡별 처리
        for (String url : request.getUrls()) {
            Document doc = Jsoup.connect(url).userAgent("Mozilla/5.0").get();

            // 제목 (곡 제목은 h1)
            String title = doc.selectXpath("//*[@id=\"container\"]/header/div/h1").text();

            // 가사 파싱 (A → B → C 순서로 fallback)
            String rawLyrics = null;

            // (A) xmp/text()
            Elements xmpTextNodes = doc.selectXpath("/html/body/div[2]/div[2]/article/section[2]/div/div/xmp/text()");
            if (!xmpTextNodes.isEmpty()) {
                rawLyrics = xmpTextNodes.text();
            }

            // (B) xmp 전체 텍스트(줄바꿈 보존)
            if (rawLyrics == null || rawLyrics.isBlank()) {
                Elements xmpEls = doc.selectXpath("/html/body/div[2]/div[2]/article/section[2]/div/div/xmp");
                if (!xmpEls.isEmpty() && xmpEls.first() != null) {
                    rawLyrics = xmpEls.first().wholeText();
                }
            }

            // (C) 기타 컨테이너
            if (rawLyrics == null || rawLyrics.isBlank()) {
                rawLyrics = doc.select("div.lyricsContainer, div.lyrics").text();
            }

            if (rawLyrics == null || rawLyrics.isBlank()) {
                throw new IllegalStateException("가사를 찾지 못했습니다: " + url);
            }

            // 줄바꿈 정규화 및 분리
            String normalized = rawLyrics.replace("\r\n", "\n").replace("\r", "\n");
            List<String> lines = Arrays.stream(normalized.split("\n"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
/*

            // 1-1) 곡 제목 슬라이드
            XSLFSlide titleSlide = ppt.createSlide();
            titleSlide.getBackground().setFillColor(Color.WHITE); // ✅ 흰 배경

            XSLFTextBox titleBox = titleSlide.createTextBox();
            titleBox.setAnchor(new Rectangle(hMargin, titleTop, sz.width - hMargin * 2, titleHeight));
            XSLFTextParagraph tp = titleBox.addNewTextParagraph();
            tp.setTextAlign(TextParagraph.TextAlign.CENTER);
            XSLFTextRun tr = tp.addNewTextRun();
            tr.setText(title);
            tr.setFontFamily(FONT_TITLE);  // ✅ 제목 폰트
            tr.setFontColor(Color.WHITE);  // ✅ 흰 배경이므로 검정 글자
            tr.setFontSize(titlePt);       // ✅ 제목 폰트 크기
*/
            //곡 제목 페이지
            addSongTitleSlideLikeSlide2(ppt, title, "새생명교회 本 청년부 (NEWLIFE_CHURCH_YOUTH)",titlePt, FONT_LYLICS_TITLE);

            // 1-2) 가사 슬라이드 (2줄씩)
            for (int i = 0; i < lines.size(); i += 2) {
                XSLFSlide slide = ppt.createSlide();
                slide.getBackground().setFillColor(Color.BLACK);

                XSLFTextBox tb = slide.createTextBox();
                tb.setAnchor(new Rectangle(hMargin, lyricTop, sz.width - hMargin * 2, lyricHeight));

                // 1행
                XSLFTextParagraph p1 = tb.addNewTextParagraph();
                p1.setTextAlign(TextParagraph.TextAlign.CENTER);
                XSLFTextRun r1 = p1.addNewTextRun();
                setFontAllGroups(r1, FONT_LYLICS_TITLE);  // ✅ 폰트 지정
                r1.setText(lines.get(i));
                r1.setFontColor(Color.WHITE);
                r1.setFontSize(lyricPt);


                // 2행
                if (i + 1 < lines.size()) {
                    XSLFTextParagraph p2 = tb.addNewTextParagraph();
                    p2.setTextAlign(TextParagraph.TextAlign.CENTER);
                    XSLFTextRun r2 = p2.addNewTextRun();
                    setFontAllGroups(r2, FONT_LYLICS_TITLE);  // ✅ 폰트 지정
                    r2.setText(lines.get(i + 1));
                    r2.setFontColor(Color.WHITE);
                    r2.setFontSize(lyricPt);
                }
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ppt.write(out);
        ppt.close();
        return out.toByteArray();
    }

    // 배경을 확실히 흰색으로 칠하는 유틸 (항상 제일 먼저 호출)
    private static void paintSolidBackground(XSLFSlide slide, Color color) {
        Dimension sz = slide.getSlideShow().getPageSize();
        XSLFAutoShape bg = slide.createAutoShape();
        bg.setShapeType(ShapeType.RECT);
        bg.setAnchor(new java.awt.Rectangle(0, 0, sz.width, sz.height)); // 전체 영역
        bg.setFillColor(color);
        bg.setLineColor(null);
    }

    // 모든 스크립트 그룹에 동일 폰트 지정 (한글/영문 섞여도 안정)
    private static void setFontAllGroups(XSLFTextRun r, String fontName) {
        r.setFontFamily(fontName); // LATIN
        r.setFontFamily(fontName, FontGroup.EAST_ASIAN);
        r.setFontFamily(fontName, FontGroup.COMPLEX_SCRIPT);
    }

    private void addSongTitleSlideLikeSlide2(XMLSlideShow ppt, String songTitle,
                                             String footerText, Double titlePtOrNull, String fontName) {

        Dimension sz = ppt.getPageSize();
        XSLFSlide slide = ppt.createSlide();
        paintSolidBackground(slide, Color.WHITE); // 항상 흰 배경

        final String FONT = (fontName != null ? fontName : FONT_LYLICS_TITLE);

        // ===== 타이틀 박스 비율(기존 값 유지) =====
        final double TTL_LEFT = 0.155, TTL_TOP = 0.40, TTL_W = 0.677, TTL_H = 0.11;

        // ===== 상단 라벨 "예배의 찬양" =====
        XSLFAutoShape label = slide.createAutoShape();
        label.setShapeType(ShapeType.ROUND_RECT);
        label.setAnchor(rectPct(sz, 0.154, 0.30, 0.235, 0.09));
        label.setLineColor(new Color(255,153,255));
        label.setLineWidth(1.0);
        label.setFillColor(null);

        XSLFTextParagraph lp = label.addNewTextParagraph();
        lp.setTextAlign(TextParagraph.TextAlign.CENTER);
        XSLFTextRun lr = lp.addNewTextRun();
        setFontAllGroups(lr, FONT);
        lr.setText("예배의 찬양");
        lr.setFontSize(24.0);
        lr.setFontColor(Color.BLACK);

        // ===== 메인 타이틀(곡 제목) =====
        XSLFAutoShape main = slide.createAutoShape();
        try { main.setShapeType(ShapeType.SNIP_2_DIAG_RECT); }
        catch (IllegalArgumentException ignore) { main.setShapeType(ShapeType.RECT); }
        main.setAnchor(rectPct(sz, TTL_LEFT, TTL_TOP, TTL_W, TTL_H));
        main.setLineColor(null);
        main.setFillColor(null);

        XSLFTextParagraph tp = main.addNewTextParagraph();
        tp.setTextAlign(TextParagraph.TextAlign.CENTER);
        XSLFTextRun tr = tp.addNewTextRun();
        setFontAllGroups(tr, FONT);
        tr.setText(songTitle);
        double titlePt = (TITLE_PT_OVERRIDE != null) ? TITLE_PT_OVERRIDE
                : (titlePtOrNull != null ? titlePtOrNull : 36.0);
        tr.setFontSize(titlePt);
        tr.setFontColor(new Color(0, 176, 240));

        // ===== 구분선(타이틀 박스 하단에서 더 띄우기) =====
        final double LINE_W = 0.669;
        final double LINE_LEFT = 0.154; // 원래 좌표 유지 (원하면 타이틀 기준 가운데 정렬로 바꿀 수 있음)
        final double GAP_BELOW_TITLE = 0.015; // 슬라이드 높이의 1.5% 만큼 여유
        double lineTop = TTL_TOP + TTL_H + GAP_BELOW_TITLE;

        XSLFAutoShape line = slide.createAutoShape();
        line.setShapeType(ShapeType.LINE);
        line.setAnchor(rectPct(sz, LINE_LEFT, lineTop, LINE_W, 0.0));
        line.setLineColor(Color.BLACK);
        line.setLineWidth(1.0);

        // (선도 타이틀 중앙에 맞추고 싶으면)
        // double lineLeftCentered = TTL_LEFT + (TTL_W - LINE_W) / 2.0;
        // line.setAnchor(rectPct(sz, lineLeftCentered, lineTop, LINE_W, 0.0));

        // ===== 하단 푸터 =====
        XSLFTextBox footer = slide.createTextBox();
        footer.setAnchor(rectPct(sz, 0.075, 0.750, 0.850, 0.074));
        XSLFTextParagraph fp = footer.addNewTextParagraph();
        fp.setTextAlign(TextParagraph.TextAlign.CENTER);
        XSLFTextRun fr = fp.addNewTextRun();
        setFontAllGroups(fr, FONT);
        fr.setText(footerText != null ? footerText : "새생명교회 本 청년부 (NEWLIFE_CHURCH_YOUTH)");
        fr.setFontSize(24.0);
        fr.setFontColor(new Color(22, 116, 90));
    }

    //도형 및 텍스트박스 생성시 비율화
    private static Rectangle rectPct(Dimension sz,
                                     double leftPct, double topPct,
                                     double widthPct, double heightPct) {
        int x = (int)Math.round(sz.width  * leftPct);
        int y = (int)Math.round(sz.height * topPct);
        int w = (int)Math.round(sz.width  * widthPct);
        int h = (int)Math.round(sz.height * heightPct);
        return new Rectangle(x, y, w, h);
    }
}
