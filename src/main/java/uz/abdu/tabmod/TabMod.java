package uz.abdu.tabmod;

import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.List;
import java.util.Locale;

@Mod(TabMod.MODID)
public class TabMod {
    public static final String MODID = "tabmod";

    private TabConfig config;
    private int tickCounter = 0;

    public TabMod() {
        this.config = TabConfig.load();
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        this.config = TabConfig.load();
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        tickCounter++;
        if (tickCounter < config.updateIntervalTicks) {
            return;
        }
        tickCounter = 0;

        if (server.getPlayerList().getPlayerCount() > 0) {
            updateAllPlayers(server);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MinecraftServer server = player.getServer();
            if (server != null) {
                sendTabHeaderFooter(server, player);
                player.refreshTabListName();
            }
        }
    }

    @SubscribeEvent
    public void onTabListNameFormat(PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int ping = Math.max(0, player.connection.latency());
        String pingColor = ping < 80 ? "§a" : (ping < 150 ? "§e" : "§c");

        String formatted = applyColors(config.playerFormat)
                .replace("%player%", player.getGameProfile().getName())
                .replace("%ping%", String.valueOf(ping))
                .replace("%ping_color%", pingColor);

        event.setDisplayName(Component.literal(formatted));
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("tabmod")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("reload")
                                .executes(ctx -> {
                                    this.config = TabConfig.load();
                                    this.tickCounter = 0;
                                    updateAllPlayers(ctx.getSource().getServer());
                                    ctx.getSource().sendSuccess(
                                            () -> Component.literal("§aTabMod konfiguratsiyasi qayta yuklandi!"),
                                            true
                                    );
                                    return 1;
                                }))
        );
    }

    private void updateAllPlayers(MinecraftServer server) {
        Component header = buildBlock(server, config.header);
        Component footer = buildBlock(server, config.footer);
        ClientboundTabListPacket packet = new ClientboundTabListPacket(header, footer);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(packet);
            player.refreshTabListName();
        }
    }

    private void sendTabHeaderFooter(MinecraftServer server, ServerPlayer player) {
        Component header = buildBlock(server, config.header);
        Component footer = buildBlock(server, config.footer);
        player.connection.send(new ClientboundTabListPacket(header, footer));
    }

    private Component buildBlock(MinecraftServer server, List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return Component.empty();
        }
        double mspt = server.getAverageTickTimeNanos() / 1_000_000.0;
        double tps = Math.min(20.0, 1000.0 / Math.max(50.0, mspt));
        String tpsColor = tps >= 18.0 ? "§a" : (tps >= 15.0 ? "§e" : "§c");
        String tpsStr = String.format(Locale.US, "%.1f", tps);
        String msptStr = String.format(Locale.US, "%.1f", mspt);
        String onlineStr = String.valueOf(server.getPlayerList().getPlayerCount());
        String maxStr = String.valueOf(server.getMaxPlayers());

        String joined = String.join("\n", lines);
        joined = applyColors(joined)
                .replace("%tps%", tpsStr)
                .replace("%tps_color%", tpsColor)
                .replace("%mspt%", msptStr)
                .replace("%online%", onlineStr)
                .replace("%max%", maxStr);

        return Component.literal(joined);
    }

    private static String applyColors(String text) {
        return text.replace('&', '§');
    }
}
