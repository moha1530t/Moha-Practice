package com.moha.practice.listeners;

import com.moha.practice.PracticePlugin;
import com.moha.practice.enums.KitType;
import com.moha.practice.enums.MatchState;
import com.moha.practice.models.ArenaInstance;
import com.moha.practice.models.MatchInfo;
import com.moha.practice.models.PlayerStats;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;

import java.util.Iterator;
import java.util.UUID;

public class MatchListener implements Listener {

    private final PracticePlugin plugin;

    public MatchListener(PracticePlugin plugin) {
        this.plugin = plugin;
    }



    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR) return;
        
        MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
        if (match == null) return;
        
        if (match.getState() == MatchState.STARTING) {
            // Freeze players during countdown
            Location from = event.getFrom();
            Location to = event.getTo();
            if (from.getX() != to.getX() || from.getZ() != to.getZ()) {
                event.setTo(from);
            }
            return;
        }

        if (match.getState() != MatchState.FIGHTING) return;
        
        ArenaInstance arena = match.getArena();
        if (arena.getSpawn1() == null) return;

        int voidOffset = plugin.getGamesConfig().getInt("games." + match.getKit().name() + ".void-offset", 8);
        double minY = arena.getSpawn1().getY() - voidOffset;
        
        if (player.getLocation().getY() < minY) {
            // Player fell below the arena
            UUID oppId = match.getOpponent(player.getUniqueId());
            boolean isP1 = player.getUniqueId().equals(match.getPlayer1());
            if (isP1) {
                match.addP2Kill();
            } else {
                match.addP1Kill();
            }
            
            if (match.getKit() == KitType.BEDFIGHT || match.getKit() == KitType.FIREBALL_FIGHT) {
                boolean bedBroken = isP1 ? match.isP1BedBroken() : match.isP2BedBroken();
                
                if (bedBroken) {
                    plugin.getMatchManager().endMatch(match, oppId, false);
                } else {
                    plugin.getMatchManager().respawnInMatch(player, match);
                    player.sendMessage(plugin.getMessageManager().getMessageWithPrefix("respawn-bed-intact"));
                }
            } else {
                plugin.getMatchManager().endMatch(match, oppId, false);
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) return;

        MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
        if (match == null || match.getState() != MatchState.FIGHTING) {
            event.setCancelled(true);
            return;
        }

        if (match.getKit() == KitType.SUMO) {
            event.setCancelled(true);
            return;
        }

        int heightLimitOffset = plugin.getGamesConfig().getInt("games." + match.getKit().name() + ".height-limit-offset", 8);
        double maxY = match.getArena().getSpawn1().getY() + heightLimitOffset;

        if (event.getBlock().getLocation().getY() > maxY) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().getMessageWithPrefix("build-height-deny"));
            return;
        }
        
        ArenaInstance arena = match.getArena();
        if (arena.getPos1() != null && arena.getPos2() != null) {
            double minX = Math.min(arena.getPos1().getX(), arena.getPos2().getX());
            double maxX = Math.max(arena.getPos1().getX(), arena.getPos2().getX());
            double minZ = Math.min(arena.getPos1().getZ(), arena.getPos2().getZ());
            double maxZ = Math.max(arena.getPos1().getZ(), arena.getPos2().getZ());
            
            Location loc = event.getBlock().getLocation();
            if (loc.getX() < minX || loc.getX() > maxX || loc.getZ() < minZ || loc.getZ() > maxZ) {
                event.setCancelled(true);
                player.sendMessage(plugin.getMessageManager().getMessageWithPrefix("build-bounds-deny"));
                return;
            }
        }

        if (event.getBlock().getType() == Material.TNT && match.getKit() == KitType.FIREBALL_FIGHT) {
            event.setCancelled(true);
            
            // Deduct TNT from hand
            if (player.getItemInHand().getAmount() > 1) {
                player.getItemInHand().setAmount(player.getItemInHand().getAmount() - 1);
            } else {
                player.setItemInHand(null);
            }
            
            Location spawnLoc = event.getBlock().getLocation().add(0.5, 0.5, 0.5);
            TNTPrimed tnt = (TNTPrimed) spawnLoc.getWorld().spawnEntity(spawnLoc, EntityType.PRIMED_TNT);
            tnt.setFuseTicks(40);
            return;
        }

        match.getPlacedBlocks().add(event.getBlock().getState());
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE) return;

        MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
        if (match == null || match.getState() != MatchState.FIGHTING) {
            event.setCancelled(true);
            return;
        }

        if (match.getKit() == KitType.SUMO) {
            event.setCancelled(true);
            return;
        }

        Block block = event.getBlock();

        // Check if bed
        if (block.getType() == Material.BED_BLOCK) {
            Location bedLoc = block.getLocation();
            Location enemyBed = player.getUniqueId().equals(match.getPlayer1()) ? match.getArena().getBed2() : match.getArena().getBed1();
            Location ownBed = player.getUniqueId().equals(match.getPlayer1()) ? match.getArena().getBed1() : match.getArena().getBed2();

            // Distance check because bed is 2 blocks
            if (ownBed != null && ownBed.distance(bedLoc) < 3.0) {
                event.setCancelled(true);
                player.sendMessage(plugin.getMessageManager().getMessageWithPrefix("bed-break-deny"));
                return;
            }

            if (enemyBed != null && enemyBed.distance(bedLoc) < 3.0) {
                if (player.getItemInHand() != null && player.getItemInHand().getType() != Material.AIR) {
                    event.setCancelled(true);
                    player.sendMessage(ChatColor.RED + "You can only break the bed with your fists!");
                    return;
                }
                
                event.setCancelled(true);
                boolean isP1 = player.getUniqueId().equals(match.getPlayer1());
                if (isP1) {
                    match.setP2BedBroken(true);
                } else {
                    match.setP1BedBroken(true);
                }
                
                Player p1 = org.bukkit.Bukkit.getPlayer(match.getPlayer1());
                Player p2 = org.bukkit.Bukkit.getPlayer(match.getPlayer2());
                
                if (isP1 && p2 != null) {
                    p2.sendMessage(plugin.getMessageManager().getMessageWithPrefix("bed-destroyed-self"));
                    p2.sendTitle(ChatColor.RED + "BED DESTROYED", "");
                    p2.playSound(p2.getLocation(), org.bukkit.Sound.ENDERDRAGON_GROWL, 1f, 1f);
                    p1.sendMessage(plugin.getMessageManager().getMessageWithPrefix("bed-destroyed-enemy"));
                } else if (!isP1 && p1 != null) {
                    p1.sendMessage(plugin.getMessageManager().getMessageWithPrefix("bed-destroyed-self"));
                    p1.sendTitle(ChatColor.RED + "BED DESTROYED", "");
                    p1.playSound(p1.getLocation(), org.bukkit.Sound.ENDERDRAGON_GROWL, 1f, 1f);
                    p2.sendMessage(plugin.getMessageManager().getMessageWithPrefix("bed-destroyed-enemy"));
                }
                
                // Add both parts of the bed to brokenBlocks so it can be restored
                match.getBrokenBlocks().add(event.getBlock().getState());
                for (org.bukkit.block.BlockFace face : new org.bukkit.block.BlockFace[]{
                        org.bukkit.block.BlockFace.NORTH, org.bukkit.block.BlockFace.SOUTH, 
                        org.bukkit.block.BlockFace.EAST, org.bukkit.block.BlockFace.WEST}) {
                    Block relative = event.getBlock().getRelative(face);
                    if (relative.getType() == Material.BED_BLOCK) {
                        match.getBrokenBlocks().add(relative.getState());
                        relative.setType(Material.AIR);
                        break;
                    }
                }
                event.getBlock().setType(Material.AIR);
                
                return;
            }
        }

        boolean isPlaced = match.getPlacedBlocks().stream().anyMatch(b -> b.getLocation().equals(block.getLocation()));
        
        boolean isNearBed = false;
        Location bed1 = match.getArena().getBed1();
        Location bed2 = match.getArena().getBed2();
        if (bed1 != null && bed1.distance(block.getLocation()) <= 15.0) isNearBed = true;
        if (bed2 != null && bed2.distance(block.getLocation()) <= 15.0) isNearBed = true;

        boolean isWhitelisted = block.getType() == Material.ENDER_STONE && isNearBed;

        if (!isPlaced && !isWhitelisted) {
            event.setCancelled(true);
            player.sendMessage(plugin.getMessageManager().getMessageWithPrefix("break-block-deny"));
            return;
        }

        match.getBrokenBlocks().add(event.getBlock().getState());
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        Iterator<Block> it = event.blockList().iterator();
        while (it.hasNext()) {
            Block block = it.next();
            // Prevent TNT from destroying the arena unless it's wood or endstone
            if (block.getType() != Material.ENDER_STONE && block.getType() != Material.WOOD && block.getType() != Material.WOOL) {
                it.remove();
            }
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (player.getItemInHand() != null && player.getItemInHand().getType() == Material.FIREBALL) {
                
                MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
                if (match != null && match.getState() == MatchState.FIGHTING) {
                    event.setCancelled(true);

                        if (player.getItemInHand().getAmount() > 1) {
                            player.getItemInHand().setAmount(player.getItemInHand().getAmount() - 1);
                        } else {
                            player.setItemInHand(null);
                        }

                        Fireball fireball = player.launchProjectile(Fireball.class);
                        fireball.setVelocity(player.getLocation().getDirection().multiply(1.5));
                        fireball.setYield(2.0F); // Small explosion
                }
            }
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        if (player.getGameMode() == GameMode.SPECTATOR) return;

        MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
        if (match == null) return;

        if (match.getState() != MatchState.FIGHTING) {
            event.setCancelled(true);
            return;
        }

        if (match.getKit() == KitType.SUMO) {
            if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK &&
                event.getCause() != EntityDamageEvent.DamageCause.PROJECTILE) {
                event.setCancelled(true); // Only allow combat damage
            } else {
                event.setDamage(0.0); // No real health damage in sumo
            }
        } else {
            // Nullify explosion damage so fireballs/TNT only deal knockback (fireball jump)
            if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION || 
                event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
                event.setDamage(0.0);
            }

            // Handle lethal damage for bedfight/fireball
            if (player.getHealth() - event.getFinalDamage() <= 0) {
                event.setCancelled(true);
                
                UUID oppId = match.getOpponent(player.getUniqueId());
                boolean isP1 = player.getUniqueId().equals(match.getPlayer1());
                if (isP1) {
                    match.addP2Kill();
                } else {
                    match.addP1Kill();
                }
                
                boolean bedBroken = isP1 ? match.isP1BedBroken() : match.isP2BedBroken();
                
                if (bedBroken) {
                    plugin.getMatchManager().endMatch(match, oppId, false);
                } else {
                    plugin.getMatchManager().respawnInMatch(player, match);
                    player.sendMessage(plugin.getMessageManager().getMessageWithPrefix("respawn-bed-intact"));
                }
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        MatchInfo match = plugin.getMatchManager().getMatch(player.getUniqueId());
        if (match == null || match.getState() != MatchState.FIGHTING) return;

        if (match.getKit() == KitType.SUMO) {
            event.setDamage(0.0); // No damage, only knockback
        } else if (match.getKit() == KitType.FIREBALL_FIGHT || match.getKit() == KitType.BEDFIGHT) {
            if (event.getDamager() instanceof Fireball || event.getDamager() instanceof TNTPrimed) {
                event.setDamage(0.0);
                
                double mult;
                double yMult;
                if (event.getDamager() instanceof Fireball) {
                    mult = plugin.getConfig().getDouble("fireball.velocity-multiplier", 1.5);
                    yMult = plugin.getConfig().getDouble("fireball.velocity-y", 1.0);
                } else {
                    mult = plugin.getConfig().getDouble("tnt.velocity-multiplier", 1.2);
                    yMult = plugin.getConfig().getDouble("tnt.velocity-y", 1.2);
                }
                
                org.bukkit.Location pLoc = player.getLocation();
                org.bukkit.Location eLoc = event.getDamager().getLocation();
                
                org.bukkit.util.Vector vector = eLoc.toVector();
                org.bukkit.util.Vector playerVector = pLoc.toVector();
                
                org.bukkit.util.Vector dir = vector.subtract(playerVector);
                if (dir.lengthSquared() > 0) {
                    dir = dir.normalize();
                } else {
                    dir = pLoc.getDirection();
                }
                
                // BedWars1058 uses a negative horizontal multiplier because vector points from player to explosion
                // So multiplying by a negative pushes the player away.
                // We'll multiply by -mult
                org.bukkit.util.Vector horizontalVector = dir.clone().multiply(-mult);
                
                double y = dir.getY();
                if(y < 0 ) y += 1.5;
                if(y <= 0.5) {
                    y = yMult * 1.5; // kb for not jumping
                } else {
                    y = y * yMult * 1.5; // kb for jumping
                }
                
                final org.bukkit.util.Vector finalDir = horizontalVector.setY(y);
                org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    player.setVelocity(finalDir);
                }, 1L);
            }
        }
    }
}
