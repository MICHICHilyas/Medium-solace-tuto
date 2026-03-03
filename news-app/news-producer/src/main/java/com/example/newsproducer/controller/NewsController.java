package com.example.newsproducer.controller;

import com.example.newsproducer.domain.News;
import com.example.newsproducer.publisher.NewsPublisher;
import com.example.newsproducer.service.RandomNewsGenerator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsPublisher newsPublisher;
    private final RandomNewsGenerator randomNewsGenerator;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Mono<News> createNews(@Valid @RequestBody CreateNewsRequest request) {
        News news = new News(UUID.randomUUID().toString(), request.type(), request.countryCode(), request.title());
        return newsPublisher.send(news);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "/random", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<News> createRandomNews(@Valid @RequestBody CreateRandomNewsRequest request) {
        return Flux.range(0, request.number())
                .delayElements(Duration.ofMillis(request.delayInMillis()))
                .map(i -> randomNewsGenerator.generate(UUID.randomUUID().toString()))
                .flatMap(newsPublisher::send);
    }
}
