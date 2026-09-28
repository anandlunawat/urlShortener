package com.urlshortener.dto;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;

// public class UserRequest {
//     private String mainRedirectUrl;

//     public UserRequest(String url) {
//         this.mainRedirectUrl = url;
//     }

//     public String getRedirectUrl() {
//         return this.mainRedirectUrl;
//     }
// }

public record UserRequest(@NotBlank(message = "URL cannot be blank") @URL(message = "Enter valid Url") String mainRedirectUrl) {}
