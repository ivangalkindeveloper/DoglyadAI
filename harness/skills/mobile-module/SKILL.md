---
name: mobile-module
description: Create corresponding DoglyadAI SwiftUI and Kotlin/Compose modules with matching arguments, states, composition, previews and routes. Use when adding or porting a mobile screen, bottom sheet or navigation module.
---

# Create a mobile module

Create and connect the feature in `client/ios/DoglyadAI` and
`client/android/doglyadai`, following `harness/instructions/ios.md`,
`harness/instructions/android.md` and the `client-parity` skill. When porting an
existing feature, read its complete iOS implementation before editing Android.
Preserve its folder structure, names, arguments, responsibilities and behavior.
Use platform adapters only where the SDK or native UI lifecycle differs.

## Choose the module

Determine the PascalCase feature name, whether navigation presents a screen or bottom sheet, and its incoming data and result callbacks. Arguments may be empty. Follow existing grouping under `client/ios/DoglyadAI/Application/Module/`.

Read `Module/Menu/` for a screen or `Module/Select/SelectNeuralModel/` for a bottom sheet. Read `Application/Application/ViewModel/DModuleViewModel.swift` before constructing a view model; its initializer defines the shared lifecycle dependencies.

## Required structure

Every module contains four types, each in its own file:

- `FeatureScreen` or `FeatureBottomSheet`: accepts `FeatureArguments`, creates the feature view model, and passes it to the presentation view.
- `FeatureArguments`: incoming data and callbacks, conforming to `RouteArgumentsProtocol`; its name does not contain `Screen` or `BottomSheet`.
- `FeatureScreenView` or `FeatureBottomSheetView`: owns the received model through `@StateObject` and injects the same instance with `.environmentObject`.
- `FeatureViewModel`: `@MainActor`, inherits from `DModuleViewModel`, and owns presentation logic and interaction methods.

Descendant views obtain their feature view model only through private `@EnvironmentObject`. Do not pass it to descendant constructors or store it as `@ObservedObject`. Externally owned controllers are distinct from feature view models.

Use `DViewProtocol` and declare its theme directly as `@EnvironmentObject var theme: DTheme`. Other environment objects are private. Views contain properties, initializers, and declarative layout. Move methods into the feature view model; express reusable rendering through separate view types. Framework-adapter exceptions are defined in `harness/instructions/ios.md`.

Arrange public interactions in visible order from the top of the screen to the bottom. Initialization and lifecycle methods come first, private helpers last. The owning view model publishes immutable phase states; presentation views select and render those states under the rules in `harness/instructions/ios.md`.

## Dependencies and communication

Pass the whole `DependencyContainer` when the feature needs its repositories or managers. Root view models use the `RootViewModel` suffix (`{FeatureName}RootViewModel`), for example `ApplicationRootViewModel`. Entry views may read root objects from the environment to supply getter, update, and observation closures to the feature view-model initializer. Never pass or store a root view-model instance in a module view model.

`DModuleViewModel` receives subscription getter, observer, update, neural-settings getter, and request-count callback closures. Preserve reactive changes using cancellable observation closures, as in `ScanScreen` and `ScanViewModel`. Do not bypass these boundaries through the container.

Modules communicate through closures in the destination's `FeatureArguments`, forwarded to its initializer. Do not call or retain another module's view model.

Follow `harness/instructions/design.md` when designing loading, error, form and pagination states and their actions.

## State names

Follow the state composition and phase-name rules in `harness/instructions/ios.md`.
Use `FeatureInitialState` for an initial screen with asynchronous scenarios,
`FeatureDefaultState` for a screen without them, and `FeatureSuccessState` for
requested backend data. A waiting phase ends in `LoadingState`; qualify each
loading scenario when there is more than one, such as `FeatureUploadLoadingState`.
Keep meaningful screen-specific states. Apply these names even to a single-state
module, and keep filenames, previews and tests aligned with their types.

## UI and localization

Build layout from `DoglyadAIUI` components and styling, using SwiftUI for composition. Use design-system shimmer for loading states. Add missing generic primitives to DoglyadAIUI; consult its target-membership instructions in `harness/instructions/architecture.md` when adding files.

Application views shared between modules belong in `client/ios/DoglyadAI/Application/Application/View/`. A view used by one module stays in that module and starts with its feature name. Visual resources come through DoglyadAIUI or the application asset catalog. Networking uses `DoglyadAINetwork`; persistence uses `DoglyadAIDatabase`.

Access backend strings through `L10N` and `L10NKey`. Add English and Russian keys to `backend/main/config/{development,production}/{en,ru}/l10n_application.json` and update `L10NKey`. Use `{featureName}{KeyName}` with the required semantic suffixes; generic buttons use `button`. Local `Localizable.xcstrings` is reserved for bootstrap errors and mandatory major-version updates. Before the first release, migrate server and client keys together without compatibility aliases.

## Android counterpart

Use the same module-relative hierarchy with lowercase folder names under
`client/android/doglyadai/src/main/kotlin/com/medical/doglyad/ai/application/module/`.
Retain PascalCase declaration and Kotlin file names. Own Swift `Protocol`
contracts correspond to Kotlin `Interface` contracts. Upstream Router contracts
retain their original names. Preserve the pinned author's packages.

The entry composable owns the model through the route's ViewModelStore and passes
it to `FeatureScreenView` or `FeatureBottomSheetView`. Descendants read that same
model through a module-specific CompositionLocal. Use immutable concrete states
and `StateFlow`, with `copy` for same-phase changes. Keep observable controllers
and shared fields in the same ownership position as iOS. Collect native lifecycle
state in the model and render the resulting module state in presentation views.

Pass platform context only to an SDK adapter or its composition boundary. CameraX
replaces AVFoundation, Android's system picker replaces PHPicker, and availability
checks remain in the relevant factory. Neither an unavailable SDK nor a failed
operation authorizes a silent remote fallback. Preserve cancellation and reject
late callbacks using the actual operation or observation identity.

Use lowercase Android folders and PascalCase Kotlin filenames, preserving the
iOS folder hierarchy through corresponding lowercase directory names.
Keep Android previews in the corresponding module `preview/` folder and debug source
set. Match full-module scenario names and stable IDs to iOS. Supply explicit
fixtures and prevent startup, persistence, network, microphone or camera work from
replacing a selected preview state. Register real capture evidence through the
Android regression workflow before publishing paired screenshots.

## Navigation and verification

Register the destination in `Application/Application/Router/ScreenType.swift`, `SheetType.swift` or `FullScreenCoverType.swift`, according to its presentation, and handle it exhaustively in `RouterBuilder.swift`. Cast mandatory arguments with `as!` and optional inputs with `as?`, following neighboring routes. Navigate through the coordinator with destination arguments carrying callbacks.

Run `make format-ios`, `make lint-ios`, `make format-android`, `make check-format-android`, and applicable checks from [build-verify](../build-verify/SKILL.md). The synchronized application folder discovers module files automatically; DoglyadAIUI has membership exception lists. Report feature files, navigation registration, and verification. Do not commit or deploy unless requested.

For Android, build the affected variant and run the behavior tests in `test/android`.
Update the explicit parity matrix and route mapping. Compilation, matched names
and preview rendering are separate evidence from functional and visual parity.
