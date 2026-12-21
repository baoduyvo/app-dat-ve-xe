package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group1.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Long> {}
