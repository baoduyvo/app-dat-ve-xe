package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

  @Query(
      """
            SELECT v
            FROM Vehicle v
            JOIN v.operator o
            WHERE v.id = :vehicleId
              AND v.operator.id = :opId
            """)
  Optional<Vehicle> findByVehicleIdAndOperatorId(
      @Param("vehicleId") Long vehicleId, @Param("opId") Long opId);

  @Query(
      nativeQuery = true,
      value = """
            SELECT * FROM vehicles WHERE operators_id = :opId
            """)
  List<Vehicle> findByVehicleOperatorId(@Param("opId") Long opId);

  Optional<Vehicle> findById(Long id);
}
