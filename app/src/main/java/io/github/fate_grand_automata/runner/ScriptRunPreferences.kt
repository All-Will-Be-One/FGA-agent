package io.github.fate_grand_automata.runner

import io.github.fga.automation.AppleType
import io.github.fate_grand_automata.scripts.enums.GameServer
import io.github.fate_grand_automata.scripts.enums.RefillResourceEnum
import io.github.fate_grand_automata.scripts.prefs.IBattleConfig
import io.github.fate_grand_automata.scripts.modules.AgentPartyGate
import io.github.fate_grand_automata.scripts.prefs.IPerServerConfigPrefs
import io.github.fate_grand_automata.scripts.prefs.IPreferences
import io.github.fate_grand_automata.scripts.prefs.ISupportPreferences
import io.github.fate_grand_automata.scripts.decision.NativeBattleDecisionProvider
import io.github.fate_grand_automata.scripts.decision.DisabledNativeBattleDecisionProvider

/** Bound per ScriptComponent so native decisions never read a transient UI preference value. */
class ScriptRunPreferences(
    val prefs: IPreferences,
    val decisionProvider: NativeBattleDecisionProvider = DisabledNativeBattleDecisionProvider,
    val useUpstreamShizukuGestures: Boolean = false
) {
    companion object {
        fun automation(original: IPreferences, validated: ValidatedBattleRun,
                       decisionProvider: NativeBattleDecisionProvider = DisabledNativeBattleDecisionProvider): ScriptRunPreferences {
            val request = validated.request
            require(decisionProvider.enabled == (request.decisionMode == "smart")) { "Decision mode and native provider do not match" }
            val partyPlan = validated.config.ownPartyPlan.toList()
            val sourceSupport = validated.config.support
            val maxAppend = sourceSupport.appendMaxSlots.toSet()
            val unlockedAppend = sourceSupport.appendUnlockedSlots.toSet()
            val fixedSupport = object : ISupportPreferences by sourceSupport {
                override val appendMaxSlots = maxAppend
                override val appendUnlockedSlots = unlockedAppend
            }
            val fixedConfig = object : IBattleConfig by validated.config {
                override val id = request.configId
                override val server = request.server
                override val agentManagesParty = true
                override val party = AgentPartyGate.RESERVED_INDEX
                override val ownPartyPlan = partyPlan
                override val support = fixedSupport
                override var skillCommand: String
                    get() = validated.skillCommand
                    set(@Suppress("UNUSED_PARAMETER") value) = error("Automation skill command is frozen")
            }
            val fixedServer = AutomationServerPreferences(request)
            return ScriptRunPreferences(object : IPreferences by original {
                override var gameServer: GameServer
                    get() = request.server
                    set(value) { require(value == request.server) { "Automation server is frozen" } }
                override var selectedServerConfigPref: IPerServerConfigPrefs
                    get() = fixedServer
                    set(value) { require(value === fixedServer) { "Automation server preferences are frozen" } }
                override var selectedBattleConfig: IBattleConfig
                    get() = fixedConfig
                    set(value) { require(value === fixedConfig) { "Automation configuration is frozen" } }
                override val battleConfigs = listOf(fixedConfig)
                override val boostItemSelectionMode = 0 // Existing native Enabled.Skip: never consume an item.
                override val withdrawEnabled = false
                override var stopAfterThisRun = false
                override fun getPerServerConfigPref(server: GameServer): IPerServerConfigPrefs {
                    require(server.simple == request.server.simple) { "Automation server is frozen" }
                    return fixedServer
                }
                override fun forBattleConfig(id: String): IBattleConfig {
                    require(id == request.configId) { "Automation configuration is frozen" }
                    return fixedConfig
                }
            }, decisionProvider)
        }
    }
}

private class AutomationServerPreferences(private val request: BattleRunRequest) : IPerServerConfigPrefs {
    override val server = request.server
    override var selectedAutoSkillKey = request.configId
    private val budget = request.appleBudget
    private val apple = when (budget?.type) {
        AppleType.Copper -> RefillResourceEnum.Copper
        AppleType.Blue -> RefillResourceEnum.Bronze // upstream names its blue apple Bronze
        AppleType.Silver -> RefillResourceEnum.Silver
        AppleType.Gold -> RefillResourceEnum.Gold
        null -> null
    }
    override var rainbowApple = 0
    override var goldApple = budget?.takeIf { it.type == AppleType.Gold }?.count ?: 0
    override var silverApple = budget?.takeIf { it.type == AppleType.Silver }?.count ?: 0
    override var blueApple = budget?.takeIf { it.type == AppleType.Blue }?.count ?: 0
    override var copperApple = budget?.takeIf { it.type == AppleType.Copper }?.count ?: 0
    override var currentAppleCount = budget?.count ?: 0
        set(value) { require(value in 0..field); field = value }
    override var selectedApple = apple ?: RefillResourceEnum.Copper
    override var waitForAPRegen: Boolean
        get() = false
        set(value) { require(!value) { "Automation cannot wait for AP" } }
    override val resources = listOfNotNull(apple)
    override fun updateResources(resources: Set<RefillResourceEnum>) {
        require(resources == this.resources.toSet()) { "Task apple type is frozen" }
    }
    override var shouldLimitRuns = true
    override var limitRuns = if (request.limits.shouldLimitRuns) request.limits.limitRuns else 1
        set(value) { require(value <= maxOf(1, request.limits.limitRuns)) { "Automation run limit cannot increase" }; field = value }
    override var shouldLimitMats = request.limits.shouldLimitMaterials
    override var limitMats = if (request.limits.shouldLimitMaterials) request.limits.limitMaterials else 1
        set(value) { require(value <= maxOf(1, request.limits.limitMaterials)) { "Automation material limit cannot increase" }; field = value }
    override var shouldLimitCEs = request.limits.shouldLimitCEs
    override var limitCEs = if (request.limits.shouldLimitCEs) request.limits.limitCEs else 1
        set(value) { require(value <= maxOf(1, request.limits.limitCEs)) { "Automation CE limit cannot increase" }; field = value }
}
