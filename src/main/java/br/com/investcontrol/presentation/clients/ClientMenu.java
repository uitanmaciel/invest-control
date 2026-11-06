package br.com.investcontrol.presentation.clients;

import br.com.investcontrol.application.clients.ClientService;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.domain.clients.Client;
import br.com.investcontrol.domain.clients.valueobjects.Name;
import br.com.investcontrol.domain.clients.valueobjects.Phone;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;

import java.util.List;
import java.util.Optional;

public class ClientMenu {

    // The CPF is stored only as an HMAC, so there are no digits to display.
    private static final String MASKED_CPF = "***.***.***-**";

    private final Console console;
    private final ClientService service;

    public ClientMenu(Console console, ClientService service) {
        this.console = console;
        this.service = service;
    }

    public void run() {
        while (true) {
            console.show("\n=== Clientes ===");
            console.show("1) Cadastrar");
            console.show("2) Buscar por nome");
            console.show("3) Atualizar");
            console.show("4) Excluir");
            console.show("0) Voltar");
            try {
                switch (console.readOption("Opção")) {
                    case 1 -> register();
                    case 2 -> select().ifPresent(c -> console.show(describe(c)));
                    case 3 -> update();
                    case 4 -> delete();
                    case 0 -> {
                        return;
                    }
                    default -> console.show("Opção inválida.");
                }
            } catch (BusinessException e) {
                console.show(e.getMessage());
            }
        }
    }

    /** Searches by name and lets the user pick a client; also used by the account menu. */
    public Optional<Client> select() {
        String name = console.read("Parte do nome");
        int page = 1;
        while (true) {
            List<Client> clients = service.findByName(name, page);
            if (clients.isEmpty()) {
                console.show(page == 1 ? "Nenhum cliente encontrado." : "Não há mais resultados.");
                return Optional.empty();
            }
            Optional<Client> chosen = console.choose(clients, this::describe);
            if (chosen.isPresent() || clients.size() < ClientService.PAGE_SIZE
                    || !console.confirm("Ver próxima página?")) {
                return chosen;
            }
            page++;
        }
    }

    private void register() {
        String name = console.read("Nome");
        String cpf = console.read("CPF");
        String email = console.read("E-mail");
        String phone = console.read("Telefone (opcional)");
        service.register(name, cpf, email, phone);
        console.show("Cliente cadastrado.");
    }

    private void update() {
        Optional<Client> chosen = select();
        if (chosen.isEmpty()) {
            return;
        }
        Client current = chosen.get();
        String currentPhone = current.phone().map(Phone::value).orElse("");
        String name = console.read("Nome [" + current.name() + "]");
        String email = console.read("E-mail [" + current.email() + "]");
        String phone = console.read("Telefone [" + currentPhone + "]");
        service.update(current.id(),
                name.isEmpty() ? current.name().value() : name,
                email.isEmpty() ? current.email().value() : email,
                phone.isEmpty() ? currentPhone : phone);
        console.show("Cliente atualizado.");
    }

    private void delete() {
        select().ifPresent(client -> {
            if (console.confirm("Excluir " + client.name() + "?")) {
                service.delete(client.id());
                console.show("Cliente excluído.");
            }
        });
    }

    private String describe(Client c) {
        return c.name() + " | CPF " + MASKED_CPF + " | " + c.email()
                + c.phone().map(t -> " | " + t).orElse("");
    }
}
