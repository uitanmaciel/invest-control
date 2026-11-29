package br.com.investcontrol.domain.operations.repositories;

import br.com.investcontrol.domain.operations.Operation;
import br.com.investcontrol.domain.operations.OperationDetail;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.UUID;

public interface OperationRepository {

    /** Executes the trade (operation, transaction and position) and returns the operation id. */
    UUID register(Operation operation);
    List<OperationDetail> listByAccount(UUID accountId, Pagination pagination);
}
