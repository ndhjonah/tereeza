package com.tereeza.repository;

import com.tereeza.model.AppUser;
import com.tereeza.model.Role;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    @Query("select u from AppUser u where lower(u.email) = lower(:email)")
    Optional<AppUser> findByEmail(@Param("email") String email);

    List<AppUser> findByAgencyIdAndRoleAndEnabledTrueOrderByFullName(Long agencyId, Role role);
    
    List<AppUser> findByAgencyIdAndRoleInOrderByFullName(Long agencyId, Collection<Role> roles);

    List<AppUser> findByRoleOrderByFullName(Role role);

    @Query("select count(u) > 0 from AppUser u where lower(u.email) = lower(:email)")
    boolean emailTaken(@Param("email") String email);
}
