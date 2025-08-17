# OrbsSMP (Full Features)
Paper 1.21.x plugin: 12 orbs, lives, 48h ban on break, repair item, trader item, admin commands, config + messages.

## Build
- Java 21 + Maven: `mvn package`
- JAR at `target/OrbsSMP-0.2.0.jar`

## Commands
- `/orb info` — show orb + energy
- `/orb use` — placeholder active
- `/orb repair` — consume repair item to restore energy
- `/orb trade` — consume trader item to reroll orb (cooldown)
- `/orb admin give <player> <ORB>` — set orb type
- `/orb admin addenergy <player> <amount>`
- `/orb admin setenergy <player> <amount>`
- `/orb admin reload` — reload config & messages

## Items (config.yml)
- `repair.item` default `NETHER_STAR`
- `trader.item` default `ENDER_EYE`
