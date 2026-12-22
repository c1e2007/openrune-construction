package org.rsmod.content.skills.construction

import org.rsmod.api.player.vars.intVarBit
import org.rsmod.game.entity.Player

/** The servant hired, as the `poh_servant_type` varbit holds it, or 0 for none. */
internal var Player.servantTypeId by intVarBit("varbit.poh_servant_type")

/** Paid trips made since the servant was last paid. */
internal var Player.servantTrips by intVarBit("varbit.poh_servant_pay")

internal fun Player.servantType(): ServantType? = ServantType.of(servantTypeId)

/**
 * The five servants of the Ardougne Domestic Service Agency, with the level, fee, capacity and trip
 * time from the OSRS wiki. [varValue] is the `poh_servant_type` value that hires them: their own
 * copy in the guild hides from a player who hired them. Dialogue follows the wiki transcripts;
 * `{sir}`, `{Sir}` and `{he}` are filled in for the player.
 *
 * The wiki has no in-house transcript for Rick, the Maid or the Cook, so their lines in the house
 * use the Butler's where marked.
 */
internal enum class ServantType(
    val varValue: Int,
    val displayName: String,
    val guildNpc: String,
    val houseNpc: String,
    val level: Int,
    val fee: Int,
    val capacity: Int,
    val tripTicks: Int,
    val sawmill: Boolean,
    val greeting: String,
    val whatCanYouDo: List<String>,
    val previousJobs: List<String>,
    val tooLow: String,
    val noMoney: String,
    val playerHires: Boolean,
    val hired: String,
    val house: HouseLines,
) {
    Rick(
        varValue = 1,
        displayName = "Rick",
        guildNpc = "npc.poh_servant_multi_dogsbody",
        houseNpc = "npc.poh_servant_dogsbody",
        level = 20,
        fee = 500,
        capacity = 6,
        tripTicks = 100,
        sawmill = false,
        greeting = "'Allo mate! Got a job going? Only 500 coins!",
        whatCanYouDo =
            listOf(
                "I'm a great cook, me! I used to work with a rat-catcher, I used to cook for him. " +
                    "There's a dozen different ways you can cook rat!"
            ),
        previousJobs =
            listOf(
                "Well, city warder Bravek once threw a chair at me and yelled at me to get him a " +
                    "hangover cure. So I made it and I think it worked, 'cause then he threw " +
                    "another chair at me and that one hit!"
            ),
        tooLow =
            "Sorry mate, but I'm not allowed to work for anyone without level 20 Construction. " +
                "It's a safety 'azard!",
        noMoney = "Nice try, mate, but I don't start work without cash up front.",
        playerHires = true,
        hired = "Cheers, mate! Look forward to working with you!",
        house = HouseLines.PLAIN,
    ),
    Maid(
        varValue = 3,
        displayName = "Maid",
        guildNpc = "npc.poh_servant_multi_waiter_woman",
        houseNpc = "npc.poh_servant_waiter_woman",
        level = 25,
        fee = 1_000,
        capacity = 10,
        tripTicks = 50,
        sawmill = false,
        greeting =
            "Oh! Please hire me, {sir}! I'm very good, well, I'm not bad, and my fee's only 1000 " +
                "coins.",
        whatCanYouDo =
            listOf(
                "Well, I can, um. I can cook meals and make tea and everything, and I can even take " +
                    "things to and from the bank for you. I won't make any mistakes this time and " +
                    "everything will be fine!"
            ),
        previousJobs =
            listOf(
                "Oh! Oh! I, well, I, er. It wasn't really my fault, I mean, it was, but not really. " +
                    "I mean, how was I to know that that plate was so valuable? It was just lying " +
                    "around and I don't know art, it just looked like a pretty pattern and",
                "I just had to use it because there weren't enough plates. And no one had told me " +
                    "that Dennis was off sick and hadn't fed the dogs so I wasn't expecting them to " +
                    "jump up at me when I was carrying the food and it, it",
                "went all over the place, gravy and potatoes and bits of fine porcelain and I'm so " +
                    "sorry. It won't happen again, I promise.",
            ),
        tooLow =
            "Oh! Oh dear! I'm terribly sorry, {sir}, but I'm not allowed to work for anyone unless " +
                "they have level 25 Construction. If a house is poorly made I might damage it by " +
                "mistake!",
        noMoney = "Oh... I'm terribly sorry, {sir}, but I'd really prefer to be paid before I start work.",
        playerHires = true,
        hired = "Oh! Oh, thank you {sir}, thank you!",
        house = HouseLines.PLAIN,
    ),
    Cook(
        varValue = 5,
        displayName = "Cook",
        guildNpc = "npc.poh_servant_multi_cook_woman",
        houseNpc = "npc.poh_servant_cook_woman",
        level = 30,
        fee = 3_000,
        capacity = 16,
        tripTicks = 28,
        sawmill = true,
        greeting = "You're not aristocracy but I suppose you'd do. Do you want a good cook for 3000 coins?",
        whatCanYouDo =
            listOf(
                "I am the finest cook in all Gielinor! I can also make good time going to the bank " +
                    "or the sawmill."
            ),
        previousJobs =
            listOf(
                "I used to be the cook for the old Duke of Lumbridge. Visiting dignitaries praised " +
                    "me for my fine banquets!",
                "But then someone found a rule that said that only one family could hold that post.",
                "Overnight I was fired and replaced by some fool who can't even bake a cake without " +
                    "help!",
            ),
        tooLow =
            "Hmph! I don't work for just anyone, you know! I refuse to work for someone who's below " +
                "level 30 Construction!",
        noMoney = "Are you having a laugh? No cash up front, no cook.",
        playerHires = true,
        hired = "Alright, {sir}. I can start work immediately.",
        house = HouseLines.PLAIN,
    ),
    Butler(
        varValue = 6,
        displayName = "Butler",
        guildNpc = "npc.poh_servant_multi_maitre_d_man",
        houseNpc = "npc.poh_servant_maitre_d_man",
        level = 40,
        fee = 5_000,
        capacity = 20,
        tripTicks = 20,
        sawmill = true,
        greeting = "Good day, {sir}. Would {sir} care to hire a good butler for 5000 coins?",
        whatCanYouDo =
            listOf(
                "I can fulfill all {sir}'s domestic service needs with efficiency and impeccable " +
                    "manners. I hate to boast, but I can say with confidence that no mortal can make " +
                    "trips to the bank or sawmill faster than I!"
            ),
        previousJobs =
            listOf(
                "From a humble beginning as a dish-washer I have worked my way up through the ranks " +
                    "of domestic service in the households of nobles from Varrock and Ardougne. As a " +
                    "life-long servant I have naturally",
                "suppressed any personality of my own and trained myself never to use the second " +
                    "person when talking to a superior. I have usually worked in the large " +
                    "households of the aristocracy, but now that such a large",
                "number of private persons are building their own houses I decided to offer them my " +
                    "services.",
            ),
        tooLow =
            "I must respectfully decline, {sir}. I offer a very exclusive service and will only work " +
                "for people with over level 40 Construction.",
        noMoney = "I regret that I cannot agree to begin my duties until I have been paid.",
        playerHires = false,
        hired = "Thank you, {sir}. I can start work immediately.",
        house = HouseLines.BUTLER,
    ),
    DemonButler(
        varValue = 8,
        displayName = "Demon butler",
        guildNpc = "npc.poh_servant_multi_demon",
        houseNpc = "npc.poh_servant_demon",
        level = 50,
        fee = 10_000,
        capacity = 26,
        tripTicks = 12,
        sawmill = true,
        greeting =
            "Greetings! I am Alathazdrar, butler to the Demon Lords, and I offer thee my services " +
                "for a mere 10000 coins!",
        whatCanYouDo =
            listOf(
                "I have learned my trade under the leash of some of the harshest masters of the " +
                    "Demon Dimensions. I can cook to satisfy the most infernal stomachs, and fly on " +
                    "wings of flame to deposit thine items in the bank or bring",
                "planks from the sawmill in seconds.",
            ),
        previousJobs =
            listOf(
                "For millennia I have served and waited on the mighty Demon Lords of the Infernal " +
                    "Dimensions. I began as a humble footman in the household of Lord Thammaron, and " +
                    "for several centuries I was the private valet to",
                "Delrith. I have also worked in the Grim Underworld, escorting the souls of the dead " +
                    "to their final abodes. But the incessant shadows and hellfire weary me, so I " +
                    "have come to serve mortal masters in the realms of light.",
            ),
        tooLow =
            "You, a mere mortal with level {level} Construction, wish to employ ME, butler to Great " +
                "Ones of the Outer Darkness? Ha ha ha! I refuse to work for anyone below level 50 " +
                "Construction.",
        noMoney = "I regret, Master, that I must insist on payment up front.",
        playerHires = true,
        hired = "I shall devote my every art to thy service, my Master.",
        house = HouseLines.DEMON,
    );

    val feeText: String
        get() = "%,d".format(fee)

    companion object {
        fun of(varValue: Int): ServantType? = entries.firstOrNull { it.varValue == varValue }
    }
}

