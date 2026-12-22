package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import kotlin.random.Random
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.hit.modifier.NoopPlayerHitModifier
import org.rsmod.api.player.hit.queueHit
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.constructionLvl
import org.rsmod.api.player.stat.hitpoints
import org.rsmod.api.player.vars.VarPlayerIntMapSetter
import org.rsmod.api.script.onOpHeld1
import org.rsmod.api.script.onOpHeld3
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLoc3
import org.rsmod.api.script.onOpLoc4
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onOpNpc4
import org.rsmod.api.script.onOpNpc5
import org.rsmod.content.skills.construction.MahoganyHomes.BROKEN
import org.rsmod.content.skills.construction.MahoganyHomes.BUILT
import org.rsmod.content.skills.construction.MahoganyHomes.CLIENTS
import org.rsmod.content.skills.construction.MahoganyHomes.Client
import org.rsmod.content.skills.construction.MahoganyHomes.EDITABLE
import org.rsmod.content.skills.construction.MahoganyHomes.EMPTY
import org.rsmod.content.skills.construction.MahoganyHomes.FIXED
import org.rsmod.content.skills.construction.MahoganyHomes.Kind
import org.rsmod.content.skills.construction.MahoganyHomes.Tier
import org.rsmod.game.entity.Npc
import org.rsmod.game.hit.HitType
import org.rsmod.game.loc.BoundLocInfo
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Mahogany Homes: the contractors who hand out contracts and run the reward shop, the clients
 * whose homes need work, the furniture hotspots in those homes, Ross's locked door and the shop's
 * supply crates and saw.
 * https://oldschool.runescape.wiki/w/Mahogany_Homes
 */
class MahoganyHomesScript @Inject constructor() : PluginScript() {
    override fun ScriptContext.startup() {
        // Marlo's Talk-to belongs to Daddy's Home, so only his Contract ops are bound here.
        for (contractor in listOf(AMY, ELLIE, ANGELO)) {
            onOpNpc1(contractor) { startDialogue(it.npc) { contractor(it.npc) } }
        }
        for (contractor in CONTRACTORS_DISCUSSED) {
            onOpNpc3(contractor) { startDialogue(it.npc) { contract() } }
            onOpNpc4(contractor) { startDialogue(it.npc) { lastTierContract() } }
        }
        onOpNpc5("npc.con_contractor_3op") { startDialogue(it.npc) { rewards() } }
        for (client in CLIENTS) {
            onOpNpc1(client.npc) { startDialogue(it.npc) { client(client) } }
            for (index in 1..client.kinds.size) {
                val hotspot = client.hotspot(index)
                onOpLoc2(hotspot) { remove(it.loc, client, index) }
                onOpLoc3(hotspot) { repair(it.loc, client, index) }
                onOpLoc4(hotspot) { build(it.loc, client, index) }
            }
        }
        onOpLoc1(MahoganyHomes.ROSS_DOOR) { openRossDoor(it.loc) }
        onOpLoc2(MahoganyHomes.ROSS_DOOR) { pickRossDoor(it.loc) }
        onOpHeld1(SUPPLY_CRATE) { openCrates(1) }
        onOpHeld3(SUPPLY_CRATE) { openCrates(inv.count(SUPPLY_CRATE)) }
        onOpHeld1(BLUEPRINTS) {
            // UNVERIFIED: wording. The Hosidius house style isn't built yet, so nothing unlocks.
            mes("The blueprints show how to build a house in the Hosidius style.")
        }
        onOpHeld3(SAW) { swapSaw(SAW, SAW_OFFHAND) }
        onOpHeld3(SAW_OFFHAND) { swapSaw(SAW_OFFHAND, SAW) }
    }

    // Contractors

