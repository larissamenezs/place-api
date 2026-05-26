package br.com.larissa.place_api.service;

import br.com.larissa.place_api.dto.PlaceRequestDTO;
import br.com.larissa.place_api.dto.PlaceResponseDTO;
import br.com.larissa.place_api.model.Place;
import br.com.larissa.place_api.repository.PlaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PlaceService {

    private final PlaceRepository repository;

    public PlaceResponseDTO create(PlaceRequestDTO dto) {
        Place place = Place.builder() //Cria um objeto Place usando Builder
                .name(dto.getName())
                .slug(generateSlug(dto.getName())) //Gera automaticamente o slug baseado no nome
                .city(dto.getCity())
                .state(dto.getState())
                .build();

        return toDTO(repository.save(place)); //??????
    }

    // READ ALL (com filtro opcional por nome)
    public List<PlaceResponseDTO> findAll(String name) {
        List<Place> places = (name != null && !name.isBlank())
                ? repository.findByNameContainingIgnoreCase(name) //Busca filtrando pelo nome
                : repository.findAll();

        return places.stream() //Transforma lista em Stream
                .map(this::toDTO) //Converte cada Place em ResponseDTO
                .collect(Collectors.toList()); //Transforma novamente em lista

    }

    //READ ONE
    public PlaceResponseDTO findById(Long id) {
        Place place = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Place não encontrado com id: " + id));
        return toDTO(place); //Converte a entidade em DTO e retorna
    }

    public PlaceResponseDTO update(Long id, PlaceRequestDTO dto) {
        Place place = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Place não encontrado com id: " + id));

        place.setName(dto.getName());
        place.setSlug(generateSlug(dto.getName()));
        place.setCity(dto.getCity());
        place.setState(dto.getState());

        return toDTO(repository.save(place));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Place não encontrado com id: " + id);
        }
        repository.deleteById(id);
    }

    //----Helpers------
    private String generateSlug(String name) {
        return Normalizer.normalize(name, Normalizer.Form.NFD) //Remove acentos
                .replaceAll("[\\p{InCombiningDiacriticalMarks}]", "") //Remove marcas de acentuação
                .toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "") //Remove símbolos estranhos
                .trim() //Remove espaços do começo/fim
                .replaceAll("\\s+", "-"); //Espaços se transformam em hífens
    }

    private PlaceResponseDTO toDTO(Place place) {
        return PlaceResponseDTO.builder() //Cria DTO usando Builder
                .id(place.getId())
                .name(place.getName())
                .slug(place.getSlug())
                .city(place.getCity())
                .state(place.getCity())
                .createdAt(place.getCreatedAt())
                .updatedAt(place.getUpdatedAt())
                .build(); //transforma a entidade Place em DTO
    }
}
