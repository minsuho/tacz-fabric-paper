package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.CraftClick;

import java.util.List;
import java.util.UUID;

public final class WorkbenchSelection {
    public static final String AMMO_PREVIEW_MARKER = "taczport:ammo_preview/";
    private final boolean hk416dAvailable;
    private WorkbenchCrafting recipe;
    private UUID craftToken;
    private UUID selectToken;

    public WorkbenchSelection(WorkbenchCrafting recipe) {
        this(recipe, true);
    }

    public WorkbenchSelection(WorkbenchCrafting recipe, boolean hk416dAvailable) {
        this.recipe = recipe;
        this.hk416dAvailable = hk416dAvailable;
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
        if (recipe == WorkbenchCrafting.HK416D) {
            return List.of(craft, select, GunType.HK416D.modelId);
        }
        return recipe.ammoType == null ? List.of(craft, select)
                : List.of(craft, select, AMMO_PREVIEW_MARKER + recipe.ammoType.packId);
    }

    public String nextRecipeName() {
        var next = recipe.nextRecipe(hk416dAvailable);
        return next == null ? null : next.resultName;
    }

    public enum Action { CRAFT, SELECT, IGNORE }

    public Action accept(UUID request) {
        if (craftToken.equals(request)) {
            renew();
            return Action.CRAFT;
        }
        if (selectToken != null && selectToken.equals(request)) {
            recipe = recipe.nextRecipe(hk416dAvailable);
            renew();
            return Action.SELECT;
        }
        return Action.IGNORE;
    }

    private void renew() {
        craftToken = UUID.randomUUID();
        selectToken = recipe.nextRecipe(hk416dAvailable) == null ? null : UUID.randomUUID();
    }
}
