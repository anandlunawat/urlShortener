package com.urlshortener.controller;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.net.URI;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.urlshortener.dto.UserRequest;
import com.urlshortener.model.UrlModel;
import com.urlshortener.service.urlservice.UrlService;

import jakarta.validation.Valid;

// @RequestMapping("/url")
// @RestController
public class UrlController {

    private UrlService urlService;

    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Void> getById(@PathVariable("id") String id) {
        return ResponseEntity
            .status(HttpStatus.TEMPORARY_REDIRECT) // 307
            .location(URI.create(urlService.getUrlById(id)))
            .cacheControl(CacheControl.maxAge(15,TimeUnit.DAYS))
            .build();
    }

    @PostMapping("/insert")
    @ResponseStatus(HttpStatus.CREATED)
    public String insertUrl(@Valid @RequestBody UserRequest url) {
        return urlService.insertUrlModel(url);
    } 



    @GetMapping("/all")
    public List<UrlModel> getAll() {
        return urlService.getAllUrls();
    }
}
