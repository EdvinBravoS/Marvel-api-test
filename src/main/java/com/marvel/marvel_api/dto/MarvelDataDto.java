package com.marvel.marvel_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MarvelDataDto(List<MarvelCharacterDto> results) { }