    private suspend fun Dialogue.contractor(npc: Npc) {
        val discussed = player.vars[DISCUSSED] == 1
        if (!discussed && !npc.isType(AMY)) {
            // UNVERIFIED: what the other contractors say before Amy has taken the player on.
            chatNpc(neutral, "Hello there. If you're after work, go and see Amy in Falador first.")
            return
        }
        if (!discussed) {
            chatNpc(happy, "Hey I'm Amy, how may I help you?")
            chatPlayer(quiz, "What is it you do here?")
            // UNVERIFIED: Amy's explanation of the company.
            chatNpc(
                happy,
                "I work for Mahogany Homes. We take on building and repair jobs for people all over " +
                    "Gielinor, and pay our contractors in carpenter points on top of the experience.",
            )
            if (player.houseLocation == 0) {
                // UNVERIFIED: wording.
                chatNpc(neutral, "You'll need a house of your own before we can take you on, though.")
                return
            }
            VarPlayerIntMapSetter.set(player, DISCUSSED, 1)
            contract()
            return
        }
        chatNpc(happy, "Hello again, how may I help you?")
        val amy = npc.isType(AMY)
        val pick =
            if (amy) {
                choice3("I'd like a contract.", 1, "Can I see the rewards?", 2, "Nothing, thanks.", 0)
            } else {
                choice2("I'd like a contract.", 1, "Nothing, thanks.", 0)
            }
        when (pick) {
            1 -> contract()
            2 -> rewards()
        }
    }

    private suspend fun Dialogue.contract() {
        val current = MahoganyHomes.client(player)
        if (current != null) {
            chatNpc(
                neutral,
                "Go see ${current.name} ${current.where} for us. You can get another job once you " +
                    "have furnished ${current.pronoun} home.",
            )
            return
        }
        if (player.houseLocation == 0) {
            // UNVERIFIED: wording.
            chatNpc(neutral, "You'll need a house of your own before we can give you a contract.")
            return
        }
        chatNpc(quiz, "What kind of contract would you like?")
        val tier =
            choice5(
                "Beginner Contract",
                Tier.Beginner,
                "Novice Contract (Requires 20 Construction)",
                Tier.Novice,
                "Adept Contract (Requires 50 Construction)",
                Tier.Adept,
                "Expert Contract (Requires 70 Construction)",
                Tier.Expert,
                "I'll pass actually.",
                null,
            ) ?: return
        giveContract(tier)
    }

    private suspend fun Dialogue.lastTierContract() {
        if (MahoganyHomes.client(player) != null) {
            contract()
            return
        }
        val tier = MahoganyHomes.lastTier(player)
        if (tier == null) {
            // UNVERIFIED: wording.
            chatNpc(neutral, "You haven't taken a contract from us yet.")
            return
        }
        giveContract(tier)
    }

    private suspend fun Dialogue.giveContract(tier: Tier) {
        if (player.houseLocation == 0) {
            // UNVERIFIED: wording.
            chatNpc(neutral, "You'll need a house of your own before we can give you a contract.")
            return
        }
        if (player.constructionLvl < tier.level) {
            // UNVERIFIED: wording.
            chatNpc(
                neutral,
                "You'll need a Construction level of ${tier.level} for that kind of contract.",
            )
            return
        }
        val client = CLIENTS.random()
        val layout = client.layouts.getValue(tier).random()
        MahoganyHomes.start(player, client, tier, layout)
        chatNpc(
            happy,
            "Please could you go see ${client.name} ${client.where} for us? You can get another job " +
                "once you have furnished ${client.pronoun} home.",
        )
    }

    // UNVERIFIED: the shop is an interface in OSRS; here the same stock and prices in dialogue.
    private suspend fun Dialogue.rewards() {
        chatNpc(happy, "You have ${player.carpenterPoints} carpenter points to spend.")
        val page1 = REWARDS.take(4)
        val page2 = REWARDS.drop(4)
        val reward =
            choice5(
                page1[0].option,
                page1[0],
                page1[1].option,
                page1[1],
                page1[2].option,
                page1[2],
                page1[3].option,
                page1[3],
                "More...",
                null,
            )
                ?: choice5(
                    page2[0].option,
                    page2[0],
                    page2[1].option,
                    page2[1],
                    page2[2].option,
                    page2[2],
                    page2[3].option,
                    page2[3],
                    "Nothing, thanks.",
                    null,
                )
                ?: return
        buy(reward)
    }

