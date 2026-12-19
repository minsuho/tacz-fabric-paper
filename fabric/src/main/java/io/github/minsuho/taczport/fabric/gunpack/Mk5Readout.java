package io.github.minsuho.taczport.fabric.gunpack;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;

import java.util.List;

final class Mk5Readout {
    private final Uh1Display.Text count;
    private final Uh1Display.Text caption;
    private Font font;
    private Uh1Display.Label captionLabel;
    private Uh1Display.Label countLabel;
    private int ammo = -1;

    private Mk5Readout(Uh1Display.Text count, Uh1Display.Text caption) {
        this.count = count;
        this.caption = caption;
    }

    static Mk5Readout read(JsonObject display, List<GunPackModel.Bone> bones) {
        var text = display.getAsJsonObject("text_show");
        if (text == null || text.size() != 2) {
            throw new IllegalArgumentException("Unexpected MK5HD text indicators");
        }
        return new Mk5Readout(Uh1Display.Text.read(text, bones, "ammo_count_text", "%ammo_count%", "left"),
                Uh1Display.Text.read(text, bones, "custom_text_ammo", "AMMO", "center"));
    }

    void submit(PoseStack poses, SubmitNodeCollector collector, Font font, int ammo, boolean mirrored) {
        if (this.font != font || captionLabel == null) {
            this.font = font;
            captionLabel = Uh1Display.Label.of(font, "AMMO");
            countLabel = null;
        }
        if (this.ammo != ammo || countLabel == null) {
            this.ammo = ammo;
            countLabel = Uh1Display.Label.of(font, Integer.toString(ammo));
        }
        count.submit(poses, collector, countLabel, mirrored, 0, 1f);
        caption.submit(poses, collector, captionLabel, mirrored, -captionLabel.width() * .5f, 1f);
    }
}
