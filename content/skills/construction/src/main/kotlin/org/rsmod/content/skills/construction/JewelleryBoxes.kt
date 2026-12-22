package org.rsmod.content.skills.construction

/**
 * The achievement gallery's jewellery boxes. Each box is a multiloc on `poh_jewellerybox_multi`:
 * 0 shows the plain box and every other value shows it with a quick option to the destination last
 * used, numbered as [DESTINATIONS] from 1. The destinations keep the order of the box's interface,
 * whose buttons are numbered the same way from 0.
 */
internal object JewelleryBoxes {
    class Destination(val row: String, val look: String)

    /** The teleport jewellery destination rows behind each button, with the box look they leave. */
    val DESTINATIONS: List<Destination> =
        listOf(
            "dueling_emir_s_arena" to "duel_arena",
            "dueling_castle_wars" to "castle_wars",
            "dueling_ferox_enclave" to "clan_wars",
            "dueling_fortis_colosseum" to "colosseum",
            "games_burthorpe" to "burthorpe",
            "games_barbarian_outpost" to "barb",
            "games_corporeal_beast" to "corp",
            "games_tears_of_guthix" to "tog",
            "games_wintertodt_camp" to "wintertodt",
            "combat_warriors_guild" to "warriors_guild",
            "combat_champions_guild" to "champs_guild",
            "combat_monastery" to "prayer_guild",
            "combat_ranging_guild" to "range_guild",
            "skills_fishing_guild" to "fishing_guild",
            "skills_mining_guild" to "mining_guild",
            "skills_crafting_guild" to "crafting_guild",
            "skills_cooking_guild" to "cooking_guild",
            "skills_woodcutting_guild" to "woodcutting_guild",
            "skills_farming_guild" to "farming_guild",
            "wealth_miscellania" to "misc",
            "wealth_grand_exchange" to "ge",
            "wealth_falador" to "falador_park",
            "wealth_dondakan" to "dondakan_rock",
            "glory_edgeville" to "edgeville",
            "glory_karamja" to "karamja",
            "glory_draynor_village" to "draynor",
            "glory_al_kharid" to "kharid",
        ).map { (row, look) -> Destination("dbrow.teleport_jewellery_$row", look) }

    /** How many destinations each box tier, from 1, reaches: two, four, then six pieces. */
    private val REACH = listOf(9, 19, 27)

    const val TIERS = 3

    fun reach(tier: Int): Int = REACH[tier - 1]

    /** The look of box [tier] before anything was used, which carries its build options. */
    fun base(tier: Int): String = "loc.poh_jewellery_box_${tier}_base"

    /** The look of box [tier] after destination [index], counted from 0, was last used. */
    fun look(tier: Int, index: Int): String = "loc.poh_jewellery_box_${tier}_${DESTINATIONS[index].look}"

    /** Every look of box [tier]: plain, then one per destination it reaches. */
    fun looks(tier: Int): List<String> = listOf(base(tier)) + (0 until reach(tier)).map { look(tier, it) }
}
