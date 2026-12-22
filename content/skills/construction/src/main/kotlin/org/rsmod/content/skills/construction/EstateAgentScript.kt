package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM.asRSCM
import dev.openrune.rscm.RSCMType
import jakarta.inject.Inject
import org.rsmod.api.invtx.add
import org.rsmod.api.invtx.delete
import org.rsmod.api.invtx.invTransaction
import org.rsmod.api.invtx.select
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.baseConstructionLvl
import org.rsmod.api.player.stat.statBase
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpc3
import org.rsmod.api.script.onOpNpc4
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * The estate agents of the Gielinor Housing Agency, from the OSRS wiki transcript: they sell the
 * starter house, move houses between towns, redecorate them, hand out Construction guides and
 * sell the Construction cape.
 */
class EstateAgentScript @Inject constructor(private val houses: Houses) : PluginScript() {
    override fun ScriptContext.startup() {
        for (agent in AGENTS) {
            onOpNpc1(agent) { startDialogue(it.npc) { talk() } }
            onOpNpc3(agent) { startDialogue(it.npc) { relocateOp() } }
            onOpNpc4(agent) { startDialogue(it.npc) { redecorateOp() } }
        }
    }

    private suspend fun Dialogue.talk() {
        chatNpc(happy, "Hello. Welcome to the Gielinor Housing Agency! What can I do for you?")
        if (player.houseLocation == 0) {
            beforeBuying()
            return
        }
        val master = player.baseConstructionLvl >= MAX_LEVEL
        val cape =
            if (master) "Can you sell me a Skillcape of Construction?"
            else "Tell me about that skillcape you're wearing."
        when (
            choice5(
                "Can you move my house please?",
                1,
                "Can you redecorate my house please?",
                2,
                "Could I have a Construction guide book?",
                3,
                "Tell me about houses!",
                4,
                cape,
                5,
            )
        ) {
            1 -> {
                chatPlayer(quiz, "Can you move my house please?")
                relocate()
            }
            2 -> {
                chatPlayer(quiz, "Can you redecorate my house please?")
                redecorate()
            }
            3 -> guideBook()
            4 -> aboutHouses()
            5 -> if (master) sellCape() else aboutCape()
        }
    }

    private suspend fun Dialogue.beforeBuying() {
        when (choice2("How can I get a house?", 1, "Tell me about houses!", 2)) {
            1 -> buyHouse()
            2 -> aboutHouses()
        }
    }

    private suspend fun Dialogue.buyHouse() {
        chatPlayer(quiz, "How can I get a house?")
        chatNpc(
            neutral,
            "I can sell you a starting house in Rimmington for 1000 coins. As you increase your " +
                "construction skill you will be able to have your house moved to other areas and " +
                "redecorated in other styles.",
        )
        chatNpc(quiz, "Do you want to buy a starter house?")
        if (!choice2("Yes please!", true, "No thanks", false)) {
            chatPlayer(neutral, "No thanks.")
            chatNpc(
                laugh,
                "Well enjoy your player-owned cardboard box or wherever you're going to sleep tonight!",
            )
            return
        }
        chatPlayer(happy, "Yes please!")
        if (!access.pay(STARTER_HOUSE_COST)) {
            chatPlayer(sad, "I haven't got 1,000 coins on me.")
            chatNpc(neutral, "Well come back when you have it then.")
            return
        }
        player.houseLocation = HouseLocation.Rimmington.id
        chatNpc(
            happy,
            "Thank you. Go through the Rimmington house portal and you will find your house " +
                "ready for you to start building in it.",
        )
        if (access.invAdd(access.inv, GUIDE_BOOK, 1).success) {
            chatNpc(happy, "This book will help you to start building your house.")
        }
    }

    private suspend fun Dialogue.relocateOp() {
        if (player.houseLocation == 0) {
            talk()
            return
        }
        relocate()
    }

    private suspend fun Dialogue.redecorateOp() {
        if (player.houseLocation == 0) {
            talk()
            return
        }
        redecorate()
    }

    private suspend fun Dialogue.relocate() {
        chatNpc(quiz, "Where would you like it moved to?")
        val town = pickTown() ?: return
        chatPlayer(happy, "To ${town.displayName} please!")
        val move = HouseMoves.of(town)
        if (move.quest != null && !QuestRequirements.hasCompleted(player, move.quest)) {
            chatNpc(confused, "Where? Never heard of it.")
            return
        }
        if (player.baseConstructionLvl < move.level) {
            chatNpc(
                neutral,
                "I'm afraid you don't have a high enough Construction level to move there. You " +
                    "need to have level ${move.level}.",
            )
            return
        }
        if (player.houseLocation == town.id) {
            chatNpc(neutral, "Your house is already there!")
            return
        }
        if (!access.pay(move.cost)) {
            chatNpc(angry, "Hmph. Come back when you have ${move.cost.coins()} coins.")
            return
        }
        player.houseLocation = town.id
        chatNpc(happy, "Your house has been moved to ${town.displayName}.")
    }

