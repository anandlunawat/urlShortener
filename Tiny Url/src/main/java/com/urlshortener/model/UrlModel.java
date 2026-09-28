package com.urlshortener.model;

import jakarta.persistence.*;

// @Entity()
@Table(name = "urls_mapper")
public class UrlModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String redirectUrl;

    public UrlModel() {
    }

    public UrlModel(String redirectUrlString) {
        this.redirectUrl = redirectUrlString;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public Long getId() {
        return id;
    }
}
