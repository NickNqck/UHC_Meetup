package fr.nicknqck.roles.ns.shinobi;

import fr.nicknqck.GameState;
import fr.nicknqck.Main;
import fr.nicknqck.enums.Roles;
import fr.nicknqck.events.custom.death.UHCDeathEvent;
import fr.nicknqck.events.custom.UHCPlayerBattleEvent;
import fr.nicknqck.player.GamePlayer;
import fr.nicknqck.roles.builder.AutomaticDesc;
import fr.nicknqck.enums.EffectWhen;
import fr.nicknqck.roles.builder.RoleBase;
import fr.nicknqck.enums.EChakras;
import fr.nicknqck.enums.Intelligence;
import fr.nicknqck.roles.ns.builders.ShinobiRoles;
import fr.nicknqck.utils.Loc;
import fr.nicknqck.utils.event.EventUtils;
import fr.nicknqck.utils.itembuilder.ItemBuilder;
import fr.nicknqck.utils.particles.MathUtil;
import fr.nicknqck.utils.powers.Cooldown;
import fr.nicknqck.utils.powers.ItemPower;
import lombok.NonNull;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.EnumParticle;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class KonohamaruV2 extends ShinobiRoles implements Listener {

    private boolean knowNaruto = false;

    public KonohamaruV2(UUID player) {
        super(player);
    }

    @Override
    public @NonNull Intelligence getIntelligence() {
        return Intelligence.MOYENNE;
    }

    @Override
    public EChakras[] getChakrasCanHave() {
        return new EChakras[] {
                EChakras.KATON
        };
    }

    @Override
    public String getName() {
        return "Konohamaru";
    }

    @Override
    public @NonNull Roles getRoles() {
        return Roles.Konohamaru;
    }

    @Nonnull
    @Override
    public TextComponent getComponent() {
        return new AutomaticDesc(this)
                .addEffects(getEffects())
                .setPowers(getPowers())
                .addCustomLine("§7Vous possédez une barre de points invisible augmentant quand vous êtes proche de§a Naruto§7, à chaque palier vous obtiendrez quelque chose: \n\n" +
                        "§8 - §a1000 points§7: Vous obtiendrez l'effet§c Force I§7 proche de§a Naruto§7.\n\n" +
                        "§8 -§a 2000 points§7: Vous connaîtrez le joueur possédant le rôle de§a Naruto§7, à partir de là, à sa mort vous obtiendrez le§a Rasengan§7.")
                .getText();
    }

    @Override
    public void RoleGiven(GameState gameState) {
        new NarutoRunnable(this, getGameState());
        addPower(new NueArdente(this), true);
    }
    @EventHandler
    private void onDeath(@NonNull final UHCDeathEvent event) {
        if (event.getRole() instanceof NarutoV2) {
            if (knowNaruto) {
                addPower(new Rasengan(this), true);
            }
        }
    }
    private static class Rasengan extends ItemPower {

        private Rasengan(@NonNull RoleBase role) {
            super("Rasengan", new Cooldown(120), new ItemBuilder(Material.NETHER_STAR).setName("§aRasengan"), role,
                    "§7En frappant un joueur, vous permet de§a repousser le joueur§7 en lui infligeant§c 2❤§7 de§c dégâts");
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> map) {
            if (getInteractType().equals(InteractType.ATTACK_ENTITY)) {
                @NonNull final UHCPlayerBattleEvent uhcEvent = (UHCPlayerBattleEvent) map.get("event");
                @NonNull final EntityDamageByEntityEvent event = uhcEvent.getOriginEvent();
                if (!(event.getEntity() instanceof Player))return false;
                ((Player) event.getEntity()).setHealth(Math.max(1.0, ((Player) event.getEntity()).getHealth()-4.0));
                MathUtil.sendParticle(EnumParticle.EXPLOSION_LARGE, event.getEntity().getLocation());
                // repousse la cible à l'opposé de Konohamaru (et non dans la direction où regarde la cible)
                org.bukkit.util.Vector push = event.getEntity().getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
                if (push.lengthSquared() < 1.0E-4) push = player.getLocation().getDirection().setY(0);
                if (push.lengthSquared() < 1.0E-4) push = new org.bukkit.util.Vector(1, 0, 0);
                event.getEntity().setVelocity(push.normalize().multiply(3.0));
                player.sendMessage("§aRASENGAN !");
                event.getEntity().sendMessage("§7Vous avez été touché par un§a Rasengan");
                event.setCancelled(true);
                return true;
            }
            if (getInteractType().equals(InteractType.INTERACT)) {
                if (((PlayerInteractEvent) map.get("event")).getAction().name().contains("RIGHT")){
                    player.sendMessage("§7Il faut frapper un joueur pour déclencher le§a Rasengan");
                }
                return false;
            }
            return false;
        }
    }
    private static class NueArdente extends ItemPower {

        public NueArdente(@NonNull RoleBase role) {
            super("Nuée Ardente", new Cooldown(60*3), new ItemBuilder(Material.SULPHUR).setName("§aNuée Ardente"), role,
                    "§7Donne l'effet§c Blindness I§7 pendant§c 20 secondes§7 à tous les joueurs proches.");
        }

        @Override
        public boolean onUse(@NonNull Player player, @NonNull Map<String, Object> map) {
            if (getInteractType().equals(InteractType.INTERACT)) {
                final List<Player> playerList = new ArrayList<>(Loc.getNearbyPlayersExcept(player, 25));
                if (playerList.isEmpty())return false;
                player.sendMessage("§aNuées Ardentes !");
                for (Player p : playerList) {
                    if (player.canSee(p)) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 20*20, 0, false, false), true);
                        p.sendMessage("Vous venez d'être touché par les §8Nuées Ardentes §fde §aKonohamaru");
                        player.sendMessage("§7§l"+p.getName()+"§7 a été touché");
                    }
                }
                return true;
            }
            return false;
        }
    }
    private static class NarutoRunnable extends BukkitRunnable {

        private final KonohamaruV2 konohamaru;
        private final GameState gameState;
        private int point = 0;

        private NarutoRunnable(KonohamaruV2 konohamaru, GameState gameState) {
            this.konohamaru = konohamaru;
            this.gameState = gameState;
            runTaskTimer(Main.getInstance(), 20, 20);
        }

        @Override
        public void run() {
            if (!gameState.getServerState().equals(GameState.ServerStates.InGame)) {
                cancel();
                return;
            }
            if (this.point >= 2000 && !this.konohamaru.knowNaruto) {
                this.konohamaru.knowNaruto = true;
                this.konohamaru.addKnowedRole(NarutoV2.class);
                EventUtils.registerRoleEvent(this.konohamaru);
            }
            final List<GamePlayer> gamePlayerList = Loc.getNearbyGamePlayers(this.konohamaru.getGamePlayer().getLastLocation(), 25);
            if (gamePlayerList.isEmpty())return;
            for (final GamePlayer gamePlayer : gamePlayerList) {
                if (gamePlayer.getRole() == null)continue;
                if (gamePlayer.getRole() instanceof NarutoV2) {
                    final double distance = gamePlayer.getLastLocation().distance(this.konohamaru.getGamePlayer().getLastLocation());
                    if (distance <= 10) {
                        this.point+=5;
                    }
                    if (distance <= 20) {
                        this.point+=5;
                    }
                    this.point++;
                    if (point < 1000)continue;
                    Bukkit.getScheduler().runTask(Main.getInstance(), () -> this.konohamaru.givePotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 60, 0, false, false), EffectWhen.NOW));
                }
            }
        }
    }
}