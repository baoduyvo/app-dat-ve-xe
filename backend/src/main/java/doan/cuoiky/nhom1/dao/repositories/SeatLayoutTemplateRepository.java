package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group4.SeatLayoutTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatLayoutTemplateRepository extends JpaRepository<SeatLayoutTemplate, Long> {}
