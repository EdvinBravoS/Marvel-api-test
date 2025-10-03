package com.marvel.marvel_api.service;

import com.marvel.marvel_api.commons.exception.ResourceNotFoundException;
import com.marvel.marvel_api.dto.MarvelApiResponseDto;
import com.marvel.marvel_api.model.response.CharacterDTO;
import com.marvel.marvel_api.repository.LogRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MarvelServices {

    // 1. ESTOS CAMPOS LEEN TUS CLAVES DESDE application.properties
    @Value("${marvel.api.public-key}")
    private String publicKey;

    @Value("${marvel.api.private-key}")
    private String privateKey;

    @Value("${marvel.api.url}")
    private String urlMarvel;

    private final RestTemplate restTemplate = new RestTemplate();

    private final LogService logService;

    public MarvelServices(LogService logService) {
        this.logService = logService;
    }

    public List<CharacterDTO> getCharacters() {
        String endpoint = "characters";
        String url = buildUrlWithAuth(endpoint);
        logService.saveLog(urlMarvel + endpoint);
        MarvelApiResponseDto response = restTemplate.getForObject(url, MarvelApiResponseDto.class);
        if(response != null && response.data() != null && response.data().results() != null){
            return response.data().results().stream()
                    .map(character -> {
                        String imageUrl = character.thumbnail().path() + "." + character.thumbnail().extension();
                        return new CharacterDTO(character.id(), character.name(), imageUrl);
                    })
                    .collect(Collectors.toList());
        }

        return List.of();
    }

    public CharacterDTO getCharacterById(String characterId) {
        String endpoint = "characters/" + characterId;
        String url = buildUrlWithAuth(endpoint);

        logService.saveLog(urlMarvel + endpoint);

        try {
            // INTENTAMOS hacer la llamada a Marvel
            MarvelApiResponseDto response = restTemplate.getForObject(url, MarvelApiResponseDto.class);

            // Si la llamada es exitosa, procesamos la respuesta
            if (response != null && response.data() != null && !response.data().results().isEmpty()) {
                var marvelCharacter = response.data().results().get(0);
                String imageUrl = marvelCharacter.thumbnail().path() + "." + marvelCharacter.thumbnail().extension();
                return new CharacterDTO(marvelCharacter.id(), marvelCharacter.name(), imageUrl);
            } else {
                // Si Marvel responde OK pero sin resultados (raro, pero posible)
                throw new ResourceNotFoundException("Personaje no encontrado con ID: " + characterId);
            }

        } catch (HttpClientErrorException.NotFound ex) {
            // ATRAPAMOS el grito del repartidor (el 404 de Marvel)
            // y lo convertimos en nuestra propia excepción de negocio.
            throw new ResourceNotFoundException("Personaje no encontrado en la API de Marvel con ID: " + characterId);
        }
    }

    private String buildUrlWithAuth(String endpoint) {
        String ts = String.valueOf(System.currentTimeMillis());
        String hash = generateHash(ts);

        return UriComponentsBuilder.fromHttpUrl(urlMarvel + endpoint)
                .queryParam("ts", ts)
                .queryParam("apikey", publicKey)
                .queryParam("hash", hash)
                .toUriString();
    }

    private String generateHash(String ts) {
        try {
            String value = ts + privateKey + publicKey;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] messageDigest = md.digest(value.getBytes());
            BigInteger no = new BigInteger(1, messageDigest);
            String hashtext = no.toString(16);
            while (hashtext.length() < 32) {
                hashtext = "0" + hashtext;
            }
            return hashtext;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al generar el hash MD5", e);
        }
    }
}