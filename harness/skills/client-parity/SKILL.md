---
name: client-parity
description: Compare and synchronize DoglyadAI iOS and Android behavior, contracts, localization, states and tests after a mobile change, or when asked to check client parity.
---

# Check and synchronize the mobile clients

The clients live in `client/ios/` and `client/android/`. Read the relevant shared
instructions and `client/parity.json`. That matrix records deliberate platform
differences and verification limits. Client setup is documented in `client/android/README.md`.

Run `make check-client-parity` to detect contract drift and changes since the last
source review. A passing declaration check does not establish equivalent behavior.
Use `python3 tools/client_structure.py --report build/client-structure.json` to inventory missing counterparts and different folders. iOS `Protocol` maps to Android `Interface` only for project-owned declarations. This suffix difference does not excuse missing members or behavior. iOS folders use PascalCase, and corresponding Android folders use lowercase, including `DoglyadAI` to `doglyadai`. Both clients use PascalCase source filenames. The inventory converts only the expected Android directory segments to lowercase. Gradle module identifiers retain the shared `DoglyadAI` prefix through explicit `projectDir` mappings.
During implementation, `python3 tools/client_parity.py --contracts-only` checks
declarations without requiring a current review baseline.

For each changed feature, compare the clinician's path through both clients:

* inputs, defaults, validation, server limits and backend-supplied text;
* module Arguments and callbacks, root ownership and navigation;
* state transitions, cancellation, stale results, retained edits and retry scope;
* persistence ordering, generation identity and previous response versions;
* feature access, provider evidence and exact payment/plan matching;
* controls, loading appearance, error delivery and test identifiers.

Read implementations and tests, not only type names. Follow changed contracts
into repositories, backend models and both localization catalogs. Update the
other client when the intended behavior is shared. Keep platform adapters separate
where Android and Apple capabilities differ. Do not invent a Google Play provider,
local Android inference engine or credentials to make a comparison pass.

Treat source inventory findings individually. Kotlin extension receivers retain
their method names; generated data-class `copy` corresponds to Swift `copyWith`.
SwiftUI protocol entry points and Android lifecycle/window adapters do not need
empty forwarding types merely to make a filename check pass. Explain each actual
platform exception and keep common responsibilities in corresponding folders.
Compare design tokens, component inputs, material surfaces, animation policy and
outgoing state snapshots as well as static layouts. Full-module Preview variants
belong in the capture catalog; component-only variants remain in the IDE.

Add behavior tests for a changed invariant. Run the affected native build and
tests. Android checks are documented in `test/android/README.md`; iOS uses
`build-verify` and the existing regression workflow. Keep Android evidence separate
from iOS screenshots. Do not publish Figma or report a device/payment flow passed
from JVM tests, previews, matching files or a successful build.

Update the matrix with exact remaining differences and verification limits.
After reviewing the final source changes, record their hashes with
`python3 tools/client_parity.py --record-review`, then rerun
`make check-client-parity`. Recording hashes only acknowledges source review. It
must not change a partial/manual scenario into a passed scenario.

Report synchronized behavior, intentional platform differences, checks actually
run, and unresolved mismatches. Do not commit, deploy or publish unless requested.
