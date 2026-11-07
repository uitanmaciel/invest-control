package br.com.investcontrol.domain.transactions;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Inputs;
import br.com.investcontrol.domain.transactions.enums.TransactionType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Cash movement of an account. Credits are stored positive and debits negative,
 * so the account balance is the plain sum of the values.
 */
public class Transaction {

    private final UUID id;
    private final UUID accountId;
    private final UUID operationId;
    private TransactionType type;
    private BigDecimal value;
    private final OffsetDateTime date;

    private Transaction(UUID id, UUID accountId, UUID operationId, TransactionType type,
                        BigDecimal value, OffsetDateTime date) {
        this.id = id;
        this.accountId = Objects.requireNonNull(accountId);
        this.operationId = operationId;
        this.type = Objects.requireNonNull(type);
        this.value = Objects.requireNonNull(value);
        this.date = date;
    }

    /** Manual deposit (CREDIT) or withdrawal (DEBIT) typed by the user; the amount is a positive number. */
    public static Transaction manual(UUID accountId, TransactionType type, String amount) {
        return new Transaction(null, accountId, null, type, signed(type, amount), null);
    }

    public static Transaction restore(UUID id, UUID accountId, UUID operationId, TransactionType type,
                                      BigDecimal value, OffsetDateTime date) {
        return new Transaction(Objects.requireNonNull(id), accountId, operationId, type, value, date);
    }

    /** Only manual movements can change: the ones linked to an operation come from the trade. */
    public void changeTo(TransactionType type, String amount) {
        ensureManual();
        this.type = Objects.requireNonNull(type);
        this.value = signed(type, amount);
    }

    public void ensureManual() {
        if (operationId != null) {
            throw new BusinessException("Movimentação vinculada a operação não pode ser alterada.");
        }
    }

    private static BigDecimal signed(TransactionType type, String amount) {
        BigDecimal value = Inputs.positiveDecimal(amount, 2, "O valor");
        return type == TransactionType.DEBIT ? value.negate() : value;
    }

    public UUID id() {
        return id;
    }

    public UUID accountId() {
        return accountId;
    }

    public Optional<UUID> operationId() {
        return Optional.ofNullable(operationId);
    }

    public TransactionType type() {
        return type;
    }

    public BigDecimal value() {
        return value;
    }

    public OffsetDateTime date() {
        return date;
    }
}
