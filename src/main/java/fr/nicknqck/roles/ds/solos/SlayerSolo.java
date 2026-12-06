package fr.nicknqck.roles.ds.solos;

import fr.nicknqck.GameState;
import fr.nicknqck.Main;
import fr.nicknqck.enums.Roles;
import fr.nicknqck.events.custom.death.UHCDeathEvent;
import fr.nicknqck.events.custom.UHCPlayerBattleEvent;
import fr.nicknqck.player.GamePlayer;
import fr.nicknqck.roles.builder.AutomaticDesc;
import fr.nicknqck.enums.EffectWhen;
import fr.nicknqck.roles.builder.RoleBase;
import fr.nicknqck.enums.TeamList;
import fr.nicknqck.roles.ds.builders.DemonsSlayersRoles;
import fr.nicknqck.enums.Soufle;
import fr.nicknqck.utils.TripleMap;
import fr.nicknqck.utils.event.EventUtils;
import fr.nicknqck.utils.itembuilder.ItemBuilder;
import fr.nicknqck.utils.particles.MathUtil;
import fr.nicknqck.utils.powers.Cooldown;
import fr.nicknqck.utils.powers.ItemPower;
import lombok.NonNull;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nonnull;
import java.util.*;

public class SlayerSolo extends DemonsSlayersRoles {

    private final ItemStack sword = new ItemBuilder(Material.DIAMOND_SWORD).setName("§aLame de Pourfendeur").addEnchant(Enchantment.DAMAGE_ALL, 4).setUnbreakable(true).setDroppable(false).toItemStack();
    private TextComponent desc;

    public SlayerSolo(UUID player) {
        super(player);
    }

    @Override
    public Soufle getSoufle() {
        return Soufle.TOUS;
    }

