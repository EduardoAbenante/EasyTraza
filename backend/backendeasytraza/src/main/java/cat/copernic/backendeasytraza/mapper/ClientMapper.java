package cat.copernic.backendeasytraza.mapper;

import cat.copernic.backendeasytraza.dto.ClientCreateDTO;
import cat.copernic.backendeasytraza.dto.ClientDTO;
import cat.copernic.backendeasytraza.entities.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientDTO toDTO(Client client) {
        if (client == null) return null;

        return new ClientDTO(
                client.getId(),
                client.getNom(),
                client.getCognom(),
                client.getNif(),
                client.getTelefon(),
                client.getEmail(),
                client.getObservacions()
        );
    }

    public Client toEntity(ClientCreateDTO dto) {
        if (dto == null) return null;

        Client client = new Client();
        client.setNom(dto.getNom());
        client.setCognom(dto.getCognom());
        client.setNif(dto.getNif());
        client.setTelefon(dto.getTelefon());
        client.setEmail(dto.getEmail());
        client.setObservacions(dto.getObservacions());

        return client;
    }

    public void updateEntity(Client client, ClientCreateDTO dto) {
        if (dto == null || client == null) return;

        client.setNom(dto.getNom());
        client.setCognom(dto.getCognom());
        client.setTelefon(dto.getTelefon());
        client.setNif(dto.getNif());
        client.setEmail(dto.getEmail());
        client.setObservacions(dto.getObservacions());
    }
}