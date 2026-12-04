package fr.nicknqck.roles.ds.demons.lune;

import fr.nicknqck.GameListener;
import fr.nicknqck.GameState;
import fr.nicknqck.Main;
import fr.nicknqck.enums.Roles;
import fr.nicknqck.enums.TeamList;
import fr.nicknqck.enums.DemonType;
import fr.nicknqck.roles.ds.builders.DemonsRoles;
import fr.nicknqck.roles.desc.AllDesc;
import fr.nicknqck.utils.ArrowTargetUtils;
import fr.nicknqck.utils.StringUtils;
import fr.nicknqck.utils.itembuilder.ItemBuilder;
import fr.nicknqck.utils.Loc;
import fr.nicknqck.utils.betteritem.BetterItem;
import fr.nicknqck.utils.powers.LocPlayer;
import lombok.NonNull;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Nakime extends DemonsRoles {

	public Nakime(UUID player) {
		super(player);
	}

	@Override
	public void RoleGiven(GameState gameState) {
		if (!gameState.pregenNakime) {
			ConsoleCommandSender console = Bukkit.getServer().getConsoleSender();
			Bukkit.dispatchCommand(console, "nakime qF9JbNzW5R3s2ePk8mZr0HaS");
			if (Bukkit.getWorld("nakime") != null) {
				Main.getInstance().getWorldManager().setNakimeWorld(Bukkit.getWorld("nakime"));
			}
		}
	}
	@Nonnull
    @Override
	public TextComponent getComponent() {
		return new TextComponent("");
	}
	@Override
	public @NonNull DemonType getRank() {
		return DemonType.SUPERIEUR;
	}

	@Override
	public @NonNull Roles getRoles() {
		return Roles.Nakime;
	}
	@Override
	public String[] Desc() {
		Bukkit.getScheduler().scheduleSyncDelayedTask(Main.getPlugin(Main.class), () -> KnowRole(owner, Roles.Muzan, 20), 20);
		return AllDesc.Nakime;
	}
	private int cooldown =0;
	private int cd = 0;
	@Override
	public void resetCooldown() {
		cooldown = 0;
		cd = 0;
	}
	@Override
	public ItemStack[] getItems() {
		return new ItemStack[] {
				BetterItem.of(new ItemBuilder(Material.MAGMA_CREAM).setName("§cCage").addEnchant(Enchantment.ARROW_DAMAGE, 1).hideAllAttributes().setLore("§7"+StringID).toItemStack(), event -> {
					if (owner.getWorld().getName().equalsIgnoreCase("nakime")) {
						if (cd <= 0) {
							for (Player p : Bukkit.getOnlinePlayers()) {
								if (p.getWorld().getName().equalsIgnoreCase("nakime")) {
									if (!gameState.hasRoleNull(p.getUniqueId())) {
										if (gameState.getGamePlayer().get(p.getUniqueId()).getRole().getRoles() != Roles.Nakime) {
											LocPlayer loc = new LocPlayer(Main.getInstance().getWorldManager().getNakimeWorld());
											p.teleport(loc.getRandomPositionRespawn());
											p.sendMessage("§7Vous avez été téléporté de manière aléatoire par§c Nakime");
										}
									}
								}
							}
							cd = 60;
						}else {
							sendCooldown(owner, cd);
							return true;
						}
					}else if (owner.getWorld().equals(Main.getInstance().getWorldManager().getGameWorld())) {
						if (cooldown <= 0) {
							EnterinNakime();
                        }else {
							sendCooldown(owner, cooldown);
                        }
                        return true;
                    }
					return true;
				}).setDroppable(false).setDespawnable(false).setMovableOther(false).getItemStack()
		};
	}
	@Override
	public void onDSCommandSend(String[] args, GameState gameState) {
		if (args[0].equalsIgnoreCase("return")) {
			if (owner.getWorld().getName().equalsIgnoreCase("nakime")) {
				ejectPlayerinCage();
				owner.sendMessage("Tous les joueurs étant dans votre cage ont été éparpillés sur la map");
			}else {
				owner.sendMessage("§7Il faut être dans la§l cage de§c§l Nakime§7 pour faire cette commande !");
			}
		}
	}
	public void EnterinNakime() {
		cooldown =60*10;
		owner.sendMessage("§7Entrée dans la cage !");
		LocPlayer loc = new LocPlayer(Main.getInstance().getWorldManager().getNakimeWorld());
		for (Player p : Loc.getNearbyPlayersExcept(owner, 20)) {
			owner.sendMessage("§7§l"+p.getName()+"§7 est entré(e) dans votre§c cage§7 !");
			inCage.add(p);
			p.teleport(loc.getRandomPositionStart());
		}
		for (Player p : Loc.getNearbyPlayers(owner, 20)) {
			if (p != owner)return;
			if (Loc.getNearbyPlayers(owner, 20).size() == 1) {
				owner.sendMessage("§7Vous rejoignez votre§c cage de Nakime");
				inCage.add(owner);
				owner.teleport(loc.getRandomPositionStart());
			}
		}
		setResi(20);
		setNoFall(true);
	}
	@Override
	public void OnAPlayerDie(Player player, GameState gameState, Entity killer) {
		super.OnAPlayerDie(player, gameState, killer);
	}
	@Override
	public void GiveItems() {
		owner.getInventory().addItem(getItems());
	}
	List<Player> inCage = new ArrayList<>();
	World actualworld;
	@Override
	public void Update(GameState gameState) {
		actualworld = owner.getWorld();
		if (actualworld.getName().equalsIgnoreCase("nakime")) {
			OLDgivePotionEffet(owner, PotionEffectType.INCREASE_DAMAGE, 60, 1, true);
			OLDgivePotionEffet(owner, PotionEffectType.DAMAGE_RESISTANCE, 60, 1, true);
			for (Player p : Bukkit.getOnlinePlayers()) {
				if (p.getLocation().getY() <= 122) {
					if (p.getWorld().equals(Bukkit.getWorld("nakime"))) {
						LocPlayer locPlayer = new LocPlayer(Main.getInstance().getWorldManager().getNakimeWorld());
						p.teleport(locPlayer.getRandomPositionRespawn());
						p.sendMessage("§7Vous avez été téléporté aléatoirement");
						if (!gameState.hasRoleNull(p.getUniqueId())) {
							gameState.getGamePlayer().get(p.getUniqueId()).getRole().setInvincible(true);
							Bukkit.getScheduler().scheduleSyncDelayedTask(Main.getPlugin(Main.class), () -> gameState.getGamePlayer().get(p.getUniqueId()).getRole().setInvincible(false), 40);
						}
					}
				}
			}
		}else if (actualworld.equals(Main.getInstance().getWorldManager().getGameWorld())) {
			OLDgivePotionEffet(owner, PotionEffectType.WEAKNESS, 60, 1, true);
		}
		if (cooldown == 0) {
			cooldown-=1;
			owner.sendMessage("§cCage§7 est maintenant utilisable !");
		}
		if (cooldown > 0) {
			cooldown-=1;
			if (cooldown >= 60*8) {
				int newcooldown = cooldown-60*8;
				if (Loc.getNearestPlayerforNakime(owner, 150, gameState) != null) {
					sendCustomActionBar(owner, "§bTemps restant dans la cage: "+ StringUtils.secondsTowardsBeautiful(newcooldown)+"§a Slayer§b le plus proche: "+ArrowTargetUtils.calculateArrow(owner, Loc.getNearestPlayerforNakime(owner, 150, gameState).getLocation()));
				}else{
					sendCustomActionBar(owner, "§bTemps restant dans la cage: "+StringUtils.secondsTowardsBeautiful(newcooldown));
				}
			}
			if (cooldown == 60*8) {
				ejectPlayerinCage();
			}
		}
		if (cd > 0) {
			cd--;
		}
		if (cd == 0) {
			cd--;
			owner.sendMessage("§c§lTéléportation§c est à nouveau utilisable !");
		}
		super.Update(gameState);
	}
	public void ejectPlayerinCage() {
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (p.getWorld().getName().equalsIgnoreCase("nakime")) {
				GameListener.RandomTp(p, Main.getInstance().getWorldManager().getGameWorld());
				if (p.equals(owner)) continue;
				p.sendMessage("§7Vous avez été éjecté de la§c cage de Nakime");
				owner.sendMessage(p.getName()+"§7 est sorti(e) de votre cage");
			}
		}
		setResi(0);
		setNoFall(false);
		cooldown = 60*8;
	}
	@Override
	public @NonNull TeamList getOriginTeam() {
		return TeamList.Demon;
	}
	@Override
	public void PlayerKilled(Player killer, Player victim, GameState gameState) {
		if (victim == owner) {
			ejectPlayerinCage();
		}
		super.PlayerKilled(killer, victim, gameState);
	}

	@Override
	public String getName() {
		return "Nakime";
	}
}