    @Override
    public void RoleGiven(GameState gameState) {
        addPower(new EauPower(this), true);
        addPower(new VentPower(this), true);
        addPower(new FoudrePower(this), true);
        addPower(new FeuPower(this), true);
        addPower(new RochePower(this), true);
        givePotionEffect(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 9999, 0), EffectWhen.PERMANENT);
        setMaxHealth(24.0);
        setCanuseblade(true);
        owner.setMaxHealth(getMaxHealth());
        owner.setHealth(owner.getMaxHealth());
        AutomaticDesc automaticDesc = new AutomaticDesc(this)
                .addEffects(getEffects())
                .addCustomLine("§7Vous possédez§c 2❤ permanents§7 supplémentaires.")
                .setItems(
          new TripleMap<>(
                  new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{
                          new TextComponent("§7Épée en§b diamant§7 enchanté§c tranchant IV")
                  }),
                  "§aLame de Pourfendeur",
                  0
          ),
          new TripleMap<>(
                  new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{
                       new TextComponent("§7Vous donne l'effet§e Speed I§7 et enchante vos bottes§b Depth Strider III§7 pendant§c 3 minutes")
                  }),
                  "§bSouffle de l'Eau",
                  60*3
          ),
          new TripleMap<>(
                  new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{
                          new TextComponent("§7Vous donne l'effet§e Speed II§7 et§a No Fall§7 pendant§c 2 minutes")
                  }),
                  "§aSouffle du Vent",
                  60*3
          ),
          new TripleMap<>(
                  new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{
                      new TextComponent("§7Déclenche un§c timer§7 de§c 60 secondes§7, durant lesquelles le §cpremier§7 coup porté à chaque§c joueur\n" +
                              "§7infligera§c 2❤§7 supplémentaires ainsi que l'effet§8 Slowness I§7 pendant§c 15 secondes§7.")
                  }),
                  "§eSouffle de la Foudre",
                  60*5
        ),
        new TripleMap<>(
                new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[] {
                        new TextComponent("§7Vous donne l'effet§6 Résistance au feu§7 et§c 20%§7 de§c chance§7 de§6 brûler§7 les joueurs que vous frappez pendant§c 3 minutes§7.")
                }),
                "§cSouffle du Feu",
                60*3
        ),
        new TripleMap<>(
                new HoverEvent(HoverEvent.Action.SHOW_TEXT, new BaseComponent[]{
                    new TextComponent("§7En visant un joueur, permet de l'enfermer dans une boule de pierre\n" +
                            "§7et de vous §ctéléporter§7 au-dessus de cette dernière, également, vous donne§c 10 secondes§7 de§6 Haste II§7.")
                }),
                "§8Souffle de la Roche",
                60*8-15
        )
                );
        this.desc = automaticDesc.getText();
    }

    @Nonnull
    @Override
    public TextComponent getComponent() {
        return this.desc;
    }

    @Override
    public void GiveItems() {
        giveItem(owner, false, getItems());
    }

    @Override
    public String getName() {
        return "Pourfendeur Solitaire";
    }

    @Override
    public @NonNull Roles getRoles() {
        return Roles.SlayerSolo;
    }

    @Override
    public @NonNull TeamList getOriginTeam() {
        return TeamList.Solo;
    }

    @Override
    public ItemStack[] getItems() {
        return new ItemStack[] {
                sword
        };
    }
    private static class FoudrePower extends ItemPower implements Listener {

        private boolean using = false;
        private final List<UUID> taped = new ArrayList<>();

        protected FoudrePower(RoleBase role) {
            super("§eSouffle de la Foudre", new Cooldown(60*6), new ItemBuilder(Material.GLOWSTONE_DUST).setName("§eSouffle de la Foudre"), role);
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> args) {
            if (getInteractType().equals(InteractType.INTERACT)) {
                this.using = true;
                this.taped.clear();
                player.sendMessage("§7Votre§e Foudre§7 est prête, vous avez maintenant§c 60 secondes§7 pour l'utiliser sur un§c joueur§7.");
                EventUtils.registerRoleEvent(this);
                new EndFoudreRunnable(getRole().getGameState(), this).runTaskTimer(getPlugin(), 0, 20);
                return true;
            }
            return false;
        }
        @EventHandler
        private void onDamage(UHCPlayerBattleEvent event) {
            if (!event.getDamager().getUuid().equals(getRole().getPlayer()))return;
            if (this.using) {
                if (this.taped.contains(event.getVictim().getUuid()))return;
                Player victim = (Player) event.getOriginEvent().getEntity();
                victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 20*15, 0, false, false));
                victim.sendMessage("§7Vous subissez une§e foudre§c très puissante§7.");
                this.taped.add(event.getVictim().getUuid());
                getRole().getGameState().spawnLightningBolt(victim.getWorld(), victim.getLocation());
                if (victim.getHealth() - 4.0 <= 0.0) {
                    victim.damage(9999.0, event.getOriginEvent().getDamager());
                } else {
                    victim.setHealth(victim.getHealth()-4.0);
                    victim.damage(0.0, event.getOriginEvent().getDamager());
                }
            }
        }
        private static class EndFoudreRunnable extends BukkitRunnable {

            private final GameState gameState;
            private final FoudrePower power;
            private int timeLeft = 60;

            private EndFoudreRunnable(GameState gameState, FoudrePower power) {
                this.gameState = gameState;
                this.power = power;
            }

            @Override
            public void run() {
                if (!gameState.getServerState().equals(GameState.ServerStates.InGame)) {
                    EventUtils.unregisterEvents(power);
                    cancel();
                    return;
                }
                if (timeLeft == 0) {
                    power.getRole().getGamePlayer().sendMessage("§7Vous ne ressentez plus la§e Foudre§7 dans votre corps.");
                    EventUtils.unregisterEvents(power);
                    cancel();
                    return;
                }
                timeLeft--;
            }
        }
    }
    private static class VentPower extends ItemPower implements Listener{

        protected VentPower(RoleBase role) {
            super("§aSouffle du vent", new Cooldown(60*5), new ItemBuilder(Material.FEATHER).setName("§aSouffle du Vent"), role);
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> args) {
            if (getInteractType().equals(InteractType.INTERACT)) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20*120, 1, false, false), true);
                player.sendMessage("§7Vous activez votre §aSouffle du Vent");
                EventUtils.registerRoleEvent(this);
                Bukkit.getScheduler().runTaskLaterAsynchronously(getPlugin(), () -> {
                    assert player.isOnline();
                    if (GameState.getInstance().getServerState().equals(GameState.ServerStates.InGame)){
                        player.sendMessage("§7Votre§a Souffle du Vent§7 est maintenant désactivé");
                    }
                    EventUtils.unregisterEvents(this);
                },20*120);
                return true;
            }
            return false;
        }
        @EventHandler
        private void onFall(EntityDamageEvent event) {
            if (event.getCause().equals(EntityDamageEvent.DamageCause.FALL)) {
                if (event.getEntity().getUniqueId().equals(getRole().getPlayer())) {
                    event.setCancelled(true);
                }
            }
        }
    }
    private static class EauPower extends ItemPower implements Listener {

        protected EauPower(RoleBase role) {
            super("§bSouffle de l'Eau", new Cooldown(60*6), new ItemBuilder(Material.NETHER_STAR).setName("§bSouffle de l'Eau"), role);
            EventUtils.registerRoleEvent(this);
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> args) {
            if (getInteractType().equals(InteractType.INTERACT)) {
                player.sendMessage("§7Vous activez le§b Souffle de l'Eau");
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20*180, 0, false, false));
                ItemStack boots = player.getInventory().getBoots();
                if (boots != null) {
                    ItemMeta mBoots = boots.getItemMeta();
                    if (mBoots != null) {
                        mBoots.addEnchant(Enchantment.DEPTH_STRIDER, 3, true);
                        boots.setItemMeta(mBoots);
                        player.getInventory().setBoots(boots);
                        Bukkit.getScheduler().runTaskLater(getPlugin(), () -> {
                            ItemStack boot = player.getInventory().getBoots();
                            if (boot != null) {
                                ItemMeta mBoot = boot.getItemMeta();
                                if (mBoot == null)return;
                                if (mBoot.hasEnchant(Enchantment.DEPTH_STRIDER)) {
                                    mBoot.removeEnchant(Enchantment.DEPTH_STRIDER);
                                    boot.setItemMeta(mBoot);
                                    player.getInventory().setBoots(boot);
                                    if (GameState.getInstance().getServerState().equals(GameState.ServerStates.InGame)){
                                        player.sendMessage("§7Votre§b Souffle de l'Eau§7 ne fait plus effet");
                                    }
                                }
                            }
                        }, 20*180);
                    }
                }
                return true;
            }
            return false;
        }
        @EventHandler
        private void onDie(UHCDeathEvent event) {
            if (event.getRole() == null)return;
            if (event.getRole().getPowers().contains(this)) {
                if (event.getPlayer().getUniqueId().equals(getRole().getPlayer())) {
                    ItemStack boots = event.getPlayer().getInventory().getBoots();
                    if (boots != null) {
                        if (!boots.hasItemMeta())return;
                        final ItemMeta meta = boots.getItemMeta();
                        if (meta.hasEnchant(Enchantment.DEPTH_STRIDER)) {
                            meta.removeEnchant(Enchantment.DEPTH_STRIDER);
                            boots.setItemMeta(meta);
                            event.getPlayer().getInventory().setBoots(boots);
                        }
                    }
                }
            }
        }
    }
    private static class FeuPower extends ItemPower implements Listener{

        protected FeuPower(RoleBase role) {
            super("§cSouffle du Feu", new Cooldown(60*6), new ItemBuilder(Material.BLAZE_ROD).setName("§cSouffle du Feu"), role);
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> args) {
            if (getInteractType().equals(InteractType.INTERACT)) {
                player.sendMessage("§7Activation du§c Souffle du Feu");
                player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 20*180, 0, false, false));
                EventUtils.registerRoleEvent(this);
                new FeuRunnable(getRole().getGameState(), this);
                return true;
            }
            return false;
        }
        @EventHandler
        private void onBaston(UHCPlayerBattleEvent event) {
            if (event.isPatch()) return; // l'événement est appelé deux fois par coup (avant et après le patch)
            if (event.getDamager().getUuid().equals(getRole().getPlayer())) {
                if (Main.RANDOM.nextInt(100) < 20) {
                    event.getOriginEvent().getEntity().setFireTicks(20*20);
                }
            }
        }
        private static final class FeuRunnable extends BukkitRunnable {

            private int timeRemaining;
            private final GameState gameState;
            private final FeuPower feuPower;

            private FeuRunnable(GameState gameState, FeuPower feuPower) {
                this.gameState = gameState;
                this.feuPower = feuPower;
                this.timeRemaining = 180;
                runTaskTimerAsynchronously(feuPower.getPlugin(), 0, 20);
            }

            @Override
            public void run() {
                if (!gameState.getServerState().equals(GameState.ServerStates.InGame)) {
                    cancel();
                    return;
                }
                timeRemaining--;
                if (timeRemaining <= 0) {
                    final Player owner = Bukkit.getPlayer(feuPower.getRole().getPlayer());
                    if (owner != null) {
                        owner.sendMessage("§7Votre§c Souffle du Feu§7 est maintenant§c désactivé");
                    }
                    cancel();
                    EventUtils.unregisterEvents(this.feuPower);
                }
            }
        }
    }
    private static class RochePower extends ItemPower {

        protected RochePower(RoleBase role) {
            super("§8Souffle de la Roche", new Cooldown(60*8), new ItemBuilder(Material.STONE_AXE).setName("§8Souffle de la Roche").addEnchant(Enchantment.ARROW_DAMAGE, 1).hideEnchantAttributes(), role);
            setTargetDistance(25);
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> args) {
            if (getInteractType().equals(InteractType.INTERACT)) {
                Player target = getTarget();
                if (target != null) {
                    GamePlayer gamePlayer = getRole().getGameState().getGamePlayer().get(target.getUniqueId());
                    if (gamePlayer == null) {
                        player.sendMessage("§c"+target.getDisplayName()+"§7 n'est pas en jeu");
                        return false;
                    }
                    gamePlayer.stun(10);
                    final Set<Location> sphere = new MathUtil().sphere(target.getLocation(), 4, true);
                    // On ne remplace que l'air : sinon le sol sous la cible est transformé puis retiré (trou dans le terrain)
                    sphere.removeIf(loc -> loc.getBlock().getType() != Material.AIR);
                    Bukkit.getScheduler().runTask(getPlugin(), () -> {
                        for (final Location loc : sphere) {
                            loc.getBlock().setType(Material.STONE);
                        }
                    });
                    Bukkit.getScheduler().runTaskLaterAsynchronously(getPlugin(), () -> {
                        Bukkit.getScheduler().runTask(getPlugin(), () -> {
                            for (final Location loc : sphere) {
                                loc.getBlock().setType(Material.AIR);
                            }
                        });
                        assert player.isOnline();
                        if (GameState.getInstance().getServerState().equals(GameState.ServerStates.InGame)){
                            player.sendMessage("§7Votre§8 Souffle de la Roche§7 s'arrête maintenant");
                        }
                    }, 20*15);
                    player.teleport(new Location(target.getWorld(), target.getLocation().getX(), target.getLocation().getY()+6.0, target.getLocation().getZ()));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.FAST_DIGGING, 20*15, 1, false, false));
                    player.sendMessage("§7Vous avez utilisé votre§8 Souffle de la Roche");
                    return true;
                } else {
                    player.sendMessage("§cIl faut viser un joueur");
                    return false;
                }
            }
            return false;
        }
    }
}