package br.com.investcontrol.presentation.clients;

import br.com.investcontrol.application.clients.ClientService;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;
import br.com.investcontrol.domain.clients.Client;
import br.com.investcontrol.domain.clients.valueobjects.Phone;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;

import java.util.List;
import java.util.Optional;

public class ClientMenu {

    // The CPF is stored only as an HMAC, so there are no digits to display.
    private static final String MASKED_CPF = "***.***.***-**";
    private static final String TITLE = "Clientes";
    private static final String HINT = "Cadastre, consulte e mantenha os dados dos clientes.";
    private static final List<String> HEADERS = List.of("Nome", "CPF", "E-mail", "Telefone");
    private static final List<String> OPTIONS = List.of(
            "Cadastrar novo cliente",
            "Listar todos os clientes",
            "Buscar cliente pelo nome",
            "Alterar dados de um cliente",
            "Excluir um cliente",
            "Voltar");

    private final Console console;
    private final ClientService service;

    public ClientMenu(Console console, ClientService service) {
        this.console = console;
        this.service = service;
    }

    public void run() {
        while (true) {
            int choice = console.menu(TITLE, HINT, OPTIONS);
            if (choice < 0 || choice == OPTIONS.size() - 1) {
                return;
            }
            try {
                switch (choice) {
                    case 0 -> register();
                    case 1 -> console.showPaged("Todos os clientes", "Nenhum cliente cadastrado ainda.", HEADERS,
                            page -> service.listAll(page), this::cells);
                    case 2 -> select().ifPresent(c -> console.show("Cliente: " + String.join(" | ", cells(c))));
                    case 3 -> update();
                    case 4 -> delete();
                    default -> {
                    }
                }
            } catch (BusinessException e) {
                console.show(e.getMessage());
            } catch (InputCancelledException e) {
                // back to the menu
            }
        }
    }

    /** Searches by name; a single match is picked directly. Also used by the other menus. */
    public Optional<Client> select() {
        String name = console.read("Nome ou parte do nome do cliente (ex.: Ana)");
        return console.choosePaged("Escolha o cliente", "Nenhum cliente com esse nome. Tente outra parte do nome.",
                HEADERS, page -> service.findByName(name, page), this::cells);
    }

    private void register() {
        String name = console.read("Nome completo do cliente");
        String cpf = console.read("CPF (somente números)");
        String email = console.read("E-mail (ex.: maria@email.com)");
        String phone = console.read("Telefone com DDD (opcional, Enter pula)");
        service.register(name, cpf, email, phone);
        console.show("Cliente cadastrado! Uma conta foi aberta automaticamente para ele.");
    }

    private void update() {
        Optional<Client> chosen = select();
        if (chosen.isEmpty()) {
            return;
        }
        Client current = chosen.get();
        String currentPhone = current.phone().map(Phone::value).orElse("");
        String name = console.read("Novo nome (Enter mantém \"" + current.name() + "\")");
        String email = console.read("Novo e-mail (Enter mantém \"" + current.email() + "\")");
        String phone = console.read("Novo telefone (Enter mantém \"" + currentPhone + "\")");
        service.update(current.id(),
                name.isEmpty() ? current.name().value() : name,
                email.isEmpty() ? current.email().value() : email,
                phone.isEmpty() ? currentPhone : phone);
        console.show("Dados do cliente atualizados.");
    }

    private void delete() {
        select().ifPresent(client -> {
            if (console.confirm("Excluir o cliente " + client.name() + "?")) {
                service.delete(client.id());
                console.show("Cliente excluído.");
            }
        });
    }

    private List<String> cells(Client c) {
        return List.of(c.name().value(), MASKED_CPF, c.email().value(), c.phone().map(Phone::value).orElse(""));
    }
}
