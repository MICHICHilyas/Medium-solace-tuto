package com.example.newsproducer.controller;

import com.example.newsproducer.domain.CountryCode;
import com.example.newsproducer.domain.NewsType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateNewsRequest(@NotNull NewsType type,
                                @NotNull CountryCode countryCode,
                                @NotBlank String title) {
}
