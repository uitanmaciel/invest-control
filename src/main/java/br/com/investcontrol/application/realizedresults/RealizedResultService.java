package br.com.investcontrol.application.realizedresults;

import br.com.investcontrol.domain.realizedresults.AccountResult;
import br.com.investcontrol.domain.realizedresults.AssetResult;
import br.com.investcontrol.domain.realizedresults.RealizedResult;
import br.com.investcontrol.domain.realizedresults.repositories.RealizedResultRepository;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.UUID;

public class RealizedResultService {

    public static final int PAGE_SIZE = 10;

    private final RealizedResultRepository repository;

    public RealizedResultService(RealizedResultRepository repository) {
        this.repository = repository;
    }

    public List<RealizedResult> listByAccount(UUID accountId, int page) {
        return repository.listByAccount(accountId, Pagination.of(page, PAGE_SIZE));
    }

    public AccountResult summaryByAccount(UUID accountId) {
        return repository.summaryByAccount(accountId)
                .orElseThrow(() -> new BusinessException("Conta não encontrada."));
    }

    public List<AssetResult> listByAsset(UUID accountId, int page) {
        return repository.listByAsset(accountId, Pagination.of(page, PAGE_SIZE));
    }
}
