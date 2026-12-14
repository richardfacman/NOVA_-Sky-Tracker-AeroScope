# NOVA Engineering Rules & Operational Guidelines

Every AI agent and human contributor working on NOVA must strictly follow these rules:

1. **Task Lifecycle**: Start every task by reading `docs/nova/RULES.md`, `docs/nova/DECISIONS.md`, and `docs/nova/STATUS.md`. End every task by appending a dated log entry to `docs/nova/STATUS.md` recording what changed, files modified, tests run, test results, and open questions.
2. **Branch Discipline**: Work exclusively on branch `nova-dev`. Never run `git push`, never modify remote configurations, and never rewrite git history.
3. **Data Integrity & Honesty**: Never fabricate data. Every external value carries an explicit `DataSource` tag (`LIVE`, `CACHED`, `SIMULATED`, `COMPUTED`) and a `sourceTimestamp`. `SIMULATED` data must be visibly labelled in the UI. No hardcoded fake values may be presented as live telemetry.
4. **Deterministic Math Supremacy**: The LLM is strictly the natural language interface layer. All astronomy, weather, aircraft, satellite, and spatial numbers must be computed by deterministic Kotlin/TypeScript code.
5. **Sensor Uncertainty Guardrails**: If orientation accuracy or sensor confidence is low, display an explicit warning indicator and refuse to draw high-confidence target positions.
6. **Privacy & Locality**: Exact GPS location must never leave the device. Shared or backend data must use coarse geohashes and be opt-in. A user "Delete My Data" action must be implemented.
7. **Secret Isolation**: Never store secrets in source files or the repository. Never print secret values in logs or terminal outputs. Never read `.env.local` or print environment key secrets.
8. **UI Quality & Accessibility**: Every visible UI control must be fully functional, with loading, error, and empty state views, as well as accessibility labels (`contentDescription` / `aria-label`). Temporary placeholders must be recorded in `docs/nova/STATUS.md` under `KNOWN GAPS`.
9. **Localization**: All user-facing text strings must reside in external string resource files (`strings.xml` supporting English `values/` and Bengali `values-bn/`).
10. **Test Verification**: Math and astronomy code must be covered by unit tests using expected values from authoritative astronomical sources (USNO, Meeus, Astronomical Almanac, NASA HORIZONS), never from the code under test.
11. **Build Compliance**: Before completing a task, confirm that Android `./gradlew :app:assembleDebug` and `./gradlew test` pass, and in `aeroscope-ai`, `npm run typecheck`, `npm run lint`, and `npm test` pass. Record any exceptions in `docs/nova/STATUS.md`.
12. **Dependency Registry**: Every new library or dependency must be recorded in `docs/nova/DEPENDENCIES.md` (Name, Version, License, Purpose, Prompt introduced). Prefer permissive licenses (MIT, Apache 2.0, BSD); flag GPL, AGPL, or CC BY-SA for human review.
13. **Blocked / Ambiguity Protocol**: If blocked or uncertain about an architectural decision, write an `OPEN QUESTION` in `docs/nova/STATUS.md` and stop. Do not guess.
14. **PROVENANCE**: An expected value from an external authority (JPL Horizons, USNO, an almanac, SGP4 verification files, published papers) may only come from (a) a file the owner placed in `docs/nova/refs/` or `app/src/test/resources/refs/`, or (b) a response you fetched in this session, with the URL and query recorded next to the value. Never from memory, never produced by the code under test. If you cannot obtain it, mark the test `@Ignore` with the reason `UNVERIFIED` and say so in the final reply.
15. **HONEST SUMMARY**: Never write complete, verified or all requirements met when any test is skipped or ignored, any requirement is only partly done, or anything was not run. Report counts of passed, failed and skipped tests and list every skipped test by name.
16. **NO TOLERANCE EDITS**: Never change a tolerance or an expected value to make a test pass; report the real error instead.
17. **NO NETWORK**: If this environment cannot reach the network, say so; never invent results.
18. **MOCK PROVIDERS**: Mock providers are allowed only in tests and in Demo Mode.
19. **FINAL RESPONSE FORMAT**: Final reply must start with a one-line status: `DONE`, `PARTIAL` or `BLOCKED`.
