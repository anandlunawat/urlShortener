package com.urlshortener.authserver.identity.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "roles")
public class RoleEntity {

    @Id
    private Short id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    protected RoleEntity() {
    }

    public Short getId() {
        return id;
    }

    public String getCode() {
        return code;
    }
}