package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.CraftClick;

import java.util.List;
import java.util.UUID;

public final class WorkbenchSelection {
    private WorkbenchCrafting recipe;
    private UUID craftToken;
    private UUID selectToken;

    public WorkbenchSelection(WorkbenchCrafting recipe) {
        this.recipe = recipe;
        renew();
    }

    public WorkbenchCrafting recipe() {
        return recipe;
    }

    public List<String> markers() {
        String craft = CraftClick.MARKER + craftToken;
        return selectToken == null ? List.of(craft) : List.of(craft, CraftClick.MARKER + selectToken);
    }

    public String nextRecipeName() {
        var next = recipe.nextRecipe();
        return next == null ? null : next.resultName;
    }

    public enum Action { CRAFT, SELECT, IGNORE }

    public Action accept(UUID request) {
        if (craftToken.equals(request)) {
            renew();
            return Action.CRAFT;
        }
        if (selectToken != null && selectToken.equals(request)) {
            recipe = recipe.nextRecipe();
            renew();
            return Action.SELECT;
        }
        return Action.IGNORE;
    }

    private void renew() {
        craftToken = UUID.randomUUID();
        selectToken = recipe.nextRecipe() == null ? null : UUID.randomUUID();
    }
}
