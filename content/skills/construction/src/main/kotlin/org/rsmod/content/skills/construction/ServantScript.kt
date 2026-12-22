package org.rsmod.content.skills.construction

import dev.openrune.rscm.RSCM
import dev.openrune.rscm.RSCMType
import dev.openrune.types.ItemServerType
import jakarta.inject.Inject
import org.rsmod.api.player.dialogue.Dialogue
import org.rsmod.api.player.protect.ProtectedAccess
import org.rsmod.api.player.stat.baseConstructionLvl
import org.rsmod.api.script.onIfOverlayButton
import org.rsmod.api.script.onOpLoc1
import org.rsmod.api.script.onOpNpc1
import org.rsmod.api.script.onOpNpcU
import org.rsmod.api.script.onPlayerTimer
import org.rsmod.game.entity.Npc
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

/**
 * Hiring servants at the Servants' Guild in East Ardougne, and their work in the house: trips to the
 * bank and the sawmill, un-noting, wages every eight trips, and being called with the bell-pull or
 * the house options. Dialogue follows the wiki transcripts.
 *
 * Serving tea, meals and drinks needs the kitchen and dining room furniture to work, and greeting
 * guests needs visitors, so neither does anything beyond the servant's reply yet.
 */
class ServantScript @Inject constructor(private val houses: Houses, private val servants: Servants) :
    PluginScript() {
    override fun ScriptContext.startup() {
        onOpNpc1(CHIEF_SERVANT) { startDialogue(it.npc) { chiefServant() } }
        for (type in ServantType.entries) {
            onOpNpc1(type.guildNpc) { startDialogue(it.npc) { interview(type) } }
            onOpNpc1(type.houseNpc) { talkInHouse(it.npc, rang = false) }
            onOpNpcU(type.houseNpc) { useOn(it.npc, it.objType) }
        }
        onPlayerTimer(Servants.SERVANT_TIMER) { comeBack() }
        onIfOverlayButton(CALL_SERVANT) { callServant() }
        for (bellPull in BELL_PULLS) {
            onOpLoc1(bellPull) { callServant() }
        }
    }

    /* Servants' Guild */

    private suspend fun Dialogue.chiefServant() {
        chatNpc(happy, "Welcome to the Ardougne Domestic Service Agency!")
        val hired = player.servantType() != null
        val first = if (hired) "I'd like to dismiss my servant, please." else "Tell me about servants."
        when (choice3(first, 1, "Can I hire a servant?", 2, "Thank you.", 3)) {
            1 ->
                if (hired) {
                    dismissAtGuild()
                } else {
                    aboutServants()
                }
            2 -> canIHire()
            3 -> chatPlayer(happy, "Thank you.")
        }
    }

    private suspend fun Dialogue.aboutServants() {
        chatPlayer(quiz, "Tell me about servants.")
        chatNpc(
            happy,
            "Do you need help around your house? Our trained, efficient workers are ready to serve you.",
        )
        chatNpc(
            neutral,
            "They can cook meals for you and your friends, make tea, serve drinks, greet guests, and " +
                "even take items to and from the bank for you.",
        )
        chatNpc(
            neutral,
            "The more expensive servants will be able to make trips to the bank more quickly. Some " +
                "of them can also go to the sawmill to change logs to planks for you.",
        )
        chatNpc(
            neutral,
            "Remember, you'll need to keep paying your servant. You pay them once when you hire " +
                "them, and then they'll periodically ask for wages. You can dismiss your servant " +
                "at any time.",
        )
    }

    private suspend fun Dialogue.dismissAtGuild() {
        chatPlayer(neutral, "I'd like to dismiss my servant, please.")
        chatNpc(quiz, "Oh dear, are you sure?")
        val dismiss =
            choice2(
                "Yes, I want to dismiss my servant.",
                true,
                "No, I'll keep my servant for now.",
                false,
            )
        if (!dismiss) {
            chatPlayer(neutral, "No, I'll keep my servant for now.")
            return
        }
        chatPlayer(neutral, "Yes, I want to dismiss my servant.")
        servants.fire(player)
        chatNpc(neutral, "Very well, you no longer have a servant.")
    }

    private suspend fun Dialogue.canIHire() {
        chatPlayer(quiz, "Can I hire a servant?")
        when {
            HouseLocation.of(player.houseLocation) == null ->
                chatNpc(
                    neutral,
                    "Do you even own a house? These are strictly domestic servants; they won't " +
                        "follow you around the world!",
                )
            !servants.hasServantRooms(player) -> {
                chatNpc(
                    neutral,
                    "First you'll need to make sure you have a servant's room. A servant will " +
                        "automatically take the second-best bedroom, leaving the best for " +
                        "yourself, of course! So you will need to build two bedrooms in your house.",
                )
            }
            player.servantType() != null ->
                chatNpc(
                    neutral,
                    "According to our records, one of our people is already working for you. If " +
                        "you want to hire a different one you will have to dismiss them.",
                )
            else ->
                chatNpc(
                    happy,
                    "Certainly! We have a number of servants here now looking for work. Why not " +
                        "have a chat to them and see which one you would like to hire?",
                )
        }
    }

    private suspend fun Dialogue.interview(type: ServantType) {
        chatNpc(neutral, say(type.greeting))
        when (
            choice3(
                "What can you do?",
                1,
                "Tell me about your previous jobs",
                2,
                "You're hired!",
                3,
            )
        ) {
            1 -> {
                chatPlayer(quiz, "What can you do?")
                type.whatCanYouDo.forEach { chatNpc(neutral, say(it)) }
            }
            2 -> {
                chatPlayer(quiz, "Tell me about your previous jobs.")
                type.previousJobs.forEach { chatNpc(neutral, say(it)) }
            }
            3 -> hire(type)
        }
    }

    private suspend fun Dialogue.hire(type: ServantType) {
        when {
            player.baseConstructionLvl < type.level -> {
                if (type.playerHires) {
                    chatPlayer(happy, "You're hired!")
                }
                chatNpc(angry, say(type.tooLow))
            }
            player.servantType() != null -> mesbox("You already have a servant.")
            !servants.hasServantRooms(player) ->
                mesbox("You need a second bedroom with a bed for your servant to sleep in.")
            access.inv.count(COINS) < type.fee -> {
                chatPlayer(
                    quiz,
                    "You're hired... well, I don't have the money on me, but can I owe you? I'm " +
                        "good for it, honest.",
                )
                chatNpc(neutral, say(type.noMoney))
            }
            else -> {
                if (!access.invDel(access.inv, COINS, count = type.fee, strict = true).success) {
                    return
                }
                if (type.playerHires) {
                    chatPlayer(happy, "You're hired!")
                }
                servants.hire(player, type)
                chatNpc(happy, say(type.hired))
            }
        }
    }

    /* In the house */

    private suspend fun ProtectedAccess.talkInHouse(npc: Npc, rang: Boolean) {
        val servant = servants.of(player) ?: return
        if (servant.npc !== npc) {
            return
        }
        startDialogue(npc) {
            val lines = servant.type.house
            if (!payIfDue(servant)) {
                return@startDialogue
            }
            if (servant.held.isNotEmpty()) {
                handOver(servant)
                return@startDialogue
            }
            chatNpc(neutral, say(if (rang) lines.rang else lines.yes))
            val last = servant.last
            if (last != null) {
                val repeat =
                    choice2(last.label, true, "Something else...", false, title = "Repeat last task?")
                if (repeat) {
                    repeat(servant, last)
                    return@startDialogue
                }
            }
            mainMenu(servant)
        }
    }

    private suspend fun Dialogue.mainMenu(servant: Servants.Servant) {
        val lines = servant.type.house
        val choice =
            if (servant.type.sawmill) {
                choice5(
                    "Serve...",
                    1,
                    "Go to the bank...",
                    2,
                    "Go to the sawmill...",
                    3,
                    "Greet guests",
                    4,
                    "You're fired",
                    5,
                )
            } else {
                choice4("Serve...", 1, "Go to the bank...", 2, "Greet guests", 4, "You're fired", 5)
            }
        when (choice) {
            1 -> serve(servant)
            2 -> bankMenu(servant)
            3 -> chatNpc(neutral, say(lines.sawmillAsk))
            4 -> {
                chatPlayer(neutral, "Stay at the entrance and greet guests.")
                chatNpc(happy, say(lines.greetGuests))
            }
            5 -> fireInHouse(servant)
        }
    }

    private suspend fun Dialogue.serve(servant: Servants.Servant) {
        val choice = choice4("Tea", 1, "Dinner", 2, "Drinks", 3, "Nothing", 4, title = "Serve...")
        if (choice == 4) {
            return
        }
        // UNVERIFIED: the kitchen and dining room aren't working furniture yet, so the servant
        // answers as the wiki's Butler does without the furniture.
        when (choice) {
            1 -> chatNpc(sad, say("I'm afraid {sir} has no kitchen fit to make tea in."))
            2 ->
                chatNpc(
                    sad,
                    say(
                        "I regret that I cannot make a meal unless {sir} has a dining table for me " +
                            "to serve it on."
                    ),
                )
            3 -> {
                chatPlayer(neutral, "Serve drinks please.")
                chatNpc(
                    sad,
                    say("I cannot serve drinks unless you have a kitchen with an ale barrel, {sir}."),
                )
            }
        }
    }

    private suspend fun Dialogue.bankMenu(servant: Servants.Servant) {
        val lines = servant.type.house
        val fetch =
            choice2(
                "Take something to the bank",
                false,
                "Bring something from the bank",
                true,
                title = "Go to the bank...",
            )
        if (!fetch) {
            chatPlayer(quiz, "Can you take something to the bank for me?")
            chatNpc(neutral, say(lines.takeToBank))
            return
        }
        chatPlayer(quiz, "Can you fetch something from the bank for me?")
        chatNpc(neutral, say(lines.fetch))
        val material = pickMaterial() ?: return
        val count = access.countDialog()
        fetch(servant, material, count)
    }

    private suspend fun Dialogue.pickMaterial(): Material? {
        var page = 0
        while (true) {
            val options = MATERIALS.chunked(PAGE_SIZE)[page]
            val labels = options.map { it.label } + "More..."
            val picked =
                when (labels.size) {
                    4 -> choice4(labels[0], 0, labels[1], 1, labels[2], 2, labels[3], 3)
                    else ->
                        choice5(labels[0], 0, labels[1], 1, labels[2], 2, labels[3], 3, labels[4], 4)
                }
            if (picked < options.size) {
                return options[picked]
            }
            page = (page + 1) % PAGES
        }
    }

    private suspend fun Dialogue.fetch(servant: Servants.Servant, material: Material, requested: Int) {
        val lines = servant.type.house
        if (requested <= 0) {
            return
        }
        val inBank = access.bank.count(material.obj)
        if (inBank == 0) {
            chatNpc(sad, say(lines.noneInBank))
            return
        }
        val count = minOf(requested, servant.type.capacity, inBank)
        if (!access.invDel(access.bank, material.obj, count = count, strict = true).success) {
            return
        }
        servants.depart(player, servant, Errand.Fetch(material.obj, material.label, count))
    }

    private suspend fun Dialogue.repeat(servant: Servants.Servant, errand: Errand) {
        when (errand) {
            is Errand.Fetch -> {
                val material = MATERIALS.firstOrNull { it.obj == errand.obj } ?: return
                fetch(servant, material, errand.count)
            }
            is Errand.Bank -> takeToBank(servant, errand.obj, errand.count)
            is Errand.Sawmill -> sawmill(servant, errand.log, errand.count)
            is Errand.Unnote -> unnote(servant, certOf(errand.obj) ?: return, errand.count)
        }
    }

    private suspend fun Dialogue.fireInHouse(servant: Servants.Servant) {
        val fire = choice2("Yes", true, "No", false, title = "Do you really want to fire your servant?")
        if (!fire) {
            return
        }
        chatPlayer(angry, "You're fired!")
        chatNpc(neutral, say(servant.type.house.fired))
        servants.fire(player)
    }

    /** Asks for the wage when eight trips have been made. False until it is paid. */
    private suspend fun Dialogue.payIfDue(servant: Servants.Servant): Boolean {
        if (player.servantTrips < Servants.TRIPS_PER_PAY) {
            return true
        }
        val type = servant.type
        chatNpc(neutral, say(type.house.payDue))
        val canPay = access.inv.count(COINS) >= type.fee
        val choice =
            if (canPay) {
                choice3(
                    "Okay, here's ${type.feeText} coins.",
                    1,
                    "I'll pay you later.",
                    2,
                    "You're fired!",
                    3,
                )
            } else {
                choice2("I'll pay you later.", 2, "You're fired!", 3)
            }
        when (choice) {
            1 -> {
                if (!access.invDel(access.inv, COINS, count = type.fee, strict = true).success) {
                    return false
                }
                chatPlayer(happy, "Okay, here's ${type.feeText} coins.")
                player.servantTrips = 0
                chatNpc(happy, say(type.house.paid))
                return true
            }
            2 -> chatPlayer(neutral, "I'll pay you later.")
            3 -> {
                chatPlayer(angry, "You're fired!")
                chatNpc(neutral, say(type.house.fired))
                servants.fire(player)
            }
        }
        return false
    }

    private suspend fun Dialogue.handOver(servant: Servants.Servant) {
        chatNpc(happy, say(servant.type.house.returned))
        val iterator = servant.held.listIterator()
        while (iterator.hasNext()) {
            val goods = iterator.next()
            val fits = fits(goods.obj, goods.count)
            if (fits > 0) {
                access.invAdd(access.inv, goods.obj, count = fits, strict = true)
            }
            if (fits >= goods.count) {
                iterator.remove()
            } else {
                iterator.set(goods.copy(count = goods.count - fits))
            }
        }
        if (servant.held.isNotEmpty()) {
            // UNVERIFIED: wording.
            mesbox("Your servant holds on to what you have no room for.")
        }
    }

    private fun Dialogue.fits(obj: String, count: Int): Int {
        val type = objType(obj) ?: return 0
        val inv = access.inv
        if (type.isStackable) {
            return if (inv.count(obj) > 0 || inv.freeSpace() > 0) count else 0
        }
        return minOf(count, inv.freeSpace())
    }

    /* Using items on the servant */

    private suspend fun ProtectedAccess.useOn(npc: Npc, type: ItemServerType) {
        val servant = servants.of(player) ?: return
        if (servant.npc !== npc) {
            return
        }
        val obj = RSCM.getReverseMapping(RSCMType.OBJ, type.id)
        startDialogue(npc) {
            if (!payIfDue(servant)) {
                return@startDialogue
            }
            if (servant.held.isNotEmpty()) {
                handOver(servant)
                return@startDialogue
            }
            useItem(servant, obj, type)
        }
    }

    private suspend fun Dialogue.useItem(servant: Servants.Servant, obj: String, type: ItemServerType) {
        val lines = servant.type.house
        val base = if (type.isCert) access.ocUncert(type) else type
        val baseName = RSCM.getReverseMapping(RSCMType.OBJ, base.id)
        if (BONES.any { baseName.contains(it) }) {
            chatNpc(sad, say(lines.bones))
            return
        }
        val plank = SAWMILL[baseName]
        if (plank != null && servant.type.sawmill) {
            chatNpc(quiz, say(lines.offerSawmill))
            when (choice3("Sawmill", 1, "Bank", 2, "Never mind", 3)) {
                1 -> {
                    val count = access.countDialog()
                    sawmill(servant, obj, count)
                }
                2 -> {
                    val count = access.countDialog()
                    takeToBank(servant, obj, count)
                }
                3 -> chatPlayer(neutral, "Never mind.")
            }
            return
        }
        if (type.isCert) {
            // UNVERIFIED: how the servant offers to un-note an item.
            chatNpc(quiz, say("Shall I take these to the bank, or bring them back un-noted, {sir}?"))
            when (choice3("Bank", 1, "Un-note", 2, "Never mind", 3)) {
                1 -> takeToBank(servant, obj, access.countDialog())
                2 -> unnote(servant, obj, access.countDialog())
                3 -> chatPlayer(neutral, "Never mind.")
            }
            return
        }
        chatNpc(quiz, say(lines.offerBank))
        if (!choice2("Yes", true, "No", false)) {
            chatPlayer(neutral, "No")
            return
        }
        takeToBank(servant, obj, access.countDialog())
    }

    private suspend fun Dialogue.takeToBank(servant: Servants.Servant, obj: String, requested: Int) {
        val type = objType(obj) ?: return
        val count = minOf(requested, access.inv.count(obj), servant.type.capacity)
        if (count <= 0) {
            return
        }
        val base = if (type.isCert) access.ocUncert(type) else type
        val baseObj = RSCM.getReverseMapping(RSCMType.OBJ, base.id)
        if (!access.invDel(access.inv, obj, count = count, strict = true).success) {
            return
        }
        if (!access.invAdd(access.bank, baseObj, count = count, strict = true).success) {
            access.invAdd(access.inv, obj, count = count, strict = false)
            // UNVERIFIED: wording.
            mesbox("Your bank is too full for your servant to deposit that.")
            return
        }
        chatNpc(happy, say(servant.type.house.veryGood))
        servants.depart(player, servant, Errand.Bank(obj, base.name, count))
    }

    private suspend fun Dialogue.sawmill(servant: Servants.Servant, log: String, requested: Int) {
        val type = objType(log) ?: return
        val base = if (type.isCert) access.ocUncert(type) else type
        val baseLog = RSCM.getReverseMapping(RSCMType.OBJ, base.id)
        val (plank, feeEach) = SAWMILL[baseLog] ?: return
        val count = minOf(requested, access.inv.count(log), servant.type.capacity)
        if (count <= 0) {
            return
        }
        val fee = count * feeEach
        chatNpc(neutral, say(servant.type.house.sawmillFee.replace("{fee}", "%,d".format(fee))))
        if (!choice2("Yes", true, "No", false, title = "Convert the planks for $fee coins?")) {
            return
        }
        if (access.inv.count(COINS) < fee) {
            // UNVERIFIED: wording.
            mesbox("You don't have enough coins to pay the sawmill.")
            return
        }
        val paid =
            access.invDel(access.inv, log, count = count, strict = true).success &&
                access.invDel(access.inv, COINS, count = fee, strict = true).success
        if (!paid) {
            return
        }
        chatNpc(happy, say(servant.type.house.veryGood))
        servants.depart(player, servant, Errand.Sawmill(log, plank, base.name, count))
    }

    private suspend fun Dialogue.unnote(servant: Servants.Servant, cert: String, requested: Int) {
        val type = objType(cert) ?: return
        if (!type.isCert) {
            return
        }
        val count = minOf(requested, access.inv.count(cert), servant.type.capacity)
        if (count <= 0) {
            return
        }
        val base = access.ocUncert(type)
        if (!access.invDel(access.inv, cert, count = count, strict = true).success) {
            return
        }
        chatNpc(happy, say(servant.type.house.veryGood))
        val baseObj = RSCM.getReverseMapping(RSCMType.OBJ, base.id)
        servants.depart(player, servant, Errand.Unnote(baseObj, base.name, count))
    }

    private fun certOf(obj: String): String? {
        val type = objType(obj) ?: return null
        if (!type.canCert) {
            return null
        }
        return RSCM.getReverseMapping(RSCMType.OBJ, type.certlink)
    }

    /* Coming back and being called */

    private suspend fun ProtectedAccess.comeBack() {
        // Timers repeat until cleared, and a trip ends once.
        player.clearTimer(Servants.SERVANT_TIMER)
        val servant = servants.of(player) ?: return
        if (!servants.arrive(player, servant)) {
            return
        }
        val npc = servant.npc ?: return
        startDialogue(npc) {
            if (!payIfDue(servant)) {
                return@startDialogue
            }
            handOver(servant)
        }
    }

    private suspend fun ProtectedAccess.callServant() {
        val servant = servants.of(player)
        if (!houses.isInside(player) || houses.house(player) == null) {
            // UNVERIFIED: wording.
            mes("You can only call your servant in your own house.")
            return
        }
        if (servant == null || servant.npc == null && servant.errand == null) {
            mes("You don't have a servant.")
            return
        }
        if (!servants.call(player, servant)) {
            // UNVERIFIED: wording.
            mes("Your servant is busy.")
            return
        }
        val npc = servant.npc ?: return
        talkInHouse(npc, rang = true)
    }

    /* Wording */

    private fun Dialogue.say(line: String): String {
        val male = access.isBodyTypeA()
        return line
            .replace("{sir}", if (male) "sir" else "madam")
            .replace("{Sir}", if (male) "Sir" else "Madam")
            .replace("{he}", if (male) "he" else "she")
            .replace("{level}", player.baseConstructionLvl.toString())
            .replace("{fee}", servants.of(player)?.type?.feeText ?: "")
            .replace("{feeplain}", servants.of(player)?.type?.fee?.toString() ?: "")
    }

    private fun objType(obj: String): ItemServerType? =
        RSCM.getRSCMOrNull(obj, RSCMType.OBJ)?.let { dev.openrune.ServerCacheManager.getItem(it) }

    internal data class Material(val obj: String, val label: String)

    private companion object {
        const val CHIEF_SERVANT = "npc.poh_chief_servant"
        const val CALL_SERVANT = "component.poh_options:call_servant"
        const val COINS = "obj.coins"
        const val PAGE_SIZE = 4

        val BELL_PULLS = (1..3).map { "loc.poh_bellpull_$it" }

        /** What a servant fetches from the bank, in the order of the wiki's menus. */
        val MATERIALS =
            listOf(
                Material("obj.woodplank", "Wooden planks"),
                Material("obj.plank_oak", "Oak planks"),
                Material("obj.plank_teak", "Teak planks"),
                Material("obj.plank_mahogany", "Mahogany planks"),
                Material("obj.softclay", "Soft clay"),
                Material("obj.limestonebrick", "Limestone brick"),
                Material("obj.steel_bar", "Steel bar"),
                Material("obj.cloth", "Cloth"),
                Material("obj.gold_leaf", "Gold leaf"),
                Material("obj.marble_block", "Marble block"),
                Material("obj.poh_magic_crystal", "Magic housing stone"),
            )
        val PAGES = (MATERIALS.size + PAGE_SIZE - 1) / PAGE_SIZE

        /** Logs a servant takes to the sawmill: the plank and the sawmill's fee for each. */
        val SAWMILL =
            mapOf(
                "obj.logs" to ("obj.woodplank" to 100),
                "obj.oak_logs" to ("obj.plank_oak" to 250),
                "obj.teak_logs" to ("obj.plank_teak" to 500),
                "obj.mahogany_logs" to ("obj.plank_mahogany" to 1_500),
            )

        val BONES = listOf("bone")
    }
}
