package fr.nicknqck.roles.ns.solo;

import fr.nicknqck.GameState;
import fr.nicknqck.Main;
import fr.nicknqck.enums.Roles;
import fr.nicknqck.events.custom.power.CooldownFinishEvent;
import fr.nicknqck.events.custom.roles.TeamChangeEvent;
import fr.nicknqck.events.custom.roles.ns.IzanamiFinishEvent;
import fr.nicknqck.events.custom.roles.ns.IzanamiStartEvent;
import fr.nicknqck.player.GamePlayer;
import fr.nicknqck.roles.builder.AutomaticDesc;
import fr.nicknqck.enums.EffectWhen;
import fr.nicknqck.roles.builder.RoleBase;
import fr.nicknqck.enums.TeamList;
import fr.nicknqck.enums.EChakras;
import fr.nicknqck.enums.Intelligence;
import fr.nicknqck.roles.ns.akatsuki.ItachiV2;
import fr.nicknqck.roles.ns.builders.EUchiwaType;
import fr.nicknqck.roles.ns.builders.IUchiwa;
import fr.nicknqck.roles.ns.builders.NSSoloRoles;
import fr.nicknqck.roles.ns.power.Genjutsu;
import fr.nicknqck.roles.ns.power.Izanagi;
import fr.nicknqck.roles.ns.power.IzanamiV2;
import fr.nicknqck.roles.ns.power.SuperSusanoPower;
import fr.nicknqck.utils.GlobalUtils;
import fr.nicknqck.utils.Loc;
import fr.nicknqck.utils.StringUtils;
import fr.nicknqck.utils.event.EventUtils;
import fr.nicknqck.utils.itembuilder.ItemBuilder;
import fr.nicknqck.utils.powers.CommandPower;
import fr.nicknqck.utils.powers.Cooldown;
import fr.nicknqck.utils.powers.ItemPower;
import lombok.NonNull;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nonnull;
import java.util.*;

public class ShisuiSolo extends NSSoloRoles implements Listener, IUchiwa {

    private final List<UUID> cantChangeTeam = new ArrayList<>();
    private RoleBase infected = null;

    public ShisuiSolo(UUID player) {
        super(player);
    }

    @Override
    public @NonNull Intelligence getIntelligence() {
        return Intelligence.GENIE;
    }

    @Override
    public EChakras[] getChakrasCanHave() {
        return new EChakras[] {
                EChakras.KATON
        };
    }

    @Override
    public String getName() {
        return "Shisui";
    }

    @Override
    public @NonNull Roles getRoles() {
        return Roles.Shisui;
    }

    @Override
    public @NonNull TeamList getOriginTeam() {
        return TeamList.Shisui;
    }

    @Nonnull
    @Override
    public TextComponent getComponent() {
        return new AutomaticDesc(this)
                .addEffects(getEffects())
                .setPowers(getPowers())
                .addCustomLine(this.infected == null ?
                        "§7Votre§e Izanami§7 ne peut pas avoir les missions: \"§fRester loin de vous (§c30 blocs§f) pendant§c 1 minute§7\"§7 et \"§fRester proche de la cible (§c20 blocs§f) pendant§c 5 minutes§7\""
                        : "")
                .addCustomLine("§7Vous êtes immunisé contre TOUT ce qui vous ferait changer de camp")
                .addCustomLine("§7Une fois que vous avez infecté un joueur, il ne pourra plus changer de camp")
                .addCustomLine("§7Tant que votre§a Shuriken Jutsu§7 est en cooldown, vous ferez§c 20%§7 de§c dégâts supplémentaires")
                .getText();
    }

    @Override
    public boolean isCanBeHokage() {
        return true;
    }

