package com.example.newsproducer.service;

import com.example.newsproducer.domain.CountryCode;
import com.example.newsproducer.domain.News;
import com.example.newsproducer.domain.NewsType;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class RandomNewsGenerator {

    public News generate(String id) {
        NewsType[] newsTypes = NewsType.values();
        NewsType newsType = newsTypes[random.nextInt(newsTypes.length)];

        CountryCode[] countries = CountryCode.values();
        CountryCode countryCode = countries[random.nextInt(countries.length)];

        String title = "Random news about %s in %s".formatted(newsType, countryCode);

        return new News(id, newsType, countryCode, title);
    }

    private static final Random random = new Random();
}
