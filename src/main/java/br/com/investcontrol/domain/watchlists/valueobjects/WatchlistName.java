package br.com.investcontrol.domain.watchlists.valueobjects;

import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

public final class WatchlistName extends ValidatedText {

    private WatchlistName(String value) {
        super(value);
    }

    public static WatchlistName of(String value) {
        return new WatchlistName(requireText(value, 20, "O nome da lista"));
    }
}