    private suspend fun Dialogue.buy(reward: Reward) {
        val count =
            if (reward.obj == SUPPLY_CRATE) {
                countDialog("How many supply crates would you like?").coerceAtMost(MAX_CRATES)
            } else {
                1
            }
        if (count <= 0) {
            return
        }
        val cost = reward.points * count
        if (player.carpenterPoints < cost) {
            // UNVERIFIED: wording.
            chatNpc(neutral, "You don't have enough carpenter points for that.")
            return
        }
        if (access.invAdd(player.inv, reward.obj, count).failure) {
            chatNpc(neutral, "You don't have enough inventory space for that.")
            return
        }
        player.carpenterPoints -= cost
        objbox(reward.obj, "You spend $cost carpenter points on ${reward.label}.")
    }

    private suspend fun Dialogue.countDialog(prompt: String): Int = access.countDialog(prompt)

    // Clients

    private suspend fun Dialogue.client(client: Client) {
        val contract = MahoganyHomes.client(player)
        if (contract != client) {
            if (client == MahoganyHomes.NORMAN) {
                norman()
            } else {
                chatNpc(neutral, "Please excuse me, I'm rather busy.")
            }
            return
        }
        val tier = MahoganyHomes.tier(player) ?: return
        val outstanding = MahoganyHomes.outstanding(player, client)
        if (outstanding.isNotEmpty()) {
            chatPlayer(quiz, "Hey, I'm your contractor from Mahogany Homes, what did you want done?")
            for (index in outstanding) {
                chatNpc(neutral, request(client.kinds[index - 1], tier))
            }
            return
        }
        chatPlayer(happy, "I've finished with the work you wanted.")
        chatNpc(happy, "Thank you so much! Would you like a cup of tea before you go?")
        complete(tier)
        val tea = choice2("Yes, I'd love a cuppa.", true, "No thanks, I better be off.", false)
        if (tea) {
            chatPlayer(happy, "Yes, I'd love a cuppa.")
            player.runEnergy = MAX_RUN_ENERGY
            chatPlayer(happy, "Aaah, nothing like a nice cupppa tea!")
        } else {
            chatPlayer(neutral, "No thanks, I better be off.")
        }
    }

    private fun Dialogue.complete(tier: Tier) {
        MahoganyHomes.clearDisplay(player)
        MahoganyHomes.setContract(player, null, null)
        access.statAdvance(CONSTRUCTION, tier.completionXp)
        player.carpenterPoints += tier.points
        player.mahoganyContracts += 1
        // UNVERIFIED: wording.
        access.mes(
            "You have completed ${player.mahoganyContracts} contracts with a total of " +
                "${player.carpenterPoints} points.",
        )
    }

    // UNVERIFIED: how clients word each request beyond the wiki's "I'd like a Teak table built."
    private fun request(kind: Kind, tier: Tier): String =
        if (kind.repair) {
            "I'd like my ${kind.label} fixed."
        } else if (kind.plural) {
            "I'd like some ${tier.wood} ${kind.label} built."
        } else {
            "I'd like a ${tier.wood} ${kind.label} built."
        }

