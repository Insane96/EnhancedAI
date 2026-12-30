# Upcoming
* Mobs can now block with Insane's Survival Overhaul Flint Shield, like with the Wooden one
  * Only applies to new configs

# 4.3.11.0
* Ghasts
  * Ghasts can now find players up to 32 blocks above or below them (vanilla is 4 blocks)
    * The `enhancedai:ghast/change_targeting` entity type tag can be used to change the affected ghasts
  * Ghasts now target who attacks them
  * Fixed Ghasts' fireballs missing targets above or below them

# 4.3.10.1
* Fixed Guardians sometimes never releasing their laser after a hit and hitting continuously, mostly when mobs are set to target instantly

# 4.3.10.0
* Phantoms
  * Phantoms now fly through blocks like Vexes, and can target and keep attacking players they can't see (e.g. under a roof)
    * The `enhancedai:phantom/phasing` entity type tag can be used to change the affected phantoms
    * Phantoms carrying an entity don't fly through blocks, so the carried entity doesn't suffocate
  * Grabbing Phantoms are now disabled by default
* Drowned
  * Fixed players dying while grabbed by a Drowned sometimes appearing on that Drowned's back after respawning (client side only)
    * Drowned no longer grab targets that are already riding a mob

# 4.3.9.1
* Fixed a server crash when a dying Creeper's chunk unloaded before its death animation ended

# 4.3.9.0
Requires InsaneLib 2.5.10.0
* Angry Creepers now drop 4x loot

