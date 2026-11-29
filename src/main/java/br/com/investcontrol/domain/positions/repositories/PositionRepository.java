package br.com.investcontrol.domain.positions.repositories;

import br.com.investcontrol.domain.positions.PortfolioSummary;
import br.com.investcontrol.domain.positions.Position;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionRepository {

    List<Position> listByAccount(UUID accountId, Pagination pagination);
    /** Empty when the account does not exist. */
    Optional<PortfolioSummary> summaryByAccount(UUID accountId);
}
