package br.com.investcontrol.domain.realizedresults.repositories;

import br.com.investcontrol.domain.realizedresults.AccountResult;
import br.com.investcontrol.domain.realizedresults.AssetResult;
import br.com.investcontrol.domain.realizedresults.RealizedResult;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RealizedResultRepository {

    List<RealizedResult> listByAccount(UUID accountId, Pagination pagination);
    /** Empty when the account does not exist. */
    Optional<AccountResult> summaryByAccount(UUID accountId);
    List<AssetResult> listByAsset(UUID accountId, Pagination pagination);
}
