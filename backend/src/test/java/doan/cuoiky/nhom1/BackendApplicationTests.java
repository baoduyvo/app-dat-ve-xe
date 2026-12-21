package doan.cuoiky.nhom1;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Cần PostgreSQL và MinIO đang chạy, xem test.excludedGroups trong pom.xml
@Tag("integration")
@SpringBootTest
class BackendApplicationTests {

  @Test
  void contextLoads() {}
}
