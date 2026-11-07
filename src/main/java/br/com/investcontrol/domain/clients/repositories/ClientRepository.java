package br.com.investcontrol.domain.clients.repositories;

import br.com.investcontrol.domain.clients.Client;
import br.com.investcontrol.domain.clients.valueobjects.Name;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientRepository {

    /** Persists a new client and returns the generated id. */
    UUID add(Client client);
    void update(Client client);
    void delete(UUID id);
    Optional<Client> findById(UUID id);
    List<Client> findByName(Name name, Pagination pagination);
    List<Client> listAll(Pagination pagination);
}