    @Override
    public void RoleGiven(GameState gameState) {
        givePotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, false, false), EffectWhen.PERMANENT);
        givePotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 60, 0, false, false), EffectWhen.PERMANENT);
        addPower(new Genjutsu(this), true);
        addPower(new KotoAmatsukamiPower(this), true);
        addPower(new SuperSusanoPower(this, null,
                "§7Vous offre pendant§c 5 minutes§7 l'effet§9 Résistance I§7."), true);
        addPower(new Izanagi(this));
        addPower(new ShurikenjutsuCommand(this));
        addKnowedRole(ItachiV2.class);
        EventUtils.registerRoleEvent(this);
        setCanBeHokage(true);
        this.cantChangeTeam.add(getPlayer());
    }
    @EventHandler
    private void onEndIzanami(@NonNull final IzanamiFinishEvent event) {
        if (event.getInfecteur().getPlayer().equals(this.getPlayer())) {//donc si notre Shisui est l'infecteur
            event.getInfected().getGamePlayer().startChatWith("§e"+event.getInfected().getName(), "!", this.getClass());
            event.getTarget().sendMessage("§7Vous possédez maintenant un chat commun avec§e Shisui§7, il suffira de commencer votre message par un§c !");
            getGamePlayer().startChatWith("§e"+getName(), "!", event.getInfected().getClass());
            event.getOwner().sendMessage("§7Vous possédez maintenant un chat commun avec §c"+event.getTarget().getName()+"§7, il suffira de commencer votre message par un§c !");
            if (!event.isSuccessful()) {//Izanami raté : le chat commun reste, mais la cible ne rejoint pas Shisui (Shisui, lui, croit que ça a fonctionné)
                event.getTarget().sendMessage("§7Malgré votre chat commun avec§e Shisui§7, vous§c ne gagnez pas§7 avec lui : vous restez dans votre camp.");
                return;
            }
            this.infected = event.getInfected();
            this.cantChangeTeam.add(event.getInfected().getPlayer());
        }
    }
    @EventHandler
    private void onStartIzanami(@NonNull final IzanamiStartEvent event) {//Toutes ces choses pour ne pas avoir certaines missions
        // seul l'Izanami de Shisui est concerné, pas celui d'Itachi, d'Obito ou de Sasuke
        if (event.getUser() == null || !event.getUser().getUuid().equals(getPlayer())) return;
        @NonNull final List<IzanamiV2.MissionUser> muLIST = new ArrayList<>();
        @NonNull final List<IzanamiV2.MissionTarget> mtLIST = new ArrayList<>();
        for (@NonNull final IzanamiV2.MissionUser mu : event.getMissionUserList()) {
            if (mu.equals(IzanamiV2.MissionUser.Rester)) {
                continue;
            }
            muLIST.add(mu);
        }
        if (muLIST.size() < 2) {
            for (IzanamiV2.MissionUser mu : IzanamiV2.MissionUser.values()) {
                if (muLIST.size() == 2)break;
                if (mu.equals(IzanamiV2.MissionUser.Rester))continue;
                if (!muLIST.contains(mu)) {
                    muLIST.add(mu);
                }
            }
        }
        for (@NonNull final IzanamiV2.MissionTarget mt : event.getMissionTargetList()) {
            if (mt.equals(IzanamiV2.MissionTarget.Distance)) {
                continue;
            }
            mtLIST.add(mt);
        }
        if (mtLIST.isEmpty()) {
            for (IzanamiV2.MissionTarget mt : IzanamiV2.MissionTarget.values()) {
                if (mtLIST.size() == 1)break;
                if (mt.equals(IzanamiV2.MissionTarget.Distance))continue;
                mtLIST.add(mt);
            }
        }
        event.getMissionTargetList().clear();
        event.getMissionTargetList().addAll(mtLIST);
        event.getMissionUserList().clear();
        event.getMissionUserList().addAll(muLIST);
    }

    @Override
    public @NonNull EUchiwaType getUchiwaType() {
        return EUchiwaType.INUTILE;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    private void onChangeTeam(@NonNull final TeamChangeEvent event) {
        if (this.cantChangeTeam.contains(event.getRole().getPlayer())) {
            event.setCancelled(true);
        }
    }

    private static class KotoAmatsukamiPower extends ItemPower implements Listener {

        private final ShisuiSolo shisuiSolo;

        private KotoAmatsukamiPower(@NonNull ShisuiSolo role) {
            super("Kotoamatsukami", null, new ItemBuilder(Material.NETHER_STAR).setName("§cKotoamatsukami"), role,
                    "§7Ouvre un menu vous permettant de sélectionner un joueur proche de vous à moins de§c 50 blocs§7",
                    "",
                    "§7Une fois choisi, cela démarrera une infection fonctionnant avec un système de§c points§7: ",
                    "",
                    "§8 -§7 5 blocs§2 + 25 points",
                    "§8 -§7 10 blocs§a + 15 points",
                    "§8 -§7 20 blocs§6 + 10 points",
                    "§8 -§7 40 blocs§c + 5 points",
                    "",
                    "§7Une fois arrivé à§6 2500 points§7 le joueur visé rejoindra votre camp et devra donc gagner avec vous.");
            this.shisuiSolo = role;
            setMaxUse(1);
            EventUtils.registerRoleEvent(this);
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> map) {
            final List<Player> playerList = new ArrayList<>(Loc.getNearbyPlayersExcept(player, 50));
            if (!playerList.isEmpty()) {
                if (!Main.getInstance().getGameConfig().getNarutoConfig().isShisuiKotoAmatsukamiInfectSolo()) {
                    for (Player target : new ArrayList<>(playerList)) {
                        final GamePlayer gamePlayer = GamePlayer.of(target.getUniqueId());
                        if (gamePlayer == null) {
                            playerList.remove(target);
                            continue;
                        }
                        if (!gamePlayer.check()) {
                            playerList.remove(target);
                            continue;
                        }
                        if (gamePlayer.getRole().getTeam().isSolo()) {
                            playerList.remove(target);
                        }
                    }
                }
            }
            if (playerList.isEmpty()) {
                player.sendMessage("§cIl n'y a pas assez de personnes valides autour de vous pour utiliser cette technique.");
                return false;
            }
            final Inventory inv = Bukkit.createInventory(player, 54, "§7(§c!§7)§c Kotoamatsukami");
            for (@NonNull final Player target : playerList) {
                inv.addItem(new ItemBuilder(GlobalUtils.getPlayerHead(target.getName())).setSkullOwner(target.getName()).setName("§a"+target.getName()).toItemStack());
            }
            player.openInventory(inv);
            return false;
        }
        @EventHandler
        private void onInventoryClick(@NonNull final InventoryClickEvent event) {
            if (event.getCurrentItem() == null)return;
            if (event.getCurrentItem().getItemMeta() == null)return;
            if (!event.getCurrentItem().getItemMeta().hasDisplayName())return;
            if (event.getInventory() == null)return;
            if (event.getInventory().getTitle() == null)return;
            if (event.getWhoClicked() == null)return;
            if (!event.getWhoClicked().getUniqueId().equals(getRole().getPlayer()))return;
            if (event.getInventory().getTitle().equalsIgnoreCase("§7(§c!§7)§c Kotoamatsukami")) {
                event.setCancelled(true);
                String name = event.getCurrentItem().getItemMeta().getDisplayName().substring(2);
                final Player target = Bukkit.getPlayer(name);
                System.out.println(name);
                if (target != null) {
                    event.getWhoClicked().closeInventory();
                    if (getRole().getGameState().hasRoleNull(target.getUniqueId())) {
                        event.getWhoClicked().sendMessage("§cImpossible de démarrer le§a Kotoamatsukami§c, §b"+target.getName()+"§c n'a pas de rôle.");
                        return;
                    }
                    new KotoRunnable(this.getRole().getGameState(), this, getRole().getGameState().getGamePlayer().get(target.getUniqueId())).runTaskTimer(getPlugin(), 0, 20);
                    setUse(getUse()+1);
                    event.getWhoClicked().sendMessage("§7Démarrage du§c Kotoamatsukami");
                }
            }
        }
        private static class KotoRunnable extends BukkitRunnable {

            private final GameState gameState;
            private final KotoAmatsukamiPower power;
            private final GamePlayer gameTarget;
            private int points = 0;

            private KotoRunnable(GameState gameState, KotoAmatsukamiPower power, GamePlayer uuidTarget) {
                this.gameState = gameState;
                this.power = power;
                this.gameTarget = uuidTarget;
                power.getRole().getGamePlayer().getActionBarManager().addToActionBar("shisui.kotoamatsukami", "§bNombre de points: §c"+this.points+"§b/§62500");
            }

            @SuppressWarnings("deprecation")
            @Override
            public void run() {
                if (!gameState.getServerState().equals(GameState.ServerStates.InGame)) {
                    cancel();
                    return;
                }
                if (this.points >= 2500) {
                    this.power.getRole().getGamePlayer().sendMessage("§7Votre§c Kotoamatsukami§7 a réussi,§c "+this.gameTarget.getPlayerName()+"§7 rejoint votre équipe.");
                    this.power.getRole().getGamePlayer().getActionBarManager().removeInActionBar("shisui.kotoamatsukami");
                    gameTarget.getRole().setTeam(TeamList.Shisui);
                    gameTarget.sendMessage("§7Vous avez rejoint le camp de§e Shisui§7, vous gagnez maintenant avec lui");
                    final Player player = Bukkit.getPlayer(gameTarget.getUuid());
                    if (player != null) {
                        player.sendTitle("§7Vous avez rejoint le camp§e Shisui", "§7Vous gagnez maintenant avec§e "+this.power.getRole().getGamePlayer().getPlayerName());
                    }
                    this.gameTarget.getRole().setSuffixString(this.gameTarget.getRole().getSuffixString()+" §7(§eKotoamatsukami§7)§r");
                    this.power.shisuiSolo.cantChangeTeam.add(gameTarget.getUuid());
                    cancel();
                    return;
                } else
                {
                    if (!this.power.shisuiSolo.getGamePlayer().isAlive())return;
                    final Location loc = this.power.getRole().getGamePlayer().getLastLocation();
                    final List<Player> playerList = new ArrayList<>(Loc.getNearbyPlayers(loc, 40));
                    if (playerList.isEmpty())return;
                    for (@NonNull final Player player : playerList) {
                        if (!player.getUniqueId().equals(this.gameTarget.getUuid()))continue;
                        if (loc.distance(player.getLocation()) <= 40) {
                            this.points+=5;//Moins de 40 blocs +5 points
                        }
                        if (loc.distance(player.getLocation()) <= 20) {
                            this.points+=5;//Moins de 20 blocs +10 points
                        }
                        if (loc.distance(player.getLocation()) <= 10) {
                            this.points+=5;//Moins de 10 blocs +15 points
                        }
                        if (loc.distance(player.getLocation()) <= 5) {
                            this.points+=10;//Moins de 5 blocs + 25 points
                        }
                    }
                }
                if (this.power.shisuiSolo.infected != null) {
                    if (!this.power.shisuiSolo.infected.getGamePlayer().isAlive())return;
                    final Location loc = this.power.shisuiSolo.infected.getGamePlayer().getLastLocation();
                    final List<Player> playerList = new ArrayList<>(Loc.getNearbyPlayers(loc, 20));
                    if (playerList.isEmpty())return;
                    for (@NonNull final Player player : playerList) {
                        if (!player.getUniqueId().equals(this.gameTarget.getUuid()))continue;
                        if (loc.distance(player.getLocation()) <= 40) {
                            this.points+=5;//Moins de 40 blocs +5 points
                        }
                        if (loc.distance(player.getLocation()) <= 20) {
                            this.points+=5;//Moins de 20 blocs +10 points
                        }
                        if (loc.distance(player.getLocation()) <= 10) {
                            this.points+=5;//Moins de 10 blocs +15 points
                        }
                        if (loc.distance(player.getLocation()) <= 5) {
                            this.points+=10;//Moins de 5 blocs + 25 points
                        }
                    }
                }
                power.getRole().getGamePlayer().getActionBarManager().updateActionBar("shisui.kotoamatsukami", "§bNombre de points: §c"+this.points+"§b/§62500");
            }
        }
    }
    private static class ShurikenjutsuCommand extends CommandPower implements Listener{

        private boolean activate = false;
        private final Cooldown cooldown;

        public ShurikenjutsuCommand(@NonNull RoleBase role) {
            super("/ns shurikenjutsu", "shurikenjutsu", null, role, CommandType.NS,
                    "§7Vous permet d'§aactiver§7 ou de§c désactiver§7 votre§c Shuriken Jutsu§7",
                    "",
                    "§7Quand il est§a activé§7 en faisant§c clic droit§7 avec une§c épée§7 vous pourrez lancer une§c flèche§7 qui,",
                    "§7si elle touche un joueur, lui infligera un effet de§c stun§7 pendant§c 0,5s",
                    "",
                    "§cAttention, par défaut ce pouvoir est§4 désactivé");
            EventUtils.registerRoleEvent(this);
            this.cooldown = new Cooldown(30);
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> map) {
            if (this.activate) {
                player.sendMessage("§7Vous avez§c désactivé§7 votre§6 Shuriken Jutsu");
                this.activate = false;
            } else {
                player.sendMessage("§7Vous avez§a activé§7 votre§6 Shuriken Jutsu");
                this.activate = true;
            }
            return true;
        }
        @EventHandler
        private void onInteract(@NonNull final PlayerInteractEvent event) {
            if (!event.getPlayer().getUniqueId().equals(getRole().getPlayer()))return;
            if (event.getPlayer().getItemInHand() != null) {
                if (!this.activate)return;
                if (event.getPlayer().getItemInHand().getType().name().contains("SWORD")) {
                    if (!event.getAction().name().contains("RIGHT"))return;
                    if (this.cooldown.isInCooldown()) {
                        event.getPlayer().sendMessage("§cVous êtes en cooldown:§b "+ StringUtils.secondsTowardsBeautiful(cooldown.getCooldownRemaining()));
                        return;
                    }
                    @NonNull final Arrow arrow = event.getPlayer().launchProjectile(Arrow.class);
                    arrow.setBounce(false);
                    arrow.setVelocity(event.getPlayer().getLocation().getDirection().normalize().multiply(5));
                    event.getPlayer().playSound(event.getPlayer().getEyeLocation(), Sound.SHOOT_ARROW, 8, 1);
                    this.cooldown.use();
                    event.getPlayer().sendMessage("§7Vous lancez un§c Shuriken§7.");
                    arrow.setMetadata("shisui.stunarrow", new FixedMetadataValue(Main.getInstance(), arrow.getUniqueId()));
                    event.setCancelled(true);
                }
            }
        }
        @EventHandler
        private void CooldownEndEvent(@NonNull final CooldownFinishEvent event) {
            if (event.getCooldown().getUniqueId().equals(this.cooldown.getUniqueId())) {
                getRole().getGamePlayer().sendMessage("§7Vous pouvez à nouveau lancer un§c Shuriken§7.");
            }
        }
        @EventHandler
        private void EntityDamageByEntityEvent(@NonNull final EntityDamageByEntityEvent event) {
            if (event.getDamager() instanceof Arrow) {
                if (!(((Arrow) event.getDamager()).getShooter() instanceof Player))return;
                if (!(event.getEntity() instanceof Player))return;
                if (!((Player) ((Arrow) event.getDamager()).getShooter()).getUniqueId().equals(getRole().getPlayer()))return;
                if (event.getDamager().hasMetadata("shisui.stunarrow")) {
                    if (getRole().getGameState().getGamePlayer().containsKey(event.getEntity().getUniqueId())) {
                        getRole().getGameState().getGamePlayer().get(event.getEntity().getUniqueId()).stun(10, false, false);
                        ((Player) event.getEntity()).setHealth(Math.max(1.0, ((Player) event.getEntity()).getHealth()-1.0));
                        event.getDamager().removeMetadata("shisui.stunarrow", Main.getInstance());
                        ((Player) ((Arrow) event.getDamager()).getShooter()).sendMessage("§7Votre§c Shuriken§7 a§a stun§c "+((Player) event.getEntity()).getDisplayName());
                    }
                }
            }
            if (!event.getDamager().getUniqueId().equals(getRole().getPlayer()))return;
            if (this.cooldown.isInCooldown()) {
                event.setDamage(event.getDamage()*1.20);//+20% de dégâts
            }
        }
    }
}
