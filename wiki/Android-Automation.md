# Local Android automation fork

This candidate reuses native AutoBattle/Battle/Caster/Card execution. Base: official FGA v3081, `dca48a0d88edee162ab2d1527d5e662c8f6ac0ca`; native version `3081-0x0001`. Script mode preserves normal FGA policies. Dynamic mode receives explicit external plans from FGOAgent; all skill timing/target/NP/card strategy stays there. New thin adapters live in scripts/decision; Battle has a small external-route/DI seam. Caster, ServantTracker, Card, AutoBattle and libautomata are byte-identical to official v3081. The full fork retains Phase1 app lifecycle/cleanup integration. See [fork versioning and upstream maintenance](Fork-Upstream-Maintenance.md).

## Install and configure separately

The fork applicationId is `io.github.fate_grand_automata.automation` (`.test` for debug). It does not replace official FGA or automatically import its private preferences. Use normal FGA UI to import an exported compatible configuration, set party/support/script/card priorities, select the server and prepare accessibility/screen capture. Automation never grants system consent.

FGO-py Smart/Classic are not native FGA features. FGOAgent's separate replaceable policy module reuses the auto rules/data/readonly recognition; Classic remains unsupported. The host execution profile resolves recipient hints to explicit native target clicks; Android makes no default choice. Compilation and offline tests do not certify device consent or game acceptance; APK installation is separately authorized.

## Local high-level interface

Authority: `APPLICATION_ID.automation`. Only this app's UID and the already-authorized ADB shell UID2000 may invoke ContentProvider.call(method="rpc", arg=JSON). No LAN server, credential or raw touch RPC exists. Unknown operations and fields reject. Do not expose ADB to untrusted networks.

ProtocolVersion1 operations:

| op | fields | result |
| --- | --- | --- |
| capabilities / version | none | package/build/upstream source, process instance, preparation and feature flags |
| configs | none | saved id/name/server/script hash; unresolved server stays null |
| start | requestId,configId,limits{maxRuns,timeoutSeconds,stopOnApEmpty},decisionMode=script\|smart | original durable run identity and Starting/state |
| status | exactly one of runId/requestId | state, quiescent, counters, native outcome/reason |
| pause / resume / stop | requestId,runId | accepted intent/state; not proof of exit |
| events | runId,afterSequence | ordered events, earliest/next sequence, truncation flag |
| decision.next | runId | current stable observation/last receipt, non-consuming |
| decision.submit | runId,planId,battleId,turnId,phase,observationId,action | durable explicit-plan receipt |
| decision.status | runId,planId | retained receipt; unknown effects never replay |

A success envelope is `{ok:true,protocolVersion:1,result:{…}}`; failure is `{ok:false,protocolVersion:1,error:{code,message}}`. Requests are limited64KiB. IDs contain only ASCII letters/digits/underscore/dot/colon/hyphen,1..160 characters.

Only bounded tasks: maxRuns1..100 and timeoutSeconds10..7200. No SQ/refills/command spells/boost/APwait or auto-withdraw. The per-run DI preferences snapshot freezes critical settings even if the UI is edited. Resource/script policy mismatches reject rather than silently executing an alternative policy.

## Lifecycle guarantees and limits

Starting is journaled before side effects. The UI and API share a process-wide reservation. Duplicate requestId with identical payload returns the same run; changed payload conflicts. Pause/resume intent is idempotent and coalesced while retaining identities; stop supersedes pending pause. Coalesced controls retain their IDs without a 256/272 receipt ceiling; redundant pause/resume cannot exhaust stop availability. Task identities are never evicted: at10000 records new starts reject until an explicit future archival mechanism preserves tombstones.

Running/Paused/Stopping are nonquiescent. Control release requires actual native thread termination and accessibility gesture drain. Failed OCR/cache/optional-recording cleanup is diagnostic, not ongoing input; a destroyed-service screenshot close failure is also diagnostic after thread/gesture exit. A missing callback or unclosed continued pointer is not a safe exit; no compensating tap is invented. A late definitive callback can finish cleanup. A new explicit stop can retry known same-process cleanup, but process restart/foreign owner needs reconciliation. Stop acknowledgement is not release.

