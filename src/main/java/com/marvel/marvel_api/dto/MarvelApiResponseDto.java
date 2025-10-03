package com.marvel.marvel_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MarvelApiResponseDto(MarvelDataDto data) {
}
