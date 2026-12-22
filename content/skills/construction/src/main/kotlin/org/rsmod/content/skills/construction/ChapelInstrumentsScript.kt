package org.rsmod.content.skills.construction

import jakarta.inject.Inject
import org.rsmod.api.repo.world.WorldRepository
import org.rsmod.api.script.onOpLoc1
import org.rsmod.plugin.scripts.PluginScript
import org.rsmod.plugin.scripts.ScriptContext

class ChapelInstrumentsScript @Inject constructor(private val worldRepo: WorldRepository) :
    PluginScript() {
    override fun ScriptContext.startup() {
        onOpLoc1("loc.poh_musical_thing_1") {
            anim("seq.human_use_windchimes")
            worldRepo.locAnim(it.loc, "seq.windchimes")
        }
        onOpLoc1("loc.poh_musical_thing_2") {
            anim("seq.human_use_windchimes")
            worldRepo.locAnim(it.loc, "seq.musical_bells")
        }
        onOpLoc1("loc.poh_musical_thing_3") { anim("seq.human_use_chapel_organ") }
    }
}