The total deadline includes queued startup and preparation and becomes a monotonic budget after receipt. Android process death preserves IDs as NeedsAttention/ProcessRestart and never resumes gameplay automatically. Journal corruption or unavailable durable storage rejects execution. Native persistence fsyncs file and parent directory before dispatch.

Native `ExitState.timesRan` is the completed-run count. LimitRuns satisfies a finite count request; APRanOut satisfies an explicit AP request. An AP request reaching its finite run ceiling without APRanOut is not success. WithdrawDisabled means detected defeat, not completed retreat. Other errors/timeouts do not invent defeat or victory. Native log/notify events are diagnostic observations.

Dynamic mode uses external-plan5 with exactly two complete phase requests per turn: skills{actions,delayMillis} then cards{target?,order}. No standalone skill/finish/target or Observe request starts another observation cycle. It exports one app-private PNG at each phase boundary, without a before-Attack parent. Skills execute sequentially through original Caster and cancellable configured waits (default1500ms after each, including last). Original clickAttack supplies its first parsed hand; the adapter converts it without parsing again.

Cards target is a direct click on the existing enemy header plus the original ordinary wait. It omits Caster.selectEnemyTarget's separate info-window-dismiss input because that input overlaps a card on this page; no Back/Attack re-entry or policy re-planning occurs. Explicit order goes to original Caster; original AutoBattle owns animation/next turn/results. Strategy remains entirely external. Completed is only call return, gameEffect unverified.

No effect/scene/known-owner/hand equality proof or observation TTL gates native delivery. Base caller permission, message parameters, single execution ownership, durable IDs and cancellation/resource scope remain. Historical response metadata is readable; new v5 submissions are phase batches. Frame tokens invalidate on release/restart or bounded eviction. Conditional target-dialog detection remains TODO. The external policy supplies its full finite ranking of3..8 distinct card/NP slots; native delivers each candidate once, without choosing substitutes or proving accepted card count.

## Build and update

JDK21, pinned Gradle9.8.2/Kotlin2.4.10/AGP9.4.0, compileSdk37 and build-tools36.0.0. Pure protocol tests: `./gradlew -p automation test`. Upstream native tests: `./gradlew :scripts:test`. Android: `./gradlew :app:testCiUnitTest :app:assembleDebug`. Unit/compile success does not mean live acceptance.

For upstream merges, review the small Battle route and app runner/DI/platform seams; keep new protocol/adapters separate. Compare confirmation/target/NP warning and cleanup contracts, rerun JVM/native/policy replay tests, APK compile and the same acceptance matrix. Do not copy or rewrite native execution to resolve a merge conflict. No publication/production switch is included. Preserve the separate application/configuration and known baseline for rollback.

Configuration discovery reports current metadata, not an execution attestation. v1 start selects configId and limits; it does not carry an expected server/script revision. Do not edit config/server between discovery and start. The actual dispatch configuration is validated/frozen, while atomic revision binding remains outside this candidate.


## Explicit platform lifecycle candidate

The existing UID-protected provider now offers platform.status/prepare/close, platform.shizuku.request, explicit platform.accessibility.enable/disable and platform.capture.permission with a fixed mode. Host ADB invokes the ordinary MainActivity and the same capture launcher; no new exported sensitive Activity or URL scheme is added. Shizuku13.1.5 forwards fixed Android settings/appops Binder commands for this app’s accessibility entry and own-package PROJECT_MEDIA only. It preserves other accessibility services, never watches/re-enables user-disabled access, and does not change battle modules, screenshot providers or native strategy. No custom Shizuku UserService is started: that bootstrap failed inside HyperOS LoadedApk before entering the app’s permission code.

New permission: moe.shizuku.manager.permission.API_V23, with normal explicit Shizuku client consent. This is shell-level access, broader than a technically scoped accessibility permission. The binder-delivery provider is exported but protected by INTERACT_ACROSS_USERS_FULL; that permission is not requested by this app. No root/Sui initialization or pairing is used. PROJECT_MEDIA allow can persist after Shizuku exits: any authorized trial must save and restore the original app/user mode. Installation and actual privilege use require separate disclosure/approval; JVM tests are not device validation.

