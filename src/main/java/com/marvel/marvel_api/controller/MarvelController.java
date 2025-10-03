package com.marvel.marvel_api.controller;

import com.marvel.marvel_api.model.response.CharacterDTO;
import com.marvel.marvel_api.service.MarvelServices;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/marvel")
public class MarvelController {
    private final MarvelServices marvelServices;

    public MarvelController(MarvelServices marvelServices) {
        this.marvelServices = marvelServices;
    }

    @GetMapping("/characters")
    public List<CharacterDTO> getCharacters(){
        return marvelServices.getCharacters();
    }

    @GetMapping("/characters/{id}")
    public CharacterDTO getCharactersById(@PathVariable String id){
        return marvelServices.getCharacterById(id);
    }
}
