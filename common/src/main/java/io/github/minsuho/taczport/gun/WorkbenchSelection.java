package io.github.minsuho.taczport.gun;

import io.github.minsuho.taczport.protocol.CraftClick;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public final class WorkbenchSelection {
    public static final String AMMO_PREVIEW_MARKER = "taczport:ammo_preview/";
    public static final String ATTACHMENT_PREVIEW_MARKER = "taczport:attachment_preview/";
    private final List<GunPackCatalog.Product> choices;
    private int index;
    private UUID craftToken;
    private UUID selectToken;

    public WorkbenchSelection(WorkbenchCrafting recipe) {
        this(recipe, ignored -> true);
    }

    public WorkbenchSelection(WorkbenchCrafting recipe, Predicate<GunType> available) {
        this(recipe, available, GunPackCatalog.empty(), false);
    }

    public WorkbenchSelection(WorkbenchCrafting bench, Predicate<GunType> available,
                              GunPackCatalog catalog, boolean supportsExternal) {
        var products = new ArrayList<GunPackCatalog.Product>();
        var current = bench;
        var seen = java.util.EnumSet.noneOf(WorkbenchCrafting.class);
        while (current != null && seen.add(current)) {
            products.add(catalog.product(current));
            current = current.nextRecipe(available);
        }
        if (bench == WorkbenchCrafting.EXP3) {
            for (var entry : WorkbenchCrafting.values()) {
                if (entry.requiresPackRecipe() && catalog.hasPackRecipe(entry)) {
                    products.add(catalog.product(entry));
                }
            }
        }
        if (supportsExternal && (bench.gunType != null || bench.ammoType != null)) {
            for (var entry : catalog.externalRecipes()) {
                if ((entry.gun() != null) == (bench.gunType != null)) {
                    products.add(entry);
                }
            }
        }
        choices = List.copyOf(products);
        renew();
    }

    public WorkbenchCrafting recipe() {
        return product().builtIn();
    }

    public GunPackCatalog.Product product() {
        return choices.get(index);
    }

    public List<String> markers() {
        String craft = CraftClick.MARKER + craftToken;
        if (selectToken == null) {
            return List.of(craft);
        }
        String select = CraftClick.MARKER + selectToken;
        var product = product();
        if (product.gun() != null && product.gun().usesModelMarker()) {
            return List.of(craft, select, product.gun().modelId);
        }
        var stock = product.builtIn() == null ? null : product.builtIn().stockPart();
        if (stock != null && stock != RifleStock.M4SS) {
            return List.of(craft, select, ATTACHMENT_PREVIEW_MARKER + stock.id);
        }
        var partId = product.builtIn() == null ? null : product.builtIn().physicalPartId();
        if (partId != null) {
            return List.of(craft, select, ATTACHMENT_PREVIEW_MARKER + partId);
        }
        var scope = product.builtIn() == null ? null : product.builtIn().packScopeId();
        if (scope != null) {
            return List.of(craft, select, ATTACHMENT_PREVIEW_MARKER + scope);
        }
        var magazine = product.builtIn() == null ? null : product.builtIn().magazinePart();
        if (magazine != null) {
            return List.of(craft, select, ATTACHMENT_PREVIEW_MARKER + magazine.id);
        }
        return product.ammo() == null ? List.of(craft, select)
                : List.of(craft, select, AMMO_PREVIEW_MARKER + product.ammo().packId);
    }

    public String nextRecipeName() {
        return choices.size() > 1 ? choices.get((index + 1) % choices.size()).name() : null;
    }

    public enum Action { CRAFT, SELECT, IGNORE }

    public Action accept(UUID request) {
        if (craftToken.equals(request)) {
            renew();
            return Action.CRAFT;
        }
        if (selectToken != null && selectToken.equals(request)) {
            index = (index + 1) % choices.size();
            renew();
            return Action.SELECT;
        }
        return Action.IGNORE;
    }

    private void renew() {
        craftToken = UUID.randomUUID();
        selectToken = choices.size() == 1 ? null : UUID.randomUUID();
    }
}
