package br.com.larissa.place_api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PlaceRequestDTO { //Representa os dados que o usuário ENVIA para a API.

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    @NotBlank(message = "Cidade é obrigatória")
    private String city;

    @NotBlank(message = "Estado é obrigatório")
    private String state;
}
