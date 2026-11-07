package br.com.investcontrol.domain.positions.repositories;

import br.com.investcontrol.domain.positions.Position;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import java.util.List;
import java.util.UUID;

public interface PositionRepository {

    List<Position> listByAccount(UUID accountId, Pagination pagination);
}
