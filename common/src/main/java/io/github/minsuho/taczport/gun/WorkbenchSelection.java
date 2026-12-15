package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.CraftClick;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public final class WorkbenchSelection {
    public static final String AMMO_PREVIEW_MARKER = "taczport:ammo_preview/";
    public static final String ATTACHMENT_PREVIEW_MARKER = "taczport:attachment_preview/";
    private final Predicate<GunType> available;
    private WorkbenchCrafting recipe;
    private UUID craftToken;
    private UUID selectToken;

    public WorkbenchSelection(WorkbenchCrafting recipe) {
        this(recipe, ignored -> true);
    }

    public WorkbenchSelection(WorkbenchCrafting recipe, Predicate<GunType> available) {
        this.recipe = recipe;
        this.available = available;
        renew();
    }

    public WorkbenchCrafting recipe() {
        return recipe;
    }

    public List<String> markers() {
        String craft = CraftClick.MARKER + craftToken;
        if (selectToken == null) {
            return List.of(craft);
        }
        String select = CraftClick.MARKER + selectToken;
        if (recipe.gunType != null && recipe.gunType.usesModelMarker()) {
            return List.of(craft, select, recipe.gunType.modelId);
        }
        if (recipe == WorkbenchCrafting.HK416D_STOCK) {
            return List.of(craft, select, ATTACHMENT_PREVIEW_MARKER + GunType.HK416D_STOCK_ID);
        }
        return recipe.ammoType == null ? List.of(craft, select)
                : List.of(craft, select, AMMO_PREVIEW_MARKER + recipe.ammoType.packId);
    }

    public String nextRecipeName() {
        var next = recipe.nextRecipe(available);
        return next == null ? null : next.resultName;
    }

    public enum Action { CRAFT, SELECT, IGNORE }

    public Action accept(UUID request) {
        if (craftToken.equals(request)) {
            renew();
            return Action.CRAFT;
        }
        if (selectToken != null && selectToken.equals(request)) {
            recipe = recipe.nextRecipe(available);
            renew();
            return Action.SELECT;
        }
        return Action.IGNORE;
    }

    private void renew() {
        craftToken = UUID.randomUUID();
        selectToken = recipe.nextRecipe(available) == null ? null : UUID.randomUUID();
    }
}
