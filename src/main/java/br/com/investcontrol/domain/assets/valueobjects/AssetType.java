package br.com.investcontrol.domain.assets.valueobjects;

import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

public final class AssetType extends ValidatedText {

    private AssetType(String value) {
        super(value);
    }

    public static AssetType of(String value) {
        return new AssetType(requireText(value, 20, "O tipo do ativo").toUpperCase());
    }
}
