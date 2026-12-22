package org.rsmod.content.skills.construction

import dev.or2.central.account.Rights
import org.rsmod.api.player.output.mes
import org.rsmod.api.script.onCommand
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class ConstructionCheatScript : PluginScript() {
    override fun ScriptContext.startup() {
        onCommand("unlcon") {
            requiredRights = Rights.ADMINISTRATOR
            desc = "Toggle building house rooms and furniture without coins or materials"
            cheat {
                val on = ConstructionCheat.toggle(player)
                player.mes(
                    if (on) {
                        "Unlimited construction is on: coins and materials aren't needed. Level requirements still apply."
                    } else {
                        "Unlimited construction is off: coins and materials are required again."
                    }
                )
            }
        }
    }
}
