package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.combat.commons.magic.Spellbook
import org.rsmod.api.config.constants
import org.rsmod.api.mechanics.toxins.Toxin.cureAllToxins
import org.rsmod.api.player.output.UpdateRun
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.basePrayerLvl
import org.rsmod.api.player.stat.prayerLvl
import org.rsmod.api.player.vars.intVarp
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.script.onOpLoc3
import org.rsmod.api.script.onOpLoc4
import org.rsmod.api.spells.autocast.MagicSpellbookManager
import org.rsmod.content.quest.manager.QuestRequirements
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * What built furniture does: chapel altars recharge prayer, superior garden pools restore the
 * player, and achievement gallery altars switch spellbooks, the occult altar between all four.
 */
class HouseFurnitureScript @Inject constructor(private val spellbooks: MagicSpellbookManager) :
    PluginScript() {
    override fun ScriptContext.startup() {
        for (god in listOf("saradomin", "zamorak", "guthix", "gnomechild")) {
            for (tier in 1..7) {
                onOpLoc1("loc.poh_altar_${god}_$tier") { pray() }
            }
        }
        for ((tier, pool) in POOLS.withIndex()) {
            onOpLoc1(pool) { drink(tier) }
        }
        for ((altar, book) in SPELLBOOK_ALTARS) {
            onOpLoc1(altar) { venerate(book) }
        }
        // The occult altar's look follows the spellbook in use, and its other options name the
        // other three books in order.
        for ((look, book) in FurnitureCatalog.OCCULT_ALTAR_LOOKS.zip(Spellbook.entries)) {
            val others = Spellbook.entries - book
            onOpLoc1(look) { chooseSpellbook(others) }
            onOpLoc2(look) { switchSpellbook(others[0]) }
            onOpLoc3(look) { switchSpellbook(others[1]) }
            onOpLoc4(look) { switchSpellbook(others[2]) }
        }
    }

    private suspend fun ProtectedAccess.pray() {
        arriveDelay()
        if (player.prayerLvl >= player.basePrayerLvl) {
            mes("You already have full Prayer Points.")
            return
        }
        anim("seq.human_pray")
        soundSynth("synth.prayer_recharge")
        statRestore(PRAYER)
        spam("You recharge your Prayer Points.")
    }

    /**
     * Each pool restores what the one before it does and more: special attack, then run energy,
     * prayer, lowered stats, and last hitpoints with poison, venom and disease cured.
     */
    private suspend fun ProtectedAccess.drink(tier: Int) {
        arriveDelay()
        anim("seq.poh_pool_drink")
        player.specialAttackEnergy = constants.sa_max_energy
        if (tier >= REVITALISATION) {
            player.runEnergy = constants.run_max_energy
            UpdateRun.energy(player, player.runEnergy)
        }
        if (tier >= REJUVENATION) {
            restoreLowered(PRAYER)
        }
        if (tier >= FANCY) {
            STATS.forEach { restoreLowered(it) }
        }
        if (tier >= ORNATE) {
            restoreLowered(HITPOINTS)
            player.cureAllToxins()
        }
    }

    private fun ProtectedAccess.restoreLowered(stat: String) {
        if (stat(stat) < statBase(stat)) {
            statRestore(stat)
        }
    }

    /** Switches between [book] and the standard spellbook, as the altars out in the world do. */
    private suspend fun ProtectedAccess.venerate(book: Spellbook) {
        arriveDelay()
        changeSpellbook(if (spellbooks.activeSpellbook(player) == book) Spellbook.Standard else book)
    }

    private suspend fun ProtectedAccess.switchSpellbook(book: Spellbook) {
        arriveDelay()
        changeSpellbook(book)
    }

    /** The occult altar's Venerate: a choice of the three spellbooks not in use. */
    private suspend fun ProtectedAccess.chooseSpellbook(books: List<Spellbook>) {
        arriveDelay()
        // UNVERIFIED: the title and option wording.
        val book =
            choice3(
                books[0].label, books[0],
                books[1].label, books[1],
                books[2].label, books[2],
                title = "Select a spellbook",
            )
        changeSpellbook(book)
    }

    private fun ProtectedAccess.changeSpellbook(book: Spellbook) {
        val quest = SPELLBOOK_QUESTS[book]
        if (quest != null && !QuestRequirements.hasCompleted(player, quest.first)) {
            // UNVERIFIED: wording.
            mes("You need to complete ${quest.second} to use this altar.")
            return
        }
        anim("seq.human_pray")
        soundSynth("synth.prayer_recharge")
        spellbooks.setSpellbook(player, book)
        if (book == Spellbook.Standard) {
            // UNVERIFIED: wording, from the Ancient Magicks altar.
            mes("You feel a strange drain upon your memory...")
        } else {
            // UNVERIFIED: wording, from the Ancient Magicks altar.
            mes("You feel a strange wisdom fill your mind...")
        }
    }

    private val Spellbook.label: String
        get() =
            when (this) {
                Spellbook.Standard -> "Standard"
                Spellbook.Ancients -> "Ancient"
                Spellbook.Lunars -> "Lunar"
                Spellbook.Arceuus -> "Arceuus"
            }

    private companion object {
        const val PRAYER = "stat.prayer"
        const val HITPOINTS = "stat.hitpoints"

        val POOLS =
            listOf(
                "loc.poh_pool_restoration",
                "loc.poh_pool_revitalisation",
                "loc.poh_pool_rejuvenation",
                "loc.poh_pool_recovery",
                "loc.poh_pool_regeneration",
            )
        const val REVITALISATION = 1
        const val REJUVENATION = 2
        const val FANCY = 3
        const val ORNATE = 4

        val SPELLBOOK_ALTARS =
            mapOf(
                "loc.poh_altar_ancient" to Spellbook.Ancients,
                "loc.poh_altar_lunar" to Spellbook.Lunars,
                "loc.poh_altar_dark" to Spellbook.Arceuus,
            )

        /** The quests the spellbooks need, as at the altars out in the world. */
        val SPELLBOOK_QUESTS =
            mapOf(
                Spellbook.Ancients to ("quest_deserttreasure" to "Desert Treasure I"),
                Spellbook.Lunars to ("quest_lunardiplomacy" to "Lunar Diplomacy"),
            )

        /** The stats the fancy pool brings back up when they are lowered. */
        val STATS =
            listOf(
                "attack", "defence", "strength", "ranged", "magic", "cooking", "woodcutting",
                "fletching", "fishing", "firemaking", "crafting", "smithing", "mining", "herblore",
                "agility", "thieving", "slayer", "farming", "runecrafting", "hunter", "construction",
            ).map { "stat.$it" }
    }
}

private var Player.specialAttackEnergy by intVarp("varp.sa_energy")
