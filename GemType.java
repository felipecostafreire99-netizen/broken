package com.joias.plugin.gems;

import org.bukkit.Material;

/**
 * Representa cada uma das 10 joias do plugin, com sua habilidade
 * passiva (sempre ativa) e ativa (acionada com clique direito + espada).
 */
public enum GemType {

    RUBI(
            "rubi", "§cRubi", Material.REDSTONE,
            "§7Passiva: §fForça I permanente",
            "§7Ativa: §fRajada Ígnea §7- causa dano e incêndio no alvo",
            20
    ),
    TOPAZIO(
            "topazio", "§eTopázio", Material.RAW_GOLD,
            "§7Passiva: §fVelocidade I permanente",
            "§7Ativa: §fRaio §7- causa dano no inimigo",
            20
    ),
    ONIX(
            "onix", "§8Ônix", Material.COAL,
            "§7Passiva: §f25% de chance de ganhar Velocidade II ao ser atacado",
            "§7Ativa: §fPasso Sombrio §7- teleporta 8 blocos à frente",
            15
    ),
    AMETISTA(
            "ametista", "§dAmetista", Material.AMETHYST_SHARD,
            "§7Passiva: §f50% menos dano de queda",
            "§7Ativa: §fImpulso §7- lança você para frente",
            15
    ),
    ESMERALDA(
            "esmeralda", "§aEsmeralda", Material.EMERALD,
            "§7Passiva: §fRegeneração I fora de combate",
            "§7Ativa: §fCura §7- recupera 4 corações",
            25
    ),
    SAFIRA(
            "safira", "§bSafira", Material.LAPIS_LAZULI,
            "§7Passiva: §fRespiração aquática e velocidade na água",
            "§7Ativa: §fOnda §7- empurra inimigos ao redor",
            20
    ),
    GELO(
            "gelo", "§fGelo", Material.PRISMARINE_CRYSTALS,
            "§7Passiva: §f20% de chance de causar dano adicional ao ser atacado",
            "§7Ativa: §fEstilhaço §7- projétil que causa dano e Lentidão II",
            20
    ),
    CITRINO(
            "citrino", "§6Citrino", Material.GLOWSTONE_DUST,
            "§7Passiva: §fVelocidade I por 3s ao receber dano",
            "§7Ativa: §fRajada §7- empurra inimigos à frente",
            15
    ),
    OBSIDIANA(
            "obsidiana", "§5Obsidiana", Material.OBSIDIAN,
            "§7Passiva: §fEfeitos negativos duram 50% menos",
            "§7Ativa: §fToxina §7- aplica Veneno II no alvo",
            20
    ),
    DIAMANTE(
            "diamante", "§bDiamante", Material.DIAMOND,
            "§7Passiva: §fResistência I permanente",
            "§7Ativa: §fFortaleza §7- concede Resistência III por 5s",
            25
    );

    private final String id;
    private final String displayName;
    private final Material icon;
    private final String passiveDescription;
    private final String activeDescription;
    private final int cooldownSeconds;

    GemType(String id, String displayName, Material icon, String passiveDescription,
            String activeDescription, int cooldownSeconds) {
        this.id = id;
        this.displayName = displayName;
        this.icon = icon;
        this.passiveDescription = passiveDescription;
        this.activeDescription = activeDescription;
        this.cooldownSeconds = cooldownSeconds;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getIcon() {
        return icon;
    }

    public String getPassiveDescription() {
        return passiveDescription;
    }

    public String getActiveDescription() {
        return activeDescription;
    }

    public int getCooldownSeconds() {
        return cooldownSeconds;
    }

    public static GemType fromId(String id) {
        for (GemType type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return type;
            }
        }
        return null;
    }
}
