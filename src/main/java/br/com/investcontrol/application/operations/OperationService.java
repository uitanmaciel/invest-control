package br.com.investcontrol.application.operations;

import br.com.investcontrol.domain.accounts.repositories.AccountRepository;
import br.com.investcontrol.domain.operations.Operation;
import br.com.investcontrol.domain.operations.OperationDetail;
import br.com.investcontrol.domain.operations.enums.OperationType;
import br.com.investcontrol.domain.operations.repositories.OperationRepository;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.UUID;

/** Operation use cases: only orchestrates. Rules and validations live in the domain. */
public class OperationService {

    public static final int PAGE_SIZE = 10;

    private final OperationRepository repository;
    private final AccountRepository accounts;

    public OperationService(OperationRepository repository, AccountRepository accounts) {
        this.repository = repository;
        this.accounts = accounts;
    }

    public UUID register(UUID accountId, UUID assetId, OperationType type,
                         String quantity, String unitPrice, String date) {
        Operation operation = Operation.register(accountId, assetId, type, quantity, unitPrice, date);
        if (accounts.findById(accountId).isEmpty()) {
            throw new BusinessException("Conta não encontrada.");
        }
        return repository.register(operation);
    }

    public List<OperationDetail> listByAccount(UUID accountId, int page) {
        return repository.listByAccount(accountId, Pagination.of(page, PAGE_SIZE));
    }
}
