package com.example.newsproducer.domain;

public record News(String id, NewsType type, CountryCode countryCode, String title) {
}
