package church.wep.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class PptRequestDTO {

    @Setter
    @Getter
    public static class  BugsPptRequestDto{
            List<String> urls;   // 벅스 곡 URL 목록
    }



    @Setter
    @Getter
    public static class SongLyricsDTO{
        String title;               // 곡 제목
        List<String> lyrics;        // 가사 줄
    }

    @Setter
    @Getter
    public static class  BugsRequestDto{
        String url;
    }

}
