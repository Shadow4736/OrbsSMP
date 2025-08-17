package com.orbssmp;

import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;

public enum OrbType {
    FLAME("Flame", List.of(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 20*10, 0, true, false, false))),
    ASTRA("Astra", List.of(new PotionEffect(PotionEffectType.NIGHT_VISION, 20*15, 0, true, false, false))),
    LIFE("Life", List.of(new PotionEffect(PotionEffectType.REGENERATION, 20*5, 0, true, false, false))),
    SPEED("Speed", List.of(new PotionEffect(PotionEffectType.SPEED, 20*10, 1, true, false, false))),
    STRENGTH("Strength", List.of(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 20*5, 0, true, false, false))),
    WEALTH("Wealth", List.of(new PotionEffect(PotionEffectType.LUCK, 20*10, 0, true, false, false))),
    FROST("Frost", List.of(new PotionEffect(PotionEffectType.DOLPHINS_GRACE, 20*5, 0, true, false, false))),
    STORM("Storm", List.of(new PotionEffect(PotionEffectType.SPEED, 20*10, 0, true, false, false))),
    EARTH("Earth", List.of(new PotionEffect(PotionEffectType.DAMAGE_RESISTANCE, 20*5, 0, true, false, false))),
    SHADOW("Shadow", List.of(new PotionEffect(PotionEffectType.INVISIBILITY, 20*5, 0, true, false, false))),
    WIND("Wind", List.of(new PotionEffect(PotionEffectType.SLOW_FALLING, 20*10, 0, true, false, false))),
    VOID("Void", List.of(new PotionEffect(PotionEffectType.SLOW_FALLING, 20*10, 0, true, false, false)));

    private final String display;
    private final List<PotionEffect> passives;

    OrbType(String display, List<PotionEffect> passives) {
        this.display = display;
        this.passives = passives;
    }

    public String displayName() { return display; }
    public List<PotionEffect> passiveEffects() { return passives; }

    public static OrbType random() {
        OrbType[] vals = values();
        return vals[(int)(Math.random() * vals.length)];
    }
}
