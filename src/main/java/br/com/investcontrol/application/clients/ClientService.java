package br.com.investcontrol.application.clients;

import br.com.investcontrol.domain.clients.Client;
import br.com.investcontrol.domain.clients.valueobjects.ProtectedCpf;
import br.com.investcontrol.domain.clients.valueobjects.Email;
import br.com.investcontrol.domain.clients.valueobjects.Name;
import br.com.investcontrol.domain.clients.valueobjects.Phone;
import br.com.investcontrol.domain.clients.repositories.ClientRepository;
import br.com.investcontrol.domain.clients.services.CpfProtector;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Client use cases: only orchestrates. Rules and validations live in the domain. */
public class ClientService {

    public static final int PAGE_SIZE = 10;

    private final ClientRepository repository;
    private final CpfProtector cpfProtector;

    public ClientService(ClientRepository repository, CpfProtector cpfProtector) {
        this.repository = repository;
        this.cpfProtector = cpfProtector;
    }

    public UUID register(String name, String cpf, String email, String phone) {
        return repository.add(Client.create(
                Name.of(name), ProtectedCpf.of(cpf, cpfProtector), Email.of(email), Phone.ofNullable(phone)));
    }

    public void update(UUID id, String name, String email, String phone) {
        Client client = find(id);
        client.changeDetails(Name.of(name), Email.of(email), Phone.ofNullable(phone));
        repository.update(client);
    }

    public void delete(UUID id) {
        find(id);
        repository.delete(id);
    }

    public Optional<Client> findById(UUID id) {
        return repository.findById(id);
    }

    public List<Client> listAll(int page) {
        return repository.listAll(Pagination.of(page, PAGE_SIZE));
    }

    public List<Client> findByName(String name, int page) {
        return repository.findByName(Name.of(name), Pagination.of(page, PAGE_SIZE));
    }

    private Client find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException("Cliente não encontrado."));
    }
}
