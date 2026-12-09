package lol.vedant.waypoint.menu.menus;

import com.cryptomorin.xseries.XMaterial;
import lol.vedant.waypoint.Waypoint;
import lol.vedant.waypoint.api.item.ItemBuilder;
import lol.vedant.waypoint.api.waypoint.PWaypoint;
import lol.vedant.waypoint.menu.Menu;
import lol.vedant.waypoint.menu.MenuItem;
import lol.vedant.waypoint.util.Util;

import java.util.ArrayList;
import java.util.List;

public class WaypointsMenu extends Menu {

    private static final int ITEMS_PER_PAGE = 27;

    Waypoint plugin = Waypoint.getInstance();

    public WaypointsMenu(List<PWaypoint> waypoints, int page) {
        super(buildTitle(waypoints.size(), page), 4);

        int totalPages = Math.max(1, (int) Math.ceil((double) waypoints.size() / ITEMS_PER_PAGE));
        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, waypoints.size());
        List<PWaypoint> pageWaypoints = waypoints.subList(start, end);

        for (int i = 0; i < pageWaypoints.size(); i++) {
            PWaypoint wp = pageWaypoints.get(i);
            int finalPage = page;
            setItem(i, new MenuItem(
                    new ItemBuilder(XMaterial.COMPASS.get())
                            .name(Util.cc("&a" + wp.getName()))
                            .lore(buildWaypointLore(wp))
                            .build(),
                    (player, clickType) -> {
                        if (clickType.isLeftClick()) {
                            wp.setPlayer(player);
                            plugin.getWaypointManager().startWaypoint(player, wp);
                            player.closeInventory();
                        } else if (clickType.isRightClick()) {
                            new EditWaypointMenu(wp, waypoints, finalPage).open(player);
                        }
                    }
            ));
        }

        // Navigation row (slots 27-35)
        if (page > 0) {
            setItem(27, new MenuItem(
                    new ItemBuilder(XMaterial.ARROW.get())
                            .name(Util.cc("&ePágina Anterior"))
                            .build(),
                    (player, clickType) -> new WaypointsMenu(waypoints, page - 1).open(player)
            ));
        } else {
            setItem(27, new MenuItem(
                    new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.get())
                            .name(Util.cc("&7Página Anterior"))
                            .build()
            ));
        }

        // Global waypoints button
        setItem(29, new MenuItem(
                new ItemBuilder(XMaterial.NETHER_STAR.get())
                        .name(Util.cc("&bPontos de REF Globais"))
                        .lore(Util.cc("&7Ver pontos de REF globais"))
                        .build(),
                (player, clickType) -> {
                    List<PWaypoint> global = plugin.getDatabase().getAllWaypoints();
                    new GlobalWaypointsMenu(global, 0).open(player);
                }
        ));

        // Create new waypoint button
        setItem(31, new MenuItem(
                new ItemBuilder(XMaterial.LIME_CONCRETE.get())
                        .name(Util.cc("&aCriar Ponto de REF"))
                        .lore(Util.cc("&7Clica para criar um novo ponto de REF pessoal"))
                        .build(),
                (player, clickType) -> new CreateWaypointMenu("Criar Ponto de REF", 3).open(player)
        ));

        // Stop active waypoint button
        setItem(33, new MenuItem(
                new ItemBuilder(XMaterial.BARRIER.get())
                        .name(Util.cc("&cParar Ponto de REF Ativo"))
                        .lore(Util.cc("&7Clica para parar a navegação atual"))
                        .build(),
                (player, clickType) -> {
                    if (plugin.getWaypointManager().hasActiveWaypoint(player)) {
                        plugin.getWaypointManager().stopWaypoint(player);
                        player.sendMessage(Util.cc("&cO teu ponto de REF ativo foi parado."));
                    } else {
                        player.sendMessage(Util.cc("&cNão tens nenhum ponto de REF ativo."));
                    }
                }
        ));

        if (page < totalPages - 1) {
            setItem(35, new MenuItem(
                    new ItemBuilder(XMaterial.ARROW.get())
                            .name(Util.cc("&ePágina Seguinte"))
                            .build(),
                    (player, clickType) -> new WaypointsMenu(waypoints, page + 1).open(player)
            ));
        } else {
            setItem(35, new MenuItem(
                    new ItemBuilder(XMaterial.GRAY_STAINED_GLASS_PANE.get())
                            .name(Util.cc("&7Página Seguinte"))
                            .build()
            ));
        }
    }

    private static String buildTitle(int total, int page) {
        int totalPages = Math.max(1, (int) Math.ceil((double) total / ITEMS_PER_PAGE));
        return Util.cc("&6Os Teus Pontos de REF &7(" + (page + 1) + "/" + totalPages + ")");
    }

    private List<String> buildWaypointLore(PWaypoint wp) {
        List<String> lore = new ArrayList<>();
        if (wp.getLocation() != null && wp.getLocation().getWorld() != null) {
            lore.add(Util.cc("&7Local: &f" + Util.fromLocation(wp.getLocation())));
        }
        lore.add(Util.cc("&7Clique esquerdo: &aNavegar"));
        lore.add(Util.cc("&7Clique direito: &eEditar / Apagar"));
        return lore;
    }
}
