package br.com.investcontrol.domain.realizedresults.repositories;

import br.com.investcontrol.domain.realizedresults.RealizedResult;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface RealizedResultRepository {

    List<RealizedResult> listByAccount(UUID accountId, Pagination pagination);
    BigDecimal totalByAccount(UUID accountId);
}