Stop the owned task and await quiescent before closing platform services. platform.close cancels pending preparation and ignores a late capture result; a later explicit prepare can use the normal system flow again. Never routinely force-stop FGA, which can remove Android16 accessibility authorization.

## Availability remediation (2026-10-23)

Smart DI never reads unused legacy AutoSkill/Spam/card-priority getters. Only enabled limits and selected refill fields are validated; automation defaults to zero refills. A start request may set `limits.appleBudget` to e.g. `{"type":"Gold","count":2}` for this run. Version 1 supports Copper, Blue, Silver and Gold with a cap of 1–999 per task, in smart and script modes. The provider advertises `appleBudgetVersion:1`. AP exhaustion after the budget uses the ordinary APRanOut path. No-boost maps to upstream Enabled.Skip: startQuest calls its Skip coordinate unconditionally after the existing wait, including on pages without a boost chooser. This is inherited behavior, not conditional target/page detection or proof of quest progress.

New start and plan identities/Executing transitions are durable before input. Ordinary events, state snapshots, confirmed completion and optional cleanup retain their true in-memory state when disk logging fails. Stop dispatch never waits for a successful diagnostic write; failure does not fabricate success. Native process instance IDs distinguish a new controller object from a new Android process. Only the one-per-process bridge, with its real runner/gate/owner absent, reconciles older process records as interrupted and closes their external session, preserving IDs/counts and Unconfirmed receipts without replay.

Known configured stops (CE, materials, first-clear, run ceiling, manual support/inventory) retain their reason and count. They are NeedsAttention when the requested target is unmet; only actual native counts or the explicit AP condition can fulfill the target. Unexpected errors remain failures. No additional screen, skill-effect, per-card acceptance or animation timer is introduced.

On the post-battle repeat prompt, FGA settles any tracked run and honors its run limit. Continuing the same quest reuses the previous party, including when automation started mid-battle. New quest starts through the formation screen still verify the reserved preset. Any configured requirements for the newly borrowed support still apply.

### Calculated JP formation (reserve XV)

If `calculatedPartyVersion` is 1, `party.apply` takes a versioned calculated
formation and a replay-checked, fixed NP script in `action`. The target is
always XV, currently on the JP Party Formation screen. It is independent of
`party.rebuild` (which still uses an existing reference preset). Exact public
catalog IDs are used for owned servants and Craft Essences; the CE picker checks
the event filter before the normal list. A normal CE request can use a max-limit-
broken copy when needed, not vice versa.

Poll `party.status` with the same `requestId` until the job is quiescent. A
successful receipt includes the saved configuration ID, native script SHA-256 and
`readyToStart: false`. This action never starts a quest or changes the Mystic
Code. A failed edit can leave an unsaved XV draft; inspect the game before
retrying. Never blindly repeat a lost/ambiguous request after process restart.

### Strict support Append Skills (JP XV)

When `supportAppendMaxVersion=1`, calculated `party.apply` accepts optional
`action.supportAppendMax`: ascending, unique, one-based indices from 1 to 5.
Each listed slot must be **Lv.10**; absence leaves behavior unchanged.
The quiescent successful receipt echoes the installed list. It is bound to the
calculated config ID, not the native script hash. The regular skill and
equipment filters still apply. Only eligible visible candidates are inspected
in the game's Append view; the normal display and same row must be reacquired
before selection. The configured refresh budget is a hard limit; no first-row
or unchecked fallback. Start a guarded config on the support list (or allow
FGA to open it from the quest list), not from an already-started battle. A
guarded configuration only guarantees the stated Lv.10 slots, not arbitrary
minimum levels, exact borrowed CE, or other unconfigured support stats.

The JP bridge also advertises `supportAppendUnlockedVersion=1`.
`action.supportAppendUnlocked` requires Lv.1 or higher in the listed slots
using a visible lit icon; it is echoed in the receipt. It cannot overlap
`supportAppendMax`. It does not recognize arbitrary numeric thresholds.
