package com.aadhaarkyc.application.repository;
import com.aadhaarkyc.application.model.Role;

import jakarta.transaction.Transactional;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;       

import java.util.List;
import java.util.Optional;

import com.aadhaarkyc.application.model.User;
@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByName(Role.RoleName name);

    boolean existsByName(Role.RoleName name);

    List<Role> findByIsDefault(Boolean isDefault);

    List<Role> findAllByOrderByNameAsc();

    @Query("""
        SELECT r FROM Role r
        WHERE r.name IN ('ROLE_ADMIN', 'ROLE_VERIFIER', 'ROLE_AUDITOR')
    """)
    List<Role> findAdministrativeRoles();
}
// @Repository
// public interface RoleRepository extends JpaRepository<Role, Integer> {

//     /* ================= BASIC ================= */

//     Optional<Role> findByName(Role.RoleName name);

//     boolean existsByName(Role.RoleName name);

//     List<Role> findByIsDefault(Boolean isDefault);

//     List<Role> findAllByOrderByNameAsc();

//     /* ================= USER – ROLE ================= */

//     @Query("SELECT r FROM Role r JOIN r.users u WHERE u.id = :userId")
//     List<Role> findRolesByUserId(@Param("userId") Integer userId);

//     @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END " +
//            "FROM Role r JOIN r.users u WHERE u.id = :userId AND r.name = :roleName")
//     boolean userHasRole(
//             @Param("userId") Integer userId,
//             @Param("roleName") Role.RoleName roleName
//     );

//     /* ================= SEARCH ================= */

//     @Query("SELECT r FROM Role r WHERE LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
//     List<Role> searchByDescription(@Param("keyword") String keyword);

//     /* ================= BULK UPDATES ================= */

//     @Modifying
//     @Transactional
//     @Query("UPDATE Role r SET r.isDefault = :isDefault WHERE r.id = :roleId")
//     int updateDefaultStatus(
//             @Param("roleId") Integer roleId,
//             @Param("isDefault") Boolean isDefault
//     );

//     /* ================= SYSTEM ROLES ================= */

//     @Query("SELECT r FROM Role r WHERE r.name IN ('ROLE_USER', 'ROLE_ADMIN')")
//     List<Role> findSystemDefaultRoles();
// @Query("SELECT u FROM User u WHERE u.role.name IN :roleNames")
// List<User> findByRoles(@Param("roleNames") List<Role.RoleName> roleNames);
//     @Query("SELECT r FROM Role r WHERE r.name IN ('ROLE_ADMIN', 'ROLE_VERIFIER', 'ROLE_AUDITOR')")
//     List<Role> findAdministrativeRoles();
// }