    /** Norman, a Mahogany Homes client, talks about the THING when he has no contract. */
    private suspend fun Dialogue.norman() {
        chatPlayer(happy, "Hello.")
        chatNpc(worried, "Quickly, tell me - is it still there?")
        chatPlayer(confused, "Is what still where?")
        chatNpc(
            worried,
            "The THING, the THING! It was just outside my house! Has it gone away yet? Or is it still " +
                "lurking out there, waiting for me to go outside?",
        )
        chatPlayer(
            neutral,
            "I didn't see any THING out there, just a couple of guards. What did it look like?",
        )
        chatNpc(
            worried,
            "Ohhhh, it was HORRIBLE! It was an enormous THING, with TEETH and EYES and... and... and " +
                "THINGS!",
        )
        chatPlayer(confused, "Um... would you care to be more specific?")
        chatNpc(worried, "I can't. I only saw it in the dark.")
        chatPlayer(confused, "You only saw this THING in the dark?")
        chatNpc(
            worried,
            "I was sleeping peacefully one night, when suddenly I woke up and saw it through the " +
                "window. It was LOOKING at me! I haven't dared go out since then. It's had me trapped in " +
                "here for days! I've packed my",
        )
        chatNpc(
            worried,
            "bags so I can escape, but the THING's still out there waiting for me to come out! If I " +
                "have to stay in here much longer I'll go mad! MAD!! MAD!!!",
        )
        chatPlayer(
            neutral,
            "There's no THING outside. Just come out and get some fresh air before you go funny in the " +
                "head.",
        )
        chatNpc(shocked, "You want me to go outside?")
        chatPlayer(neutral, "I think you might just have dreamed about the THING.")
        chatNpc(shocked, "You want me to believe that it's not real?")
        chatPlayer(neutral, "Please come outside!")
        chatNpc(
            angry,
            "No! No! I know what you are! You're in league with the THING! It keeps sending people in " +
                "here to trick me into going outside! They keep stealing from me too! GO AWAY!",
        )
        chatPlayer(shocked, "I'm not trying to trick you!")
        chatNpc(angry, "Get thee gone, trickster!")
        chatPlayer(bored, "Sheesh...")
    }

    // Hotspots

    private fun ProtectedAccess.inContract(client: Client): Tier? {
        if (MahoganyHomes.client(player) != client) {
            // UNVERIFIED: wording.
            mes("You don't have a contract for this house.")
            return null
        }
        return MahoganyHomes.tier(player)
    }

    private suspend fun ProtectedAccess.remove(loc: BoundLocInfo, client: Client, index: Int) {
        val state = MahoganyHomes.state(player, index)
        if (state != EDITABLE && state < BUILT) {
            return
        }
        inContract(client) ?: return
        arriveDelay()
        faceLoc(loc)
        anim(BUILD_SEQ)
        delay(REMOVE_DELAY)
        MahoganyHomes.setState(player, index, EMPTY)
    }

    private suspend fun ProtectedAccess.build(loc: BoundLocInfo, client: Client, index: Int) {
        if (MahoganyHomes.state(player, index) != EMPTY) {
            return
        }
        val tier = inContract(client) ?: return
        val kind = client.kinds[index - 1]
        if (!hasTools(planting = false)) {
            return
        }
        if (inv.count(tier.plank) < kind.planks) {
            // UNVERIFIED: wording.
            mes("You need ${kind.planks} ${planks(tier, kind.planks)} to build this.")
            return
        }
        arriveDelay()
        faceLoc(loc)
        if (invDel(inv, tier.plank, kind.planks).failure) {
            return
        }
        anim(BUILD_SEQ)
        delay(BUILD_DELAY)
        MahoganyHomes.setState(player, index, BUILT + tier.ordinal)
        statAdvance(CONSTRUCTION, tier.buildXp * kind.planks)
    }

    private suspend fun ProtectedAccess.repair(loc: BoundLocInfo, client: Client, index: Int) {
        if (MahoganyHomes.state(player, index) != BROKEN) {
            return
        }
        val tier = inContract(client) ?: return
        val kind = client.kinds[index - 1]
        if (!hasTools(planting = false)) {
            return
        }
        val material = if (kind.steel) MahoganyHomes.STEEL_BAR else tier.plank
        if (inv.count(material) == 0) {
            // UNVERIFIED: wording.
            val name = if (kind.steel) "a steel bar" else "a ${tier.wood.lowercase()} plank"
            mes("You need $name to repair this.")
            return
        }
        arriveDelay()
        faceLoc(loc)
        if (invDel(inv, material, 1).failure) {
            return
        }
        anim(BUILD_SEQ)
        delay(BUILD_DELAY)
        MahoganyHomes.setState(player, index, FIXED)
        statAdvance(CONSTRUCTION, if (kind.steel) MahoganyHomes.STEEL_REPAIR_XP else tier.repairXp)
    }

    private fun planks(tier: Tier, count: Int): String {
        val name = if (tier == Tier.Beginner) "plank" else "${tier.wood.lowercase()} plank"
        return if (count == 1) name else "${name}s"
    }

    // Ross's door

    private suspend fun ProtectedAccess.openRossDoor(loc: BoundLocInfo) {
        arriveDelay()
        val ross = CLIENTS.first { it.name == "Ross" }
        if (MahoganyHomes.client(player) != ross) {
            mes("This door is locked.")
            return
        }
        // UNVERIFIED: contractors working on Ross's house are let straight through.
        walkThrough(loc)
    }

    private suspend fun ProtectedAccess.pickRossDoor(loc: BoundLocInfo) {
        if (statBase(THIEVING) < ROSS_DOOR_THIEVING) {
            mes("You need a Thieving level of $ROSS_DOOR_THIEVING to pick this lock.")
            return
        }
        arriveDelay()
        mes("You attempt to pick the lock.")
        anim(PICK_SEQ)
        delay(PICK_DELAY)
        // UNVERIFIED: the lock always gives way; the chance of hurting yourself falls with level.
        statAdvance(THIEVING, ROSS_DOOR_XP)
        if (player.hitpoints > 10 && Random.nextInt(100) < hurtChance(statBase(THIEVING))) {
            player.queueHit(
                delay = 0,
                type = HitType.Typeless,
                damage = player.hitpoints / 10,
                modifier = NoopPlayerHitModifier,
            )
            // UNVERIFIED: wording.
            mes("You prick your finger on the lock.")
        }
        walkThrough(loc)
    }

    private fun hurtChance(level: Int): Int {
        val span = (MAX_LEVEL - ROSS_DOOR_THIEVING).toDouble()
        val fraction = ((level - ROSS_DOOR_THIEVING) / span).coerceIn(0.0, 1.0)
        return (HURT_CHANCE_LOW_LEVEL - fraction * (HURT_CHANCE_LOW_LEVEL - HURT_CHANCE_MAX_LEVEL)).toInt()
    }

    private suspend fun ProtectedAccess.walkThrough(loc: BoundLocInfo) {
        val dest = CombatRoom.otherSide(loc, coords)
        teleport(dest)
    }

    // Rewards

    private fun ProtectedAccess.openCrates(count: Int) {
        var opened = 0
        repeat(count) {
            val (obj, amount) = rollCrate()
            if (invDel(inv, SUPPLY_CRATE, 1).failure) {
                return@repeat
            }
            if (invAdd(inv, obj, amount).failure) {
                invAdd(inv, SUPPLY_CRATE, 1)
                mes("You don't have enough inventory space to open the crate.")
                return
            }
            opened++
        }
        if (opened > 0) {
            // UNVERIFIED: wording.
            mes(if (opened == 1) "You open the supply crate." else "You open $opened supply crates.")
        }
    }

    private fun ProtectedAccess.swapSaw(from: String, to: String) {
        if (invDel(inv, from, 1).failure) {
            return
        }
        invAdd(inv, to, 1)
    }

    internal class Reward(val label: String, val obj: String, val points: Int) {
        val option: String
            get() = "$label (${"%,d".format(points)} points)"
    }

