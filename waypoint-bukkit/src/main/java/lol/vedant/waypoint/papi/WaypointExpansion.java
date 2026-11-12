package lol.vedant.waypoint.papi;

import lol.vedant.waypoint.Waypoint;
import lol.vedant.waypoint.api.waypoint.PWaypoint;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public class WaypointExpansion extends PlaceholderExpansion {

    Waypoint plugin = Waypoint.getInstance();

    @Override
    public String getIdentifier() {
        return "Waypoint-Expansion";
    }

    @Override
    public String getAuthor() {
        return "COMPHACK";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        switch (params) {
            case "waypoint_current":
                String name = plugin.getWaypointManager()
                        .getActiveWaypoint((Player) player)
                        .getName();
                return name == null ? "None" : name;

            case "waypoint_blocks_remaining":
                PWaypoint waypoint = plugin.getWaypointManager().getActiveWaypoint((Player) player);
                if(waypoint == null) {
                    return "0";
                } else {
                    return String.valueOf(player.getLocation().distance(waypoint.getLocation()));
                }
        }
        return null;
    }
}

