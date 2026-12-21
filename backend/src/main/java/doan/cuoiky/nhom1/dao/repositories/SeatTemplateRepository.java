package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group4.SeatTemplate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatTemplateRepository extends JpaRepository<SeatTemplate, Long> {

  List<SeatTemplate> findAllByLayoutId(Long seatLayoutId);
}
