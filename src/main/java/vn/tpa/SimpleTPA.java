
package vn.tpa;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SimpleTPA extends JavaPlugin {

    private static class TpaRequest {
        final UUID senderId;
        final boolean here;
        final long expireAt;

        TpaRequest(UUID senderId, boolean here, long expireAt) {
            this.senderId = senderId;
            this.here = here;
            this.expireAt = expireAt;
        }
    }

    private final Map<UUID, TpaRequest> requests = new HashMap<>();

    @Override
    public void onEnable() {
        getLogger().info("SimpleTPA 1.12.2 da bat!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Chi nguoi choi moi dung duoc lenh nay.");
            return true;
        }

        Player player = (Player) sender;
        String name = cmd.getName().toLowerCase();

        if (name.equals("tpa") || name.equals("tpahere")) {
            if (args.length != 1) {
                player.sendMessage(ChatColor.RED + "Su dung: /" + name + " <ten nguoi choi>");
                return true;
            }

            Player target = Bukkit.getPlayer(args[0]);
            if (target == null || !target.isOnline()) {
                player.sendMessage(ChatColor.RED + "Khong tim thay nguoi choi nay!");
                return true;
            }

            if (target.getUniqueId().equals(player.getUniqueId())) {
                player.sendMessage(ChatColor.RED + "Ban khong the gui TPA cho chinh minh!");
                return true;
            }

            boolean isHere = name.equals("tpahere");
            long expire = System.currentTimeMillis() + 60_000L;
            requests.put(target.getUniqueId(), new TpaRequest(player.getUniqueId(), isHere, expire));

            player.sendMessage(ChatColor.GREEN + "Da gui yeu cau " + (isHere ? "TPAHERE" : "TPA") + " den " + ChatColor.YELLOW + target.getName() + ChatColor.GREEN + " (het han sau 60s).");
            if (isHere) {
                target.sendMessage(ChatColor.YELLOW + player.getName() + ChatColor.GOLD + " muon ban dich chuyen den cho ho.");
            } else {
                target.sendMessage(ChatColor.YELLOW + player.getName() + ChatColor.GOLD + " muon dich chuyen den cho ban.");
            }
            target.sendMessage(ChatColor.GRAY + "Go " + ChatColor.GREEN + "/tpaccept" + ChatColor.GRAY + " de dong y hoac " + ChatColor.RED + "/tpdeny" + ChatColor.GRAY + " de tu choi.");
            return true;
        }

        if (name.equals("tpaccept")) {
            TpaRequest req = requests.get(player.getUniqueId());
            if (req == null) {
                player.sendMessage(ChatColor.RED + "Ban khong co yeu cau TPA nao!");
                return true;
            }

            requests.remove(player.getUniqueId());
            if (System.currentTimeMillis() > req.expireAt) {
                player.sendMessage(ChatColor.RED + "Yeu cau TPA da het han!");
                return true;
            }

            Player requester = Bukkit.getPlayer(req.senderId);
            if (requester == null || !requester.isOnline()) {
                player.sendMessage(ChatColor.RED + "Nguoi gui yeu cau da offline!");
                return true;
            }

            Player mover = req.here ? player : requester;
            Player destination = req.here ? requester : player;

            player.sendMessage(ChatColor.GREEN + "Da chap nhan yeu cau TPA!");
            if (!req.here) {
                requester.sendMessage(ChatColor.YELLOW + player.getName() + ChatColor.GREEN + " da chap nhan yeu cau!");
            }

            startTeleportCountdown(mover, destination);
            return true;
        }

        if (name.equals("tpdeny")) {
            TpaRequest req = requests.remove(player.getUniqueId());
            if (req == null) {
                player.sendMessage(ChatColor.RED + "Ban khong co yeu cau TPA nao!");
                return true;
            }

            player.sendMessage(ChatColor.YELLOW + "Da tu choi yeu cau TPA.");
            Player requester = Bukkit.getPlayer(req.senderId);
            if (requester != null && requester.isOnline()) {
                requester.sendMessage(ChatColor.RED + player.getName() + " da tu choi yeu cau TPA cua ban.");
            }
            return true;
        }

        return false;
    }

    private void startTeleportCountdown(Player mover, Player destination) {
        final Location startLoc = mover.getLocation().clone();
        mover.sendMessage(ChatColor.GOLD + "Dich chuyen sau 3 giay... Dung di chuyen!");

        new BukkitRunnable() {
            int seconds = 3;

            @Override
            public void run() {
                if (!mover.isOnline() || !destination.isOnline()) {
                    cancel();
                    return;
                }

                if (mover.getLocation().getWorld() != startLoc.getWorld()
                        || mover.getLocation().distanceSquared(startLoc) > 0.25) {
                    mover.sendMessage(ChatColor.RED + "Da huy dich chuyen vi ban da di chuyen!");
                    cancel();
                    return;
                }

                if (seconds <= 0) {
                    mover.teleport(destination.getLocation());
                    mover.sendMessage(ChatColor.GREEN + "Dich chuyen thanh cong!");
                    cancel();
                    return;
                }

                mover.sendMessage(ChatColor.YELLOW + "Con " + seconds + " giay...");
                seconds--;
            }
        }.runTaskTimer(this, 0L, 20L);
    }
                  }
                  
