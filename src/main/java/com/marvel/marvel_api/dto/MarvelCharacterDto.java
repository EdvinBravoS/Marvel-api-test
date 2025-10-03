package com.marvel.marvel_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MarvelCharacterDto(long id, String name, ThumbnailDto thumbnail) { }