# 4.3.8.0
* Drowned now wet the entities they hit, in melee and with Tridents. Being wet does nothing on its own, but other mods can use it (e.g. in Insane's Survival Overhaul it puts out fire)
  * The `enhancedai:mobs/wetting_attacks` entity type tag can be used to change the mobs

# 4.3.7.1
* Leaders' loot is now dropped with the mob's other drops, so other mods can change or collect it (e.g. Rune Enchanting's Telekinesis)

# 4.3.7.0
* Pathfinding
  * Mobs no longer try to walk through Pointed Dripstone and get stuck in it; they can still jump on top of it
  * Mobs now walk freely over rails only when they have a target; otherwise they avoid them like in vanilla
* Mobs now lose their target when it moves out of their reduced sight range (e.g. invisible or sneaking players), like they already did when they targeted it after being hit

# 4.3.6.1
* Fixed entities grabbed by Phantoms not being able to hit them to get released

# 4.3.6.0
* Villagers and Wandering Traders no longer break vehicles
* Increased default Slime Jump Delay
* Thanks to Spagles for the following fixes
  * Animals fleeing from players no longer get distracted by food, breeding or wandering around
  * Miners now stop mining if the block they're breaking turns into another block
  * Mobs no longer keep trying to run away from creepers and TNT that have already exploded
  * Fisher, Web Thrower mobs and Witches no longer throw broken projectiles when the target is right above or below them
  * Mobs that pick up and throw other mobs now aim at the current target when already carrying a mob
  * Mobs that drown their targets (not only Drowned) now prevent players from dismounting; spectators can now always dismount
  * Mobs excluded from the mod's AI changes (blacklisted spawn types or tagged as unaffected) no longer get custom targeting, door opening or slime jump delay changes, and Witches no longer use Slow Falling when falling
  * Faster lava swimming for Magma Cubes now only applies to the entities in its tag
  * Breaking blocks no longer looks for nearby mobs to anger when the block isn't in the break anger list (performance)

# 4.3.5.1
* Explosion Overhaul integration fixed (name changed to Explosion Tweaks)

# 4.3.5.0
* Now only 30% of the mobs Lunge at the target
* MPR Integration
  * Zombies now have a 5% chance to spawn as miners outside during full moons

# 4.3.4.0
* Phantoms now look for players within their follow range horizontally (vanilla is 16 blocks), so they no longer keep circling without attacking when the player is far from them
* Grabbed entities from Phantoms' can now be configured to hang from below or sit on top like on any other mob
* Fixed Angry and Breaching creepers integration not working: it now hooks into Explosion Overhaul (Angry creepers deal more knockback and break more blocks, breaching creepers break more blocks)

# 4.3.3.1
* Doubled Lunge horizontal strength due to ground resistance applying on the lunge

# 4.3.3.0
* Added Stay Near Dismount: tamed horses, donkeys, mules and llamas no longer wander farther than 10 blocks (configurable with `range`) from where the player dismounted them
  * If they end up out of range (e.g. pushed away) they walk back. Mounting them again removes the limit. While leashed the vanilla leash behaviour applies and the anchor point becomes where they get unleashed
  * Added `enhancedai:animal/stay_near_dismount` entity type tag
* MPR Integration
  * Mobs in water no longer count as being in an Overworld cave (`enhancedai:in_overworld_cave` condition preset). Guardians, Elder Guardians and other aquatic mobs no longer get the deepness max health and X-Ray follow range bonuses, and zombies spawning in water no longer have the depth-based chance to become miners

# 4.3.2.0-beta
* Added Lunge at Target: melee mobs lunge at their target when 3 to 5 blocks away
  * Before lunging, mobs stand still for 8 ticks kicking up running particles, then jump to land right in front of the target. If the target is in reach on landing, they attack immediately
  * 8/5/4 seconds cooldown (Easy/Normal/Hard) after landing. Mobs only lunge on land, while attacking in melee (e.g. skeletons only with a sword) and when the target is in sight and not more than 1.5 blocks higher or lower
  * Added `enhancedai:mobs/can_lunge` entity type tag
* Added Grabbing Phantoms: phantoms grab the entities they hit and carry them in the air until the grabbed entity hits them (also with projectiles)
  * Grabbed entities hang below the phantom, can't dismount and take no damage from the phantom while carried
  * Phantoms give 10 seconds of Slow Falling on hit and when they release the grabbed entity
  * Added `enhancedai:phantom/grab_targets` entity type tag
* Skeleton and Zombie Horses are no longer hostile towards players
  * Existing configs are not updated. To apply the change, remove the `#enhancedai:config/hostile_horses` entry from `config/enhancedai/Mobs/Custom targeting/custom_hostile.json` or delete the file to regenerate it
* Mobs with Fire Resistance no longer panic when on fire

# 4.3.1.0
* Added Bee Hive Navigation: bees are less prone to wander away from their hive and get lost
  * Wandering bees head back towards their hive when farther than 12 blocks from it (vanilla is 22), configurable with `wanderHomeDistance`
  * Bees forget about their hive when farther than 48 blocks from it (vanilla is 32), configurable with `hiveForgetDistance`. They also forget about it if its chunk is not loaded, instead of force loading it
* Angry Creepers now have 50% knockback resistance
* Villagers and Wandering Traders no longer get the Follow Range Override
  * Villagers have a vanilla follow range of 48 and the override could lower it, preventing them from reaching beds and workstations and making breeding fail
  * Existing villagers keep their overridden value. To restore it, run `/attribute <villager> minecraft:generic.follow_range base set 48` or `/execute as @e[type=minecraft:villager] run attribute @s minecraft:generic.follow_range base set 48` for all the loaded villagers

# 4.3.0.0
* Added Villager Golem Repair: armorers, toolsmiths and weaponsmiths walk to iron golems below 75% health within 16 blocks and repair them for 25 health, with a 2 seconds cooldown
  * Villagers repair only while working, idling or meeting, so never at night, during panic or raids, and only when no enemy is within 10 blocks of them or of the golem
  * Iron golems below 50% health that aren't fighting walk to the closest villager able to repair them within 24 blocks and wait there until they're above 75% health
  * Added `enhancedai:can_repair_golems` villager profession tag, `enhancedai:villager/can_repair_golems` and `enhancedai:villager/repairable_golems` entity type tags
* Added Villager Eat to Heal: villagers below 75% health eat food from their inventory to heal when they're not in danger
  * Healing is based on the food's nutrition, with a 30 seconds cooldown between meals
  * Added `enhancedai:villager/eats_to_heal` entity type tag and `enhancedai:villager/healing_food` item tag (defaults to bread, carrot, potato and beetroot)
* Climbing
  * Mobs now walk to a nearby ladder or similar block when the target is higher up and can't be reached.
  * Fixed mobs with a melee attack not actively climbing ladders and similar blocks. They can now also attack while climbing
  * Mobs now climb at about the same speed as players
  * Mobs now stay centered on the block while climbing, so they no longer get stuck under blocks next to the ladder
  * The climbing sound now plays like the player's one (same volume and pitch, based on the distance climbed instead of time)
* Miner
  * Fixed mobs not being able to break blocks while climbing (e.g. a trapdoor closed above a ladder)
  * Mobs no longer break ladders and similar blocks while climbing them
* Fixed `Blacklisted spawn types` config option having no effect

# 4.2.7.2
* Reduced leader banner drop chance to 25% (was guaranteed). It now requires the leader to be killed by a player

# 4.2.7.1
* MPR Data Pack: zombies now spawn with Insane's Survival Overhaul Copper equipment, if installed, instead of the vanilla one
* Fixed Animals Panic not making nearby animals panic

# 4.2.7.0
* Doubled shielding chance since they now block only from the front
* Miner Mobs: added `offhand` config option (default `true`). If disabled, miners use the item in the main hand to mine instead of the off-hand one
  * The Stone Pickaxe from `equipStonePick` is now given in the hand used to mine

# 4.2.6.0
* Requires InsaneLib 2.5.0.0-alpha
* The config is now a SERVER config (`enhancedai/server.toml`) instead of COMMON, so it's decided by the server and synced to clients, and can be overridden per world in `saves/<world>/serverconfig/`
  * **All the features' settings in `enhancedai/common.toml` are reset to the default**, copy your changes to `enhancedai/server.toml`
  * Only the MPR data pack feature stays in `enhancedai/common.toml`, as data packs are loaded before the SERVER config
  * Changes to the config while the server is running are now reloaded and synced to connected clients
* Miner Mobs Tool Requirement values renamed: `NONE` -> `NO_TOOL`, `CORRECT_TOOL_FOR_REQUIRED` -> `HARVEST`, `CORRECT_TOOL_FOR_ANY_BLOCK` -> `MATCHING_TOOL`
  * Old names still work for already spawned mobs and data keys (e.g. MPR), but in the config they're reset to the default (`HARVEST`)
* Fixed `MATCHING_TOOL` making blocks without a correct tool (e.g. glass, wool) unmineable. They can now be mined with any tool
  * Added `enhancedai:miner/has_correct_tool` block tag, blocks that require the matching tool (defaults to `minecraft:mineable/*`)
* Miners with `MATCHING_TOOL` and no tool no longer try to mine

# 4.2.5.0
## Gameplay
* Snow Golem Healed by Snowballs -> Healed by Snowballs (no longer limited to Snow Golems)
* Shielding
  * The chance to block now works like vanilla shields: only damage coming from the front can be blocked, but projectiles and explosions can be blocked too (piercing arrows can't)
  * Fixed Shielding replacing the off-hand item (e.g. miners losing their pickaxe)
  * Fixed hurt shields not applying wielder things (e.g. enchantments)
* Skeletons
  * Fixed skeletons randomly strolling away while shooting. Skeleton shooting goal now has the same priority as vanilla, so skeletons stop shooting when fleeing the sun or wolves
  * Fixed skeletons not being able to shoot with modded bows
* Targeting fixes
  * Fixed Better Hurt By Target ignoring other target goals priority (e.g. lower priority target goals could override the revenge target, wolves left their owner's target when hurt)
    * Creepers and endermen now actually switch target when hurt
  * Fixed Better Hurt By Target making mobs switch to an attacker up to 5 seconds after being hit, even if the hit was ignored (e.g. the current target was closer)
  * Fixed 'Prevent infighting' working the other way around (with config set to 0.9, only 10% would not fight back)
  * Fixed all the animals losing the HurtByTargetGoal
  * Fixed Better Nearby Targeting losing vanilla target goals custom logic, now Polar Bears, Witches, Foxes and Bees have their own target goals and custom target goals from other mods are no longer replaced
    * Polar bears attacked players even without cubs nearby
    * Witches no longer alternated between healing raiders and attacking players
    * Foxes attacked any entity that hurt something, instead of only who hurt their trusted players
    * Bees kept targeting after stinging
  * Fixed mobs possibly forgetting a new target too early if they lost the previous one while not sensing it
* Teleport to Target fixes
  * Fixed mobs never teleporting unless the destination was inside a block
  * Fixed mobs possibly teleporting the other mob inside walls
  * Fixed the chance being re-applied every time the mob is reloaded
  * Fixed the mob and the target mob not showing back if the goal stopped
  * Fixed mobs left floating if unloaded while hidden
  * Fixed the goal possibly stopping while hidden, without teleporting
* Riding fixes
  * Fixed the chance to ride mobs being re-rolled every time the mob is reloaded (over time most mobs would become riders)
  * Fixed mobs changing the mob to ride while going to ride one
* Fixed Pick Up and Throw chance being re-applied every time the mob is reloaded
* Actual Blindness fixes
  * Fixed possible crash when visibility is checked without a looking entity (e.g. Ender Dragon when an End Crystal is destroyed)
  * Fixed blindness range multiplier being applied twice (with default config the follow range was multiplied by 0.0225 instead of 0.15)
  * Fixed mobs not losing the follow range penalty when blindness expires
* Leaders fixes
  * Fixed reinforcements chance scaling with the damage after armor and enchantments instead of before (leaders spawned far less reinforcements)
  * Fixed 'Charge per spawn' being inverted (increasing instead of decreasing)
  * Fixed 'Charge per spawn' being applied only once
* Warden fixes
  * Fixed Darkness Range also slowing down the anger update rate (anger decreased 2.5x slower with default config)
  * Fixed crash with wardens already present when the feature is enabled
  * Fixed wardens already present when the feature is enabled never using the sonic boom
* Witch fixes
  * Fixed Witches throwing bad potions at players only (e.g. they would buff Iron Golems)
  * Dark Art is now performed only once per witch, even if interrupted (previously an interrupted ritual was never performed again, but a reloaded witch could perform it again)
  * Fixed witches keeping the villager spawn egg in hand if the Dark Art was interrupted
  * Fixed possible leftovers Dark Art tags or invulnerable villagers
  * Fixed Dark Art particles not showing
* Drowned fixes
  * Fixed not being able to dismount dead drowneds
  * Fixed (again) not dismounting drowneds on Goal stop
  * Fixed drowneds dealing no damage forever if unloaded while drowning a target
  * Fixed Sun Resistant time possibly going negative while in water
* Fisher Mobs fixes
  * Fixed fisher mobs reeling in twice as fast as configured
  * Fixed fisher mobs not stopping when starting the goal in fishing range
* Item Disruption fixes
  * Fixed removing the first item found in the inventory instead of the selected slot
  * Fixed not stopping the player from using the disrupted item
* Fixed Patrol making mobs stuck forever (not attacking or moving) if the patrol position was unreachable or too far away
* Fixed Parkour and Spider Destuck considering mobs stuck after 1 second instead of 2. Creepers breaching now also wait 2 seconds (was 1.5)
* Fixed Teleport Anti-Cheese teleporting the target even when the mob was already in melee range
* Fixed Vehicle Anti-Cheese preventing mobs from dismounting vehicles
* Fixed forced explosion creepers stopping swelling if the target was lost
* Fixed breaching creepers barely working with Mobs > Targeting disabled, as they forgot the target 3 seconds after losing sight of it (now 15 seconds)
* Fixed Angry Creepers data getting re-applied every creeper load
* Fixed Creeper Launch timing having no randomness
* Fixed pearler mobs losing the PearlUseGoal when reloaded
* Fixed non-miner mobs getting pickaxe on reload
* Fixed dupe with mobs hooking other mobs inventory
* Fixed mobs that can bite biting each other endlessly
* Fixed animals scared of players not fleeing on first spawn
* Fixed Slime Size spawning size 1 slimes twice as often
* Fixed min monster despawn distance being applied to all mobs categories and not monsters only
* Fixed beta strafe left/right consistency
* Other fixes I might have forgotten to write

## Technical (config, data, data packs and modpacks)
* Healed by Snowballs moved to the Mobs module, the feature config will be reset
  * Fixed `enhancedai:snow_golem/healed_by_snowballs` (now `enhancedai:mobs/healed_by_snowballs`) not checked (was hardcoded to snow golems)
* Vehicle Anti-Cheese feature name fixed in config, the feature config will be reset
* Moved 'Player Only' and 'Target Chance' from Better Hurt By Target to Better Nearby Targeting config, as they only affect nearby targeting. These config options will be reset
* Mobs in `enhancedai:mobs/targeting/allow_target_switch` now have the Hurt By Target goal at the highest priority
* Fixed MPR `enhancedai:data` condition never matching enums and lists with `string_value`
  * Invalid `string_value` now throws an error when loading the data pack
* Mobs blacklisted from Spawning (or without the feature data) now behave like vanilla
  * Fixed crash with wardens without the Darkness Range data and wardens without the Sonic Boom Range data never using the sonic boom
  * Fixed Thirsty Witches without data always drinking speed potions and never healing
  * Fixed shulkers without data bullets not applying levitation
  * Fixed Snow Golems Damaging Snowballs ignoring the Spawning blacklist
* Fixed Warden Listen Range using the config value instead of the Warden's Data
* Fixed Leaders 'Charge per spawn' read from the config and not the Mob's Data
* Fixed ghasts possibly shooting fireballs endlessly if the fireballs shot data is lowered while shooting
* Fixed mobs that can climb walls no longer being able to climb ladders
* `enhancedai:bite` is now in the `enhancedai:doesnt_trigger_bite` damage type tag
* Fixed animals scared of players ignoring flee distance changes
* Melee Attacking fixes
  * Fixed mobs outside the `enhancedai:mobs/melee_attacking` entity type tag still using the attack speed based off attribute
  * Fixed mobs with 0 attack speed never attacking anymore
  * Fixed melee attack speed multiplier being possible set to 0 in config
* Fixed Slimes outside the `enhancedai:slime/jump_rate` entity type tag jumping with no delay
* Fixed possible crash with apprentice witches if both good and bad potion lists are empty
* Potion lists now log a clearer warning when a potion has duration or amplifier (e.g. `minecraft:healing,600,0`), as potions don't accept them
* Fixed pillagers never moving towards the target with a shooting cooldown of 0
* Fixed miner mobs block entity drops (e.g. containers contents) when tile entities are not blacklisted
* Fixed Panic on Fire not removing the goal when disabled
* Silverfish 'Ticks after hurt to wake up friends' min is now 1, as 0 disabled waking up friends
* Enhanced performance of Teleport to Target, Pick Up and Throw and Riding by adding the Goal only to the mobs that can use it
* Mob data and goals are no longer applied client side, as they're only used by the server
* The vanilla `/debugpath` command is now registered only in the development environment

# 4.2.4.0
* Fixed 'Blow up on death' not working correctly
  * Issue #250
* MPR Data Pack
  * Chance to equip mobs with armor (both the chance to attempt a full set and the chance per armor piece) now scales with depth, up to +20% at the bottom of the world, instead of a flat bonus below light level 12
  * Full moon bonus to that same chance raised from +10% to +20%, to match the new depth bonus cap
  * Same depth scaling (up to +20%) and full moon bonus (+20%) now also apply to the chance of equipment (weapons, tools, armor) getting enchanted
  * Iron and Diamond armor are now more likely to be picked over weaker materials when underground or during a full moon
* Enderman can no longer teleport targets farther than their follow range
* Fixed fisher mobs no longer attacking and ignoring line of sight
* Fixed Better Drowning Swimming Up not swimming up

# 4.2.3.0
* Pathfinding
  * Mobs can now freely pathfind over rails even when not already walking on one (by default, only mobs already standing on a rail can walk over other rails)
* Miner mobs can now use both main and off-hand to mine (requires changing the `offhand` data key, defaults to true)
* Fixed Pearler AI not applied if not equipping pearls
* Fixed Fisher AI stopping if losing line of sight of the target

# 4.2.2.5
* Lists now work with `enhancedai:change_data` property (still need to use `string_value`)

# 4.2.2.4
* Fixed enums not working with `enhancedai:change_data` property for MPR (need to use `string_value`)

# 4.2.2.3
* Sprinting mobs now sprint closer to the player (16 -> 10 blocks)
  * Also creepers can now sprint
* Hopefully fixed disabling 'Fix Walking Over Open Trapdoors' not working

# 4.2.2.2
* MPR Data Pack Integration with ISOs Daggers
* Tentative fix for animals getting stuck no longer moving (but still attacking)
  * This hopefully also fixes the issue with modded mobs ... even tho they shouldn't be affected

# 4.2.2.1
* Fixed config options descriptions mentioning outdated tags

# 4.2.2.0
* Added 'Patrol'
  * Iron Golems will now return close to their spawn point when getting too far away
* Added 'Better Leap at Target Goal'
  * Increases the jump distance when the mob's faster
* MPR Data Pack
  * Wolves no longer have reduced attack speed and increased attack damage
* Animals no longer use the Panic on Fire feature

# 4.2.1.3
* Fixed compatibility with latest MPR

# 4.2.1.2
* Removed all the LOW priority on events
  * Other mods can just bump up event priority
* Llamas, Pandas and Polar Bears no longer break vehicles
* Fixed compatibility with latest MPR

# 4.2.1.1
* Fixed some events having LOWEST priority, making MPR condition fail on reading the data keys
* Updated MPR to latest version

# 4.2.1.0
* Leaders
  * Leaders now spawn with a banner on their head
  * Lowered chance
* Now only 50% of mobs can be alerted when hurting a mob
* Hopefully fixed getting stuck on drowned's back when dying on them

# 4.2.0.2
* Fixed Spider slowdown not working
* Falling shockwave is now disabled by default
* Fixed Not Tempted Animals not using the new EAIData system

# 4.2.0.1
* Fixed Wolves and Cats still attacking animals when tamed
* Crash fix with Biting Mobs and Falling Shockwave

# 4.2.0.0
* Added back Biting Mobs
  * I totally forgot about this feature
* Added back Falling Shockwave
  * I totally forgot about this feature
* MPR Data Pack
  * Slowed down spiders
* Fixed Random Stroll not making use of the entity type tag
* Reverted back 'Fixed mobs pathing getting stuck sometimes if the path was the same as before'
  * Was making mobs getting stuck while normally walking
* Fixed some missing mobs to use some features 
  * Bogged couldn't attack villagers
  * Witches didn't count zombie villagers, zombified piglins, bogged and wither skeletons as allied
  * Zombie villagers couldn't be leaders
  * Bogged couldn't use better nearby targeting

# 4.1.2.0
* Targeting
  * Mobs now have 50% chance to forget the target if they can't sense it (sight, xray or glowing) after 15s
* Leader mobs
  * Reinforcements now spawn even if non-entities damage them
  * Added loot table enhancedai:leader_mob that will drop on leaders death. Empty by default
  * Lowered armor
* Fixed mobs pathing getting stuck sometimes if the path was the same as before

# 4.1.1.2
* Lowered xray range
* Fixed crash with latest InsaneLib

# 4.1.1.1
* MPR Data Pack
  * Zombies now have more chance to spawn as miners only in caves

# 4.1.1.0
* Added Enderman module
  * Added Look Anger Cone
    * Makes it easier to anger endermen by looking at them
* Fixed wrong quartz tag for Break anger

# 4.1.0.2
* MPR Data Pack
  * Mobs that spawn in caves now have increased max health and xray follow range (up to +100% at bedrock level)
  * Mobs that spawn outside (when not in full moon) will have lower follow range, xray follow range and movement speed
* Decreased default xray follow range
* Fixed fishing hook not rendering correctly

# 4.1.0.1
* Lowered max follow range override and increased min xray range
* Added Shields+'s copper shield to chances to block
* Skeletons can no longer sprint
* With MPR data pack, zombies and skeletons have less chance to spawn with equipment and to be enchanted
* Fixed wolves having twice as much health

# 4.1.0.0
The mod is no longer server side only
* Added back Fisher Mobs and Web Throwers
* Added back Angry Creepers sound effects
* Added back Custom Targeting
  * Skeleton and Zombie horses are now hostile towards the player
* Skeleton horses can no longer be neutral and scared by players (from Animals scared attack feature), but have been added to Custom Targeting

# 4.0.1.0-beta
* Updated MPR Integration data pack, porting stuff from Insane Survival Overhaul
  * Bees are smaller, Vexes are bigger, Phantoms, Sea Creatures, Skeletons and Zombies are randomly scaled
  * Drowned deal 50% less damage with tridents
  * Vexes have much less health
  * Vindicators have less attack damage
  * Skeletons and Zombies have a better chance to spawn with armor and weapons
  * Small animals have less attack damage
  * Zombies have a higher chance to spawn as miner the deeper they spawn
* Zombified piglin can now mine
* Reduced leader mobs spawn chance
* Increased follow range override (32\~48 -> 32\~64)
* Fixed shulker armor crashing the game

# 4.0.0.4-beta
* Jump in place now mobs jump only if the target is at least the height of the mob higher (e.g. zombies will jump if the target is at least 1.95 blocks higher)
* Fixed mobs spawned by leaders attacking creative players
* Fixed more crashes with Miner Mobs missing attributes
  * I hate you Mojank

# 4.0.0.3-beta
* Moved Push Resistance feature to InsaneLib

# 4.0.0.2-beta
* Removed Biting mobs and Falling Shockwave features since they require client-sided mod

# 4.0.0.1-beta
* Enabled Bogged, Breeze and Armadillo to use some features
* Fixed crash with Miner mobs not having the block break speed attribute
* Fixed zombie villagers not affected by some features

## 4.0.0.0-beta
Ported to 1.21.1

* Jump in place now makes mobs jump only if the target is at least one block higher
* Updated MPR data pack with smaller spiders and disabled baby zombies