    internal companion object {
        const val AMY = "npc.con_contractor"
        const val ELLIE = "npc.con_contractor_ardougne"
        const val ANGELO = "npc.con_contractor_hosidius"
        val CONTRACTORS_DISCUSSED =
            listOf(
                "npc.con_contractor_3op",
                "npc.con_contractor_varrock_2op",
                "npc.con_contractor_ardougne_2op",
                "npc.con_contractor_hosidius_2op",
            )
        const val DISCUSSED = "varbit.con_contract_discussed"

        const val SUPPLY_CRATE = "obj.construction_supply_crate"
        const val BLUEPRINTS = "obj.hosidius_blueprints"
        const val SAW = "obj.wearable_saw"
        const val SAW_OFFHAND = "obj.wearable_saw_offhand"
        private const val MAX_CRATES = 1000

        private const val CONSTRUCTION = "stat.construction"
        private const val THIEVING = "stat.thieving"
        private const val BUILD_SEQ = "seq.human_poh_build"
        private const val PICK_SEQ = "seq.human_picklock_chest"
        private const val BUILD_DELAY = 2
        private const val REMOVE_DELAY = 2
        private const val PICK_DELAY = 3
        private const val MAX_RUN_ENERGY = 10_000
        private const val MAX_LEVEL = 99

        const val ROSS_DOOR_THIEVING = 13
        const val ROSS_DOOR_XP = 15.0
        private const val HURT_CHANCE_LOW_LEVEL = 77
        private const val HURT_CHANCE_MAX_LEVEL = 2

        /** The reward shop's stock. https://oldschool.runescape.wiki/w/Mahogany_Homes#Rewards */
        val REWARDS: List<Reward> =
            listOf(
                Reward("a supply crate", SUPPLY_CRATE, 25),
                Reward("Amy's saw", SAW, 500),
                Reward("a plank sack", "obj.plank_sack", 350),
                Reward("Hosidius blueprints", BLUEPRINTS, 2000),
                Reward("a carpenter's helmet", "obj.construction_hat", 400),
                Reward("a carpenter's shirt", "obj.construction_shirt", 800),
                Reward("carpenter's trousers", "obj.construction_trousers", 600),
                Reward("carpenter's boots", "obj.construction_boots", 200),
            )

        /** A supply crate's one roll, out of 144: noted materials. */
        private val CRATE_ROLLS: List<Triple<String, Int, Int>> =
            listOf(
                Triple("obj.cert_cloth", 9, 5),
                Triple("obj.cert_cloth", 10, 1),
                Triple("obj.cert_limestonebrick", 9, 5),
                Triple("obj.cert_limestonebrick", 10, 1),
                Triple("obj.cert_plank_mahogany", 6, 15),
                Triple("obj.cert_plank_mahogany", 7, 3),
                Triple("obj.cert_plank_oak", 28, 10),
                Triple("obj.cert_plank_oak", 29, 15),
                Triple("obj.cert_plank_oak", 30, 5),
                Triple("obj.cert_softclay", 45, 5),
                Triple("obj.cert_softclay", 46, 10),
                Triple("obj.cert_softclay", 47, 10),
                Triple("obj.cert_softclay", 48, 5),
                Triple("obj.cert_steel_bar", 23, 5),
                Triple("obj.cert_steel_bar", 24, 20),
                Triple("obj.cert_steel_bar", 25, 5),
                Triple("obj.cert_plank_teak", 15, 20),
                Triple("obj.cert_plank_teak", 16, 4),
            )

        val CRATE_ITEMS: Set<String> = CRATE_ROLLS.map { it.first }.toSet()

        val CRATE_WEIGHT: Int = CRATE_ROLLS.sumOf { it.third }

        fun rollCrate(): Pair<String, Int> {
            var roll = Random.nextInt(CRATE_WEIGHT)
            for ((obj, amount, weight) in CRATE_ROLLS) {
                if (roll < weight) return obj to amount
                roll -= weight
            }
            error("unreachable")
        }
    }
}
