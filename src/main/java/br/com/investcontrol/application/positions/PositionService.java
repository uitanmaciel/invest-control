package br.com.investcontrol.application.positions;

import br.com.investcontrol.domain.positions.PortfolioSummary;
import br.com.investcontrol.domain.positions.Position;
import br.com.investcontrol.domain.positions.repositories.PositionRepository;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.UUID;

public class PositionService {

    public static final int PAGE_SIZE = 10;

    private final PositionRepository repository;

    public PositionService(PositionRepository repository) {
        this.repository = repository;
    }

    public List<Position> listByAccount(UUID accountId, int page) {
        return repository.listByAccount(accountId, Pagination.of(page, PAGE_SIZE));
    }

    public PortfolioSummary summaryByAccount(UUID accountId) {
        return repository.summaryByAccount(accountId)
                .orElseThrow(() -> new BusinessException("Conta não encontrada."));
    }
}
