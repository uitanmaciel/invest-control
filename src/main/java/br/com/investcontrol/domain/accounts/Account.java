package br.com.investcontrol.domain.accounts;

import br.com.investcontrol.domain.accounts.enums.AccountStatus;
import br.com.investcontrol.domain.accounts.valueobjects.AccountNumber;

import java.util.Objects;
import java.util.UUID;

/** Aggregate separate from Client: it references the client only by id. */
public class Account {

    private final UUID id;
    private final UUID clientId;
    private AccountNumber number;
    private AccountStatus status;

    private Account(UUID id, UUID clientId, AccountNumber number, AccountStatus status) {
        this.id = id;
        this.clientId = Objects.requireNonNull(clientId);
        this.number = Objects.requireNonNull(number);
        this.status = Objects.requireNonNull(status);
    }

    /** Every new account starts active. */
    public static Account open(UUID clientId, AccountNumber number) {
        return new Account(null, clientId, number, AccountStatus.ACTIVE);
    }

    public static Account restore(UUID id, UUID clientId, AccountNumber number, AccountStatus status) {
        return new Account(Objects.requireNonNull(id), clientId, number, status);
    }

    public void update(AccountNumber number, AccountStatus status) {
        this.number = Objects.requireNonNull(number);
        this.status = Objects.requireNonNull(status);
    }

    public UUID id() {
        return id;
    }

    public UUID clientId() {
        return clientId;
    }

    public AccountNumber number() {
        return number;
    }

    public AccountStatus status() {
        return status;
    }
}