/** What a servant says at work in the house. */
internal data class HouseLines(
    val yes: String,
    val rang: String,
    val fetch: String,
    val returned: String,
    val noneInBank: String,
    val takeToBank: String,
    val sawmillAsk: String,
    val offerBank: String,
    val offerSawmill: String,
    val sawmillFee: String,
    val veryGood: String,
    val greetGuests: String,
    val fired: String,
    val payDue: String,
    val paid: String,
    val bones: String,
) {
    companion object {
        /** From the wiki's Butler transcript. */
        val BUTLER =
            HouseLines(
                yes = "Yes, {sir}?",
                rang = "You rang, {sir}?",
                fetch = "Certainly, {sir}. If {sir} would simply tell me the items {he} requires?",
                returned = "Your goods, {sir}.",
                // UNVERIFIED: the Butler's line for an item missing from the bank.
                noneInBank = "I regret that {sir} has none of those in the bank.",
                takeToBank = "Certainly, {sir}. If {sir} would care to give me the items?",
                sawmillAsk = "Certainly, {sir}. If {sir} would care to give me the logs?",
                offerBank = "Shall I take that to the bank, {sir}?",
                offerSawmill = "Shall I take that to the bank or to the sawmill, {sir}?",
                sawmillFee = "The sawmill's fee would be {fee}, {sir}.",
                veryGood = "Very good, {sir}.",
                greetGuests = "Very good, {sir}.",
                fired = "Very well, {sir}.",
                payDue = "If you do not pay me I will have to give you my notice, {sir}. My fee is {feeplain} coins.",
                paid = "Thank you {sir}.",
                // UNVERIFIED: the Butler's line for bones.
                bones = "I regret that I cannot take bones to the bank, {sir}.",
            )

        /** From the wiki's Demon butler transcript, with the Butler's where it has none. */
        val DEMON =
            BUTLER.copy(
                fetch = "What item dost thou desire, Master?",
                returned = "Master, I have returned with what you asked me to retrieve.",
                noneInBank =
                    "My lord, I cannot conjure items out of the air. You do not have any of those " +
                        "items in your bank!",
                takeToBank =
                    "Give any item to me, and I shall take it swiftly to the bank where it will be " +
                        "safe from thieves and harm.",
                sawmillAsk = "Give me some logs and I will bound to the sawmill in mighty demonic strides!",
                greetGuests = "Yes, Master. I shall spread the aura of thy hospitality to all visitors!",
                fired = "If thou hast no further need of my service, I shall find some mortal more deserving!",
                payDue =
                    "Master, if thou desirest my continued service, thou must render unto me the " +
                        "{fee} coins that are due me!",
                paid = "Thank you, Master. Thou hast my unfailing service.",
                bones =
                    "Bones are a tool of prayer, and demonic magic prevents me from touching them, " +
                        "my Lord.",
            )

        // UNVERIFIED: the wiki has no in-house transcript for Rick, the Maid or the Cook.
        val PLAIN =
            BUTLER.copy(
                fetch = "What would you like me to fetch?",
                takeToBank = "Give me whatever you want taken to the bank.",
                sawmillAsk = "Give me the logs you want made into planks.",
                offerBank = "Shall I take that to the bank?",
                offerSawmill = "Shall I take that to the bank or to the sawmill?",
                sawmillFee = "The sawmill's fee would be {fee}.",
                veryGood = "Right away.",
                greetGuests = "Right away.",
                fired = "Fair enough.",
                payDue = "If you want me to keep working, I'll need my {fee} coins.",
                paid = "Thanks!",
                bones = "I'm not taking bones to the bank.",
            )
    }
}
