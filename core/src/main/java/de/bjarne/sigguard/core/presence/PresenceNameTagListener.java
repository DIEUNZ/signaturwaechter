package de.bjarne.sigguard.core.presence;

import de.bjarne.sigguard.core.VersionCompat;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.render.PlayerNameTagRenderEvent;

/**
 * Hängt bei anderen Addon-Nutzern ein Zeichen an den Namen, in der Tabliste und über dem Kopf.
 */
public class PresenceNameTagListener {

  // Einmal gebaut: der Event läuft jeden Frame für jeden markierten Spieler
  private static final Component MARK =
      Component.text(" " + VersionCompat.USER_MARK, NamedTextColor.GREEN);

  private final PresenceService presence;

  public PresenceNameTagListener(PresenceService presence) {
    this.presence = presence;
  }

  @Subscribe
  public void onNameTag(PlayerNameTagRenderEvent event) {
    if (event.getPlayerInfo() == null || event.nameTag() == null) {
      return;
    }
    if (this.presence.isAddonUser(event.getPlayerInfo().profile().getUniqueId())) {
      event.setNameTag(event.nameTag().copy().append(MARK));
    }
  }
}