    /** The towns over two pages, as the relocation list is too long for one menu. */
    private suspend fun Dialogue.pickTown(): HouseLocation? {
        val towns = HouseMoves.entries.map { it.town }
        val first = towns.take(4)
        val rest = towns.drop(4)
        val picked =
            choice5(
                first[0].label(),
                first[0],
                first[1].label(),
                first[1],
                first[2].label(),
                first[2],
                first[3].label(),
                first[3],
                "More...",
                null,
            )
        if (picked != null) {
            return picked
        }
        return choice5(
            rest[0].label(),
            rest[0],
            rest[1].label(),
            rest[1],
            rest[2].label(),
            rest[2],
            rest[3].label(),
            rest[3],
            rest[4].label(),
            rest[4],
        )
    }

    private fun HouseLocation.label(): String {
        val move = HouseMoves.of(this)
        return "$displayName (level ${move.level}, ${move.cost.coins()} coins)"
    }

    private suspend fun Dialogue.redecorate() {
        chatNpc(
            happy,
            "Certainly. My magic can rebuild the house in a completely new style! What style " +
                "would you like?",
        )
        while (true) {
            val style = pickStyle() ?: return
            if (player.houseStyle() == style) {
                chatNpc(neutral, "Your house is already in that style!")
                continue
            }
            if (player.baseConstructionLvl < style.level) {
                // UNVERIFIED: the transcript has no line for a low level; this follows relocation.
                chatNpc(
                    neutral,
                    "I'm afraid you don't have a high enough Construction level for that style. " +
                        "You need to have level ${style.level}.",
                )
                continue
            }
            if (!access.pay(style.cost)) {
                chatNpc(angry, "Hmph. Come back when you have ${style.cost.coins()} coins.")
                continue
            }
            player.setHouseStyle(style)
            houses.redecorated(player)
            chatNpc(happy, "Your house has been redecorated.")
            return
        }
    }

    private suspend fun Dialogue.pickStyle(): HouseStyle? {
        val styles = HouseStyle.entries
        val first = styles.take(4)
        val rest = styles.drop(4)
        val picked =
            choice5(
                first[0].label(),
                first[0],
                first[1].label(),
                first[1],
                first[2].label(),
                first[2],
                first[3].label(),
                first[3],
                "More...",
                null,
            )
        if (picked != null) {
            return picked
        }
        return when (rest.size) {
            4 ->
                choice5(
                    rest[0].label(),
                    rest[0],
                    rest[1].label(),
                    rest[1],
                    rest[2].label(),
                    rest[2],
                    rest[3].label(),
                    rest[3],
                    "Cancel",
                    null,
                )
            else ->
                choice3(rest[0].label(), rest[0], rest[1].label(), rest[1], "Cancel", null)
        }
    }

    private fun HouseStyle.label(): String =
        "$displayName (level $level, ${cost.coins()} coins)"

    private suspend fun Dialogue.guideBook() {
        chatPlayer(quiz, "Could I have a Construction guide book?")
        if (access.inv.count(GUIDE_BOOK) > 0) {
            chatNpc(neutral, "You've already got one!")
            return
        }
        if (access.inv.freeSpace() < 1) {
            chatNpc(neutral, "Not until you free up some inventory space.")
            return
        }
        chatNpc(happy, "Certainly.")
        access.invAdd(access.inv, GUIDE_BOOK, 1)
    }

    private suspend fun Dialogue.aboutHouses() {
        chatPlayer(quiz, "Tell me about houses!")
        chatNpc(
            neutral,
            "It all came out of the wizards' experiments. They found a way to fold space, so that " +
                "they could pack many acres of land into an area only a foot across.",
        )
        chatNpc(
            neutral,
            "They created several folded-space regions across Gielinor. Each one contains " +
                "hundreds of small plots where people can build houses.",
        )
        chatPlayer(
            happy,
            "Ah, so that's how everyone can have a house without them cluttering up the world!",
        )
        chatNpc(
            neutral,
            "Quite. The wizards didn't want to get bogged down in the business side of things so " +
                "they hired me to sell the houses.",
        )
        chatNpc(
            neutral,
            "There are various other people across Gielinor who can help you furnish your house.",
        )
        chatNpc(
            neutral,
            "You should start by buying planks from a sawmill operator. Sawmills are located in " +
                "north-east Varrock, the Woodcutting Guild located in south-west Hosidius and " +
                "north-east Prifddinas.",
        )
    }

