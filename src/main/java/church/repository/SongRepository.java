package church.repository;

import church.domain.Song;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SongRepository extends JpaRepository<Song, Long> {
    boolean existsByTitle(String title);
    List<Song> findByTitleIn(List<String> titles);
}