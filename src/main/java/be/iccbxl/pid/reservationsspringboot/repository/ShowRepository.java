package be.iccbxl.pid.reservationsspringboot.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import be.iccbxl.pid.reservationsspringboot.model.Location;
import be.iccbxl.pid.reservationsspringboot.model.Show;

public interface ShowRepository extends JpaRepository<Show, Long> {
    Show findBySlug(String slug);

    Show findByTitle(String title);

    List<Show> findByLocation(Location location);

    Show findById(long id);

    @Query("""
            select s from Show s left join s.location l
            where (s.title like concat('%', :keyword, '%') or s.description like concat('%', :keyword, '%'))
            and (:locationId is null or l.id = :locationId)
            and (:bookable is null or s.bookable = :bookable)
            """)
    Page<Show> search(@Param("keyword") String keyword,
                      @Param("locationId") Long locationId,
                      @Param("bookable") Boolean bookable,
                      Pageable pageable);
}