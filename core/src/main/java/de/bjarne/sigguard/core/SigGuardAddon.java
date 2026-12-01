package de.bjarne.sigguard.core;

import de.bjarne.sigguard.core.commands.AuctionTimerCommand;
import de.bjarne.sigguard.core.presence.PresenceNameTagListener;
import de.bjarne.sigguard.core.presence.PresenceService;
import de.bjarne.sigguard.core.collect.CollectionStore;
import de.bjarne.sigguard.core.listener.InfoPanelListener;
import de.bjarne.sigguard.core.listener.ReminderKeyListener;
import de.bjarne.sigguard.core.listener.ReportKeyListener;
import de.bjarne.sigguard.core.report.ReportService;
import de.bjarne.sigguard.core.listener.SlotFrameListener;
import de.bjarne.sigguard.core.listener.SlotHighlightListener;
import de.bjarne.sigguard.core.listener.TooltipListener;
import de.bjarne.sigguard.core.reminder.HoverTracker;
import de.bjarne.sigguard.core.reminder.ReminderManager;
import net.labymod.api.addon.LabyAddon;
import net.labymod.api.models.addon.annotation.AddonMain;

/**
 * Einstiegspunkt: warnt vor gefälschten Signaturen und erinnert an Auktionen.
 * Liest nur lokale Item-Daten und sendet nichts an den Spielserver. Es gibt zwei Ausnahmen: "Fehler
 * melden" (nur nach Klick, über den Melde-Proxy an Discord, mit Spielername) und die standardmäßig
 * ausgeschaltete Erkennung anderer Addon-Nutzer (Version per LabyConnect). "/aht sammeln" schreibt
 * eine lokale Datei.
 */
@AddonMain
public class SigGuardAddon extends LabyAddon<SigGuardConfiguration> {

  private final HoverTracker hoverTracker = new HoverTracker();
  private final CollectionStore collection = new CollectionStore();
  private final ReportService reports = new ReportService(this);
  private ReminderManager reminders;

  @Override
  protected void enable() {
    this.registerSettingCategory();
    Messages.language(() -> this.configuration().language().get());

    ItemSignatureService service = new ItemSignatureService(this.configuration());
    this.reminders = new ReminderManager(this);

    this.registerListener(new TooltipListener(this, service));
    this.registerListener(new SlotFrameListener(this, service));
    this.registerListener(new SlotHighlightListener(this, service));
    this.registerListener(new ReminderKeyListener(this));
    this.registerListener(new ReportKeyListener(this));
    this.registerListener(new InfoPanelListener(this));
    this.registerListener(this.reminders);
    PresenceService presence = new PresenceService(this);
    this.registerListener(presence);
    this.registerListener(new PresenceNameTagListener(presence));
    this.registerCommand(new AuctionTimerCommand(this));

    this.logger().info("AH-Fake-Warner aktiviert");
  }

  @Override
  protected Class<SigGuardConfiguration> configurationClass() {
    return SigGuardConfiguration.class;
  }

  public HoverTracker hoverTracker() {
    return this.hoverTracker;
  }

  public ReportService reports() {
    return this.reports;
  }

  public CollectionStore collection() {
    return this.collection;
  }

  public ReminderManager reminders() {
    return this.reminders;
  }
}
