package church.domain;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Song {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)        // 곡명
    private String title;

    @Column(nullable = false)        // 송폼 (예: AABA, Verse–Chorus)
    private String songForm;

    @Lob
    @Column(columnDefinition = "LONGBLOB") // MySQL의 경우
    private byte[] imageData;

    @Column(nullable = false)        // 이 곡을 몇 페이지로 뽑을지
    private boolean twoPages;
}