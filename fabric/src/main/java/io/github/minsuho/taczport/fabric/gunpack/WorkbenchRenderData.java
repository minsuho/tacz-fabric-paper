package io.github.minsuho.taczport.fabric.gunpack;

import io.github.minsuho.taczport.gun.WorkbenchKind;

/** Temporary render data attached to the client barrel block entity. */
public interface WorkbenchRenderData {
    void taczport$setWorkbenchKind(WorkbenchKind kind);
}
