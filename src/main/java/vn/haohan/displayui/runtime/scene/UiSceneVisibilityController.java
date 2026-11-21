/* Copyright (C) 2026 HaoHanSMP */
package vn.haohan.displayui.runtime.scene;

import org.bukkit.entity.Player;

/** Coordinates periodic audience visibility synchronization for a scene. */
final class UiSceneVisibilityController {
    private final UiScene scene;

    UiSceneVisibilityController(UiScene scene) {
        this.scene = scene;
    }

    void tick() {
        for (Player online : scene.onlinePlayers()) {
            scene.syncPlayer(online);
        }
        scene.removeOfflineViewers();
    }
}
