# Sleds & Skates

Ice skates, curling and simple wooden sleds for winter worlds. For Minecraft **1.21.1** on **Fabric** and **NeoForge** (this branch). The `main` branch is the Minecraft 26.4 version.

![Skating on a frozen rink](docs/screenshots/skating.jpg)

## Features

### Ice Skates
Craft them from leather boots and 2 iron ingots (boots on top, an ingot under each side). Wear them in the boots slot.

- **On ice** (ice, packed ice, blue ice) you glide: less friction, faster top speed and a long coast when you let go. Sprinting gets you to about 9 blocks a second.
- **Off ice** the blades slow you down by 30%. Sneak to walk on the toe picks without the penalty.
- **Jump while gliding** to spin. It's just for show, with a ring of snowflakes.
- Skates lose 1 durability every 25 blocks of skating. Repair them with iron ingots. They take boot enchantments.

### Curling
![Curling](docs/screenshots/curling.jpg)

- **Curling Stone**: 3 polished granite and an iron nugget. Hold use to wind up (full power after one second), let go to slide it. It curls to the right as it slows, or to the left if you sneak as you let go. Dye the handle in a crafting grid; stones stack to 8.
- **Broom**: 2 sticks and wheat. Hold use within reach of a sliding stone to sweep in front of it, so it slides farther and curls less.
- **Curling House**: blue, white and red carpet, shapeless. It places as a 3x3 target on the ice. Stones knock each other around, and when a stone comes to rest in the house the thrower sees how far it is from the button. A comparator next to the house reads 15 for a stone on the button and less the farther out it is.

### Sleds
![Sledding](docs/screenshots/sledding.jpg)

- Every wood has a sled (11 on 1.21.1: oak, spruce, birch, jungle, acacia, dark oak, mangrove, cherry, bamboo, crimson, warped): 3 planks over 2 sticks. Add a chest for a Chest Sled.
- Sleds ride like boats but on snow and ice. They pick up speed going downhill, keep it over small drops and reach about 16 blocks a second on ice and 12 on snow. Anywhere else they drag.
- A second seat fits a pet or a baby mob. Sleds don't sink into powder snow.

![Every sled](docs/screenshots/sled-lineup.jpg)

### Advancements
Triple Spin (three spins in one glide), On the Button (rest a stone within 0.2 blocks of the center of a house), Downhill From Here (sled 100 blocks downhill without stopping).

## For pack makers
- Sled-friendly ground is the block tag `sledsandskates:sled_snow` (snow, snow blocks, powder snow by default).
- Item tags: `sledsandskates:sleds`, `sledsandskates:chest_sleds`, `sledsandskates:repairs_ice_skates`.
- Sleds are in `minecraft:powder_snow_walkable_mobs`.

## Requirements
- Minecraft 1.21.1, Java 21
- Fabric Loader 0.16.9+ with Fabric API, or NeoForge 21.1+
- Install on both the server and the client.

## Building
```
./gradlew build
```
Gradle needs Java 25 to run (the mod itself compiles for Java 21). Jars land in `fabric/build/libs` and `neoforge/build/libs`. The scripts in `tools/` write the 26.4 data format; on this branch the JSON was converted by hand, so don't rerun `tools/make_data.py` here.

## License
MIT. Made by MohgWorks.
