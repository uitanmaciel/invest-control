package br.com.investcontrol.application.operations;

import br.com.investcontrol.domain.operations.Operation;
import br.com.investcontrol.domain.operations.enums.OperationType;
import br.com.investcontrol.domain.operations.repositories.OperationRepository;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.UUID;

/** Operation use cases: only orchestrates. Rules and validations live in the domain. */
public class OperationService {

    public static final int PAGE_SIZE = 10;

    private final OperationRepository repository;

    public OperationService(OperationRepository repository) {
        this.repository = repository;
    }

    public UUID register(UUID accountId, UUID assetId, OperationType type,
                         String quantity, String unitPrice, String date) {
        return repository.register(Operation.register(accountId, assetId, type, quantity, unitPrice, date));
    }

    public List<Operation> listByAccount(UUID accountId, int page) {
        return repository.listByAccount(accountId, Pagination.of(page, PAGE_SIZE));
    }
}
