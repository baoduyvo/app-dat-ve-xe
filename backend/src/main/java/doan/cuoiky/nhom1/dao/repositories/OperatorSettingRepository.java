package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group2.OperatorSetting;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OperatorSettingRepository
    extends JpaRepository<OperatorSetting, Long>, JpaSpecificationExecutor<OperatorSetting> {

  @Query(
      """
            SELECT os
            FROM OperatorSetting os
            JOIN os.operator o
            WHERE os.id = :opSettingId
              AND o.id = :opId
            """)
  Optional<OperatorSetting> findByOperatorSettingIdAndOperatorId(
      @Param("opSettingId") Integer opSettingId, @Param("opId") Integer opId);

  @Query(
      nativeQuery = true,
      value =
          """
            SELECT * FROM operator_settings WHERE operators_id = :id
            """)
  List<OperatorSetting> findByOperatorSettingOperatorId(@Param("id") Long id);
}
