plugins {
    id("base-conventions")
    id("game-cache-test-conventions")
    id("integration-test-suite")
}

dependencies {
    implementation(projects.api.combat.combatCommons)
    implementation(projects.api.combat.combatManager)
    implementation(projects.api.combat.combatWeapon)
    implementation(projects.api.config)
    implementation(projects.api.death)
    implementation(projects.api.generated)
    implementation(projects.api.invtx)
    implementation(projects.api.npc)
    implementation(projects.api.mechanics.toxins)
    implementation(projects.api.player)
    implementation(projects.api.pluginCommons)
    implementation(projects.api.registry)
    implementation(projects.api.repo)
    implementation(projects.api.spells)
    implementation(projects.api.spellsAutocast)
    implementation(projects.api.stats.xpmod)
    implementation(projects.content.interfaces.emotes)
    implementation(projects.content.other.pets)
    implementation(projects.content.quest)
    implementation(projects.engine.map)
    integrationImplementation(projects.api.registry)
}
