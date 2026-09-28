package com.urlshortener.service.urlservice;

import org.springframework.stereotype.Service;

import com.urlshortener.dto.UserRequest;
import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.model.UrlModel;
import com.urlshortener.repository.UrlRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

// @Service()
public class UrlService {

    private UrlRepository urlRepository;

    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    public List<UrlModel> getAllUrls() {
        // Implement the logic to retrieve all URLs using the UrlRepository
        List<UrlModel> xyz = new ArrayList<>();
        xyz.add(new UrlModel());
        return xyz; // Placeholder implementation
    }

    public String insertUrlModel(UserRequest redirectUrl) {
         
        // UrlModel savedUrl = urlRepository.insertUrlModel(
        //     new UrlModel(redirectUrl.mainRedirectUrl())
        // );

        // String hashedUrlString = Base62.encode(savedUrl.getId());

        // return "http://localhost:8081/url/" + hashedUrlString; // Placeholder implementation
        return "";
    }

    public String getUrlById(String id) {
        // Implement the logic to retrieve the URL by ID using the UrlRepository
        // long decodedId = Base62.decode(id);
        // UrlModel url = urlRepository.findById(decodedId)
        // .orElseThrow(() -> new InvalidUrlException("URL not found"));
        // System.out.println("Retrieving URL for ID: " + id + " with URL: " + url.getRedirectUrl());
        // return url.getRedirectUrl(); // Placeholder implementation
        return "";
    }


    public void myMethod() {
        List<Integer> list = IntStream.range(0, 1000)
                                .parallel()
                                .boxed()
                                .collect(Collectors.toList());  
        
        int sum = list.stream().reduce(0,Integer::sum);

        System.out.println(sum);

        IntStream sdf = IntStream.iterate(1, x -> x * x);

        Stream<Integer> ew = Stream.iterate(1, (x) -> x + 1).map(x -> x * 2);
        ew.forEach(System.out::println);
        ew.collect(Collectors.counting());

        Stream.iterate(1, n -> n + 1)
            .filter(n -> n % 2 == 0)
            .peek(System.out::println)
            .map(n -> n * 10)
            .limit(5)
            .forEach(System.out::println);

        List<Integer> ddsad = IntStream.rangeClosed(1, 100).boxed().collect(Collectors.toList());
                                            
    }

}