    private suspend fun Dialogue.aboutCape() {
        chatPlayer(quiz, "Tell me about that skillcape you're wearing.")
        chatNpc(
            neutral,
            "As you may know, skillcapes are only available to masters in a skill. I have spent " +
                "my entire life building houses and now I spend my time selling them! As a sign " +
                "of my abilities I wear this Skillcape of Construction.",
        )
        chatNpc(
            neutral,
            "If you ever have enough skill to build a demonic throne, come and talk to me and " +
                "I'll sell you a skillcape like mine.",
        )
        chatNpc(
            neutral,
            "The Cape of Construction also provides you with as many teleports as you like to " +
                "any of the house portals or even directly inside!",
        )
    }

    private suspend fun Dialogue.sellCape() {
        chatPlayer(quiz, "Can you sell me a Skillcape of Construction?")
        chatNpc(
            neutral,
            "Alright, that'll be 99000 coins, please. A small price to pay for such an " +
                "illustrious cape that can teleport you to any of the house portals or even " +
                "directly inside your house!",
        )
        if (!choice2("I'm not paying that!", false, "Certainly, that sounds fair.", true)) {
            chatPlayer(angry, "I'm not paying that!")
            chatNpc(
                neutral,
                "Suit yourself. There are many other heroes who would love the opportunity to " +
                    "purchase one. You can find me here if you change your mind.",
            )
            return
        }
        chatPlayer(happy, "Certainly, that sounds fair.")
        if (access.inv.count(COINS) < CAPE_COST) {
            chatPlayer(sad, "But, unfortunately, I don't have enough money with me.")
            chatNpc(neutral, "Well, come back and see me when you do.")
            return
        }
        val cape = if (otherMasteries() > 0) TRIMMED_CAPE else CAPE
        val bought =
            player
                .invTransaction(access.inv) {
                    val inv = select(access.inv)
                    delete(inv, COINS.asRSCM(RSCMType.OBJ), CAPE_COST)
                    add(inv, cape.asRSCM(RSCMType.OBJ), count = 1)
                    add(inv, HOOD.asRSCM(RSCMType.OBJ), count = 1)
                }
                .success
        if (!bought) {
            chatNpc(
                neutral,
                "Unfortunately all Skillcapes are only available with a free hood, it's part of " +
                    "a skill promotion deal; buy one get one free, you know. So you'll need to " +
                    "free up some inventory space before I can sell you one.",
            )
            return
        }
        chatNpc(happy, "Excellent! Wear that cape with pride my friend.")
    }

    /** Skills other than Construction at 99, which make a bought cape a trimmed one. */
    private fun Dialogue.otherMasteries(): Int =
        STATS.count { it != CONSTRUCTION && player.statBase(it) >= MAX_LEVEL }

    private fun ProtectedAccess.pay(coins: Int): Boolean =
        inv.count(COINS) >= coins && invDel(inv, COINS, count = coins, strict = true).success

    private fun Int.coins(): String = "%,d".format(this)

    private companion object {
        val AGENTS = listOf("npc.poh_estate_agent", "npc.prif_estate_agent")

        const val COINS = "obj.coins"
        const val GUIDE_BOOK = "obj.poh_guide_book"
        const val CAPE = "obj.skillcape_construction"
        const val TRIMMED_CAPE = "obj.skillcape_construction_trimmed"
        const val HOOD = "obj.skillcape_construction_hood"
        const val CONSTRUCTION = "stat.construction"

        const val STARTER_HOUSE_COST = 1_000
        const val CAPE_COST = 99_000
        const val MAX_LEVEL = 99

        val STATS =
            listOf(
                "stat.attack",
                "stat.defence",
                "stat.strength",
                "stat.hitpoints",
                "stat.ranged",
                "stat.prayer",
                "stat.magic",
                "stat.cooking",
                "stat.woodcutting",
                "stat.fletching",
                "stat.fishing",
                "stat.firemaking",
                "stat.crafting",
                "stat.smithing",
                "stat.mining",
                "stat.herblore",
                "stat.agility",
                "stat.thieving",
                "stat.slayer",
                "stat.farming",
                "stat.runecrafting",
                "stat.hunter",
                "stat.construction",
            )
    }
}

/** Where an estate agent can move a house, with the level and fee from the OSRS wiki. */
internal enum class HouseMoves(
    val town: HouseLocation,
    val level: Int,
    val cost: Int,
    val quest: String? = null,
) {
    Rimmington(HouseLocation.Rimmington, 1, 5_000),
    Taverley(HouseLocation.Taverley, 10, 5_000),
    Pollnivneach(HouseLocation.Pollnivneach, 20, 7_500),
    Hosidius(HouseLocation.Hosidius, 25, 8_750),
    Rellekka(HouseLocation.Rellekka, 30, 10_000),
    Aldarin(HouseLocation.Aldarin, 35, 12_500),
    Brimhaven(HouseLocation.Brimhaven, 40, 15_000),
    Yanille(HouseLocation.Yanille, 50, 25_000),
    Prifddinas(HouseLocation.Prifddinas, 70, 50_000, "quest_songoftheelves");

    companion object {
        fun of(town: HouseLocation): HouseMoves = entries.first { it.town == town }
    }
}
