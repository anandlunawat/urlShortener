package com.urlshortener.authserver.identity.persistence;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity,Short> {
    
    List<RoleEntity> findByCodeIn(Collection<String> codes);

}
