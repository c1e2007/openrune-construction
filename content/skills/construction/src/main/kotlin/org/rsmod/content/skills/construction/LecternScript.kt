package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.combat.commons.magic.MagicSpell
import org.rsmod.api.combat.manager.MagicRuneManager
import org.rsmod.api.combat.manager.MagicRuneManager.Companion.isFailure
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpLoc2
import org.rsmod.api.spells.MagicSpellRegistry
import org.rsmod.game.entity.Player
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Study lecterns turn soft clay and a spell's runes into a magic tablet, giving the spell's Magic
 * experience. Each lectern makes its own set of tablets; the marble lectern makes them all and,
 * unlike the others, makes standard tablets on any spellbook.
 */
class LecternScript
@Inject
constructor(private val spells: MagicSpellRegistry, private val runes: MagicRuneManager) :
    PluginScript() {
    private data class Last(val tablet: Tablet, val count: Int)

    private val last = mutableMapOf<Player, Last>()

    override fun ScriptContext.startup() {
        for (tier in 1..LECTERNS) {
            onOpLoc1("loc.poh_lectern_$tier") { study(tier) }
            onOpLoc2("loc.poh_lectern_$tier") { createLast(tier) }
        }
    }

    private suspend fun ProtectedAccess.study(tier: Int) {
        arriveDelay()
        val tablets = Tablet.entries.filter { tier in it.lecterns }
        val chosen = pick(tablets.map { it.obj }) ?: return
        val tablet = tablets.first { it.obj == chosen }
        val count = choice4("Make 1", 1, "Make 5", 5, "Make 10", 10, "Make All", Int.MAX_VALUE)
        last[player] = Last(tablet, count)
        make(tier, tablet, count)
    }

    private suspend fun ProtectedAccess.createLast(tier: Int) {
        arriveDelay()
        val previous = last[player]
        if (previous == null || tier !in previous.tablet.lecterns) {
            study(tier)
            return
        }
        make(tier, previous.tablet, previous.count)
    }

    private suspend fun ProtectedAccess.make(tier: Int, tablet: Tablet, count: Int) {
        val spell = spells.allSpells().firstOrNull { it.name.equals(tablet.spell, true) } ?: return
        repeat(count) { made ->
            if (inv.count(SOFT_CLAY) == 0) {
                // UNVERIFIED: wording.
                mes("You need some soft clay to use this lectern.")
                return
            }
            if (!cast(tier, spell)) {
                return
            }
            invDel(inv, SOFT_CLAY)
            invAdd(inv, tablet.obj)
            anim(STUDY_ANIM)
            statAdvance(MAGIC, spell.castXp)
            if (made < count - 1) {
                delay(TICKS)
            }
        }
    }

    /** Takes the spell's runes, checking the Magic level, quest and, but at marble, spellbook. */
    private fun ProtectedAccess.cast(tier: Int, spell: MagicSpell): Boolean {
        val book = spell.spellbook
        val result =
            if (tier == MARBLE && book != null) {
                runes.attemptCast(player, spell, book)
            } else {
                runes.attemptCast(player, spell)
            }
        return !result.isFailure()
    }

    /**
     * The tablets, the spells cached in them and the lecterns that make them: 1 oak, 2 eagle, 3
     * demon, 4 teak eagle, 5 teak demon, 6 mahogany eagle, 7 mahogany demon and 8 marble.
     */
    internal enum class Tablet(val obj: String, val spell: String, val lecterns: Set<Int>) {
        Varrock("obj.poh_tablet_varrockteleport", "Varrock Teleport", setOf(1, 2, 3, 4, 5, 6, 7, 8)),
        Lumbridge("obj.poh_tablet_lumbridgeteleport", "Lumbridge Teleport", EAGLES),
        Falador("obj.poh_tablet_faladorteleport", "Falador Teleport", EAGLES),
        Camelot("obj.poh_tablet_camelotteleport", "Camelot Teleport", TEAK_EAGLES),
        Kourend("obj.poh_tablet_kourendteleport", "Kourend Castle Teleport", TEAK_EAGLES),
        Ardougne("obj.poh_tablet_ardougneteleport", "Ardougne Teleport", TEAK_EAGLES),
        Civitas("obj.poh_tablet_fortisteleport", "Civitas illa Fortis Teleport", MAHOGANY_EAGLE),
        Watchtower("obj.poh_tablet_watchtowerteleport", "Watchtower Teleport", MAHOGANY_EAGLE),
        House("obj.poh_tablet_teleporttohouse", "Teleport to House", MAHOGANY_EAGLE),
        SummonBoat("obj.poh_tablet_teleportboattome", "Summon Boat", MAHOGANY_EAGLE),
        TeleportToBoat("obj.poh_tablet_teleportmetoboat", "Teleport to Boat", MAHOGANY_EAGLE),
        Sapphire("obj.poh_tablet_enchantsapphire", "Lvl-1 Enchant", setOf(1, 2, 3, 4, 5, 6, 7, 8)),
        Emerald("obj.poh_tablet_enchantemerald", "Lvl-2 Enchant", DEMONS),
        Ruby("obj.poh_tablet_enchantruby", "Lvl-3 Enchant", TEAK_DEMONS),
        Diamond("obj.poh_tablet_enchantdiamond", "Lvl-4 Enchant", TEAK_DEMONS),
        Dragonstone("obj.poh_tablet_enchantdragonstone", "Lvl-5 Enchant", MAHOGANY_DEMON),
        Onyx("obj.poh_tablet_enchantonyx", "Lvl-6 Enchant", MAHOGANY_DEMON),
        Bananas("obj.poh_tablet_bonestobananas", "Bones to Bananas", DEMONS),
        Peaches("obj.poh_tablet_bonestopeaches", "Bones to Peaches", MAHOGANY_DEMON),
    }

    internal companion object {
        const val LECTERNS = 8
        const val MARBLE = 8
        const val TICKS = 4
        const val SOFT_CLAY = "obj.softclay"
        const val MAGIC = "stat.magic"
        const val STUDY_ANIM = "seq.human_use_lectern"
    }
}

private val EAGLES = setOf(2, 4, 6, 8)
private val TEAK_EAGLES = setOf(4, 6, 8)
private val MAHOGANY_EAGLE = setOf(6, 8)
private val DEMONS = setOf(3, 5, 7, 8)
private val TEAK_DEMONS = setOf(5, 7, 8)
private val MAHOGANY_DEMON = setOf(7, 8)
