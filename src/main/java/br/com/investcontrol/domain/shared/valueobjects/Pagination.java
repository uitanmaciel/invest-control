package br.com.investcontrol.domain.shared.valueobjects;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;

public final class Pagination {

    private static final int MAX_SIZE = 100;

    private final int page;
    private final int size;

    private Pagination(int page, int size) {
        this.page = page;
        this.size = size;
    }

    public static Pagination of(int page, int size) {
        if (page < 1) {
            throw new BusinessException("A página deve ser maior que zero.");
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new BusinessException("O tamanho da página deve estar entre 1 e " + MAX_SIZE + ".");
        }
        return new Pagination(page, size);
    }

    public int page() {
        return page;
    }

    public int size() {
        return size;
    }
}
