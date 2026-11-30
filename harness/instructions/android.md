# DoglyadAI Android rules

The Android client lives in `client/android/`. Kotlin is its primary language.
Use Jetpack Compose and preserve the iOS MVVM architecture, domain names,
module responsibilities, API contracts and clinician workflows.

## Structure

* Use lowercase for project-owned Android directories, including module folders,
  source folders, `config/` and `firebase/`. Concatenate multiword source-folder
  names, for example `viewmodel`, `scanspeech` and `usersettings`.
  Kotlin source filenames use PascalCase and match their declarations, for
  example `history/viewmodel/HistoryViewModel.kt`.
* Preserve tool-defined names such as `src/androidTest`, `AndroidManifest.xml`,
  `build.gradle.kts` and `settings.gradle.kts`. Android resources retain their
  required directory names and lowercase filenames such as `montserrat_bold.ttf`.
  Generated files and upstream source internals retain their tool or vendor conventions.
* Gradle module identifiers retain their shared PascalCase names, such as
  `:DoglyadAIUI`. `settings.gradle.kts` maps them to lowercase directories through
  `projectDir`, for example `doglyadaiui/`. Package declarations remain lowercase.
* Own Kotlin packages use `com.medical.doglyad.ai` as their base. The application
  namespace uses that base; reusable module namespaces append `.ui`, `.network`,
  `.database`, `.camera`, `.speech` or `.neuralmodel`. Source roots use
  `src/<sourceSet>/kotlin/com/medical/doglyad/ai/`. Test packages use `.tests`.
  Preserve upstream dependency packages. Flavor application IDs remain separately
  declared in Gradle, including `.local` and `.development`.
* `DoglyadAI` owns `domain/`, repositories, initialization, routing and feature modules.
* Reusable modules mirror the iOS targets: `DoglyadAIUI`, `DoglyadAINetwork`,
  `DoglyadAIDatabase`, `DoglyadAICamera`, `DoglyadAISpeech`, `DoglyadAINeuralModel`.
* Name every project-owned Kotlin interface with the literal `Interface` suffix, including state interfaces. The iOS counterpart retains `Protocol`: `ScanSpeechStateProtocol` maps to `ScanSpeechStateInterface`. Keep the shared stem, methods and responsibility aligned. Preserve upstream interfaces from Android and vendor packages unchanged.
* Each feature has `FeatureArguments`, `FeatureScreen` or `FeatureBottomSheet`,
  its presentation function and `viewmodel/FeatureViewModel.kt`. Keep state classes
  in `viewmodel/state/`. Keep one top-level type per file and name it after the type, including private helpers. Nested types stay with their owner, matching iOS.
* Use the Kotlin packages from the author's DependencyInitializer, Handler and
  Router repositories as Git submodules under `client/android/dependencies/`.
  `.gitmodules` stores their URLs; Git links pin exact revisions. The application
  uses Gradle `includeBuild` for each repository's `kotlin/` build. Run
  `git submodule update --init --recursive` after checkout; do not follow remote
  branches automatically. Preserve upstream source and build files. Update a
  dependency by reviewing its upstream revision and recording the new Git link.
  Formatting excludes the entire dependency trees, including Gradle files.
  The host sets one AGP version for included Android builds through its Gradle
  init script; upstream plugin files remain unchanged. SDK configuration comes
  from the environment or the host local.properties, without writing into submodules.

## Behavior

* Follow the shared design rules. Compose visible controls belong in DoglyadAIUI.
  Keep Montserrat, colors and component roles aligned with iOS. Native camera,
  photo picker, date picker and web content use framework adapters.
* Camera controllers use the same `DCameraSessionState` cases as iOS: loading,
  running, capturing, stopped and failed. Kotlin's sealed class carries the failure
  cause, corresponding to Swift's associated enum value. Keep the state read-only;
  do not publish parallel lifecycle booleans. `DDeviceCameraController` owns CameraX
  and `DSimulatorCameraController` supplies deterministic debug images. Start native
  work only through `startSession`, discard callbacks from stopped sessions, and
  return capture errors through `Result` so the module can retry and show L10N text.
* `PhotoViewZoomableImage` owns native photo rendering and gesture geometry,
  matching the iOS feature. Keep its bitmap rendering in that feature and use
  `DTheme` for corner dimensions and `DImageAnnotationMarker` for remark controls.
  Do not introduce Android-only `DPhoto` or duplicate remark-point models.
* `DBottomSheet` has external `s8` padding on all sides and rounds all four outer
  corners with `adaptiveCornerRadius`. Limit maximum height below the status bar so the upper sheet edge stays visible. Keep status/navigation safe insets and
  the toolbar/footer's separate inner shapes. `DThemeWrapperModifier` reads the
  bottom-left screen radius from native window insets on API 31+, converts pixels
  to dp and uses zero when unavailable; `DSize` enforces the `s16` minimum for
  adaptive component corners. Figma device masks are separate capture geometry.
* Preserve required native UI inputs: `DBottomSheet.onDismiss` supplies the close action that SwiftUI obtains from its environment; `DTextField.onSubmit` forwards native IME actions that SwiftUI receives through `.onSubmit`. Selected semantics on `DCard` and `DTextButton` correspond to iOS accessibility selection traits. Kotlin `object DToolbarButton` owns nested `Style` and `Content` because a composable function cannot own nested types. These adapters must not change shared behavior.
* Use immutable feature-specific state classes and `StateFlow`. Publish a new
  snapshot through `emit`. Kotlin data classes use `copy` as the counterpart of
  Swift `copyWith`. Equality includes the concrete phase and stored values.
* `DStateViewModel.emit` and `animate` own the animation policy: `DAnimation.default`
  is 350 ms with ease-in-out timing. Equal states do not publish or change that
  policy; construction starts without animation. Views declare transitions through
  DoglyadAIUI and render the immutable snapshot supplied by animated content.
  Preserve stable root/page keys, input controllers and form identity during transitions.
* `DMaterial` adapts SwiftUI materials through pinned Haze/CupertinoMaterials inside
  DoglyadAIUI. Share that adapter across screen/sheet toolbars, footers, section
  headers and material controls; do not replace these surfaces with translucent
  color fills. Keep light/dark tint calibration in the adapter. The root scope
  captures complete screens for cross-window sheet backdrops; each screen/sheet
  uses a separate inner scope for its content and panels. A blur sheet includes its rendered
  background in the inner source, so toolbar/footer materials sample the composed sheet.
  `dMaterial.isLayered` adapts this nested native-material composition inside the design system. Never capture a surface
  into its own backdrop. Apply the sheet material to its moving content bounds,
  inside the dialog. Missing backdrops and unsupported devices use an opaque
  fallback. Preserve native safe insets and rounded shapes. Android approximates
  Apple's private material renderer; compare actual captures and do not claim
  pixel identity across OS versions. Keep SDK blur configuration out of features.
* Constructors assign dependencies and initial state. Start work through lifecycle
  methods. Cancel module-owned work when its presentation disappears. Root-owned
  generation and payment reconciliation may outlive a screen.
* Share root data through getters, callbacks and observation closures passed explicitly
  to the feature view-model constructor.
  Do not inject root view models into feature view models or exchange module models.
  `DModuleViewModel` owns the common subscription snapshot and observation. Establish
  one observation before module initialization, cancel it on disappearance, and
  restore it on reappearance. Keep navigation and access decisions in `Coordinator`.
  Do not duplicate this shared observation in individual modules.
* `FeatureArguments` contains only that module's route inputs and callbacks, as on
  iOS. Do not put shared dependencies in a general `ModuleArguments` wrapper.
  Entry `Screen`/`BottomSheet` functions read `DependencyContainer`, `DRouter`,
  `DMessager` and root view models from their typed `CompositionLocal` providers,
  then pass dependencies and required callbacks explicitly to the feature view-model
  constructor. Root instances stay in the view composition. `DModuleViewModel`
  takes explicit container/router, subscription getters/observation/update,
  settings getter and refresh action, matching iOS. Android's `DModuleStoreRegistry`
  remains owned by `DRouterViewModel` and is passed only to `RouterBuilder`.
* Every repository operation uses `suspend` and propagates failures. Repositories
  retain immutable dependencies. Keep mutable operations in their owning view models.
* Use DoglyadAINetwork for application HTTP and DoglyadAIDatabase for persistence.
  Local data are encrypted with Android Keystore and replaced atomically. Exclude
  them from Android backup. Keep billing identity separate from clinical reset.
* Initialization uses `stepsTier1` through `stepsTier6`, matching iOS. Name each
  initialization closure's process parameter `process`, never `p`.
* `stepsTier2` mirrors the iOS Local-Clean step between Tier 1 and Tier 3.
  Only DEBUG, `com.medical.doglyad.ai.local`, development and the explicit
  `--reset-local-data` argument together allow clearing both DDatabase and
  DSecurityDatabase, including pending payment and recovery identity. A failure
  stops initialization before registration. MainActivity consumes the launch extra
  `resetLocalData` only on a fresh launch; Activity restoration must not reset again.
  Shared Android Studio Local and Local-Clean profiles live in `.run/` and use the
  selected `localDebug` Build Variant. Ordinary Storage clear retains billing.
  SDK preferences, permissions and server data remain outside this database reset.
* Preserve form edits across restoration, failure and cancellation. A touched field
  remains touched after the user clears it. Never overwrite a stored draft with an
  initial empty form before its read succeeds. Retry a failed save without inference.
* Firebase/App Check precedes every protected request, including configuration.
  Debug providers belong only to debug dependencies. Release uses Play Integrity.
  Only `localDebug` receives `APP_CHECK_DEBUG_TOKEN` from `config/local.properties`
  through the SDK's `firebase_app_check_debug_token` resource. Keep that value out
  of every Release and every other flavor. E2E uses the same application path;
  do not inject the token into Firebase's internal SharedPreferences from a runner.
  Never disable verification or reuse an iOS Firebase application ID as Android ID.
  Generate SDK string resources from the same selected Firebase configuration.
  Configure App Check even when FirebaseInitProvider already created the default app.
  Use `AnalyticsManager` with the shared iOS event and parameter names. Android
  converts boolean event values to Firebase-supported numeric values. Fixed previews
  suppress lifecycle analytics; offline test containers use a disabled or captured
  event sink. Do not include clinical content, email addresses, payment URLs or keys.
* Application text comes from the backend L10N catalog. Local strings are limited
  to bootstrap errors, mandatory updates and Android system application metadata.
* `PermissionManager` checks camera and microphone before Scan opens their modules.
  `RuntimePermissionController` bridges Activity Result callbacks and retains pending
  requests across Activity recreation. Cancellation must not assign an old dialog's
  result to a new permission. The system photo picker grants selected URI access;
  do not request broad media-library permission for that flow. Its coordinator owns
  native loading, the module owns completion/analytics, and Scan converts images.
* `MainRootViewModel` follows iOS review eligibility: a positive local report count,
  a two-second delay and one request per root instance. Review failures are silent.
  `StoreReviewFactory` reads the current install source before each operation and
  selects RuStore or Google Play review SDK; unknown sources skip the optional prompt.
  Keep actual SDK calls in `utility/review/` and require a resumed Activity. Do not
  send clinical content or infer a submitted rating from SDK completion. Android
  retains routing, messages and module stores separately in `DRouterViewModel`.
  A native photo-picker Preview must capture the real separate system Activity;
  static Compose Canvas cannot render it and must not fabricate a replacement UI.
* Keep speech recognition and transcript parsing separate. Android local parsing
  uses Gemini Nano through ML Kit/AICore. `DNeuralUltrasoundModelFactory` owns model
  selection and delegates SDK availability to the Gemini Nano provider. Create
  the factory during initialization without caching availability. Check again
  before each local operation. Require a ready model and structured-output support;
  unavailability never silently sends a local request to the server. Shared proposal
  validation and reconciliation match iOS. T-one already returns server-parsed
  fields and must not trigger another inference request. Its effective parser is
  server, as on iOS. Apple engines are not Android options. Native speech uses on-device Android `SpeechRecognizer` with an installed model for the requested locale (API 33+). Its availability belongs in `DSpeechFactory`. Do not fall back to the system cloud recognizer. Android confidence levels do not supply the calibrated per-word evidence needed for automatic field application. T-one records 8 kHz mono PCM16LE, with the same 300-second limit as iOS. Retain failed audio for an explicit retry; physical microphone and recognition quality still require device verification.
* WhisperKitAndroid 0.3.3 is pinned as the `dependencies/whisperkit` Git submodule.
  Build its Kotlin/JNI adapter from that source and apply the reviewed patch only
  to generated copies under the speech module's build directory. The patch suppresses
  native transcript logs, replaces model-initialization `exit()` with an error,
  fixes JNI cleanup/error propagation and permits verified offline model reuse.
  Android uses multilingual Whisper base on CPU; iOS keeps its existing Turbo model.
  The archived SDK chooses the language automatically and supplies no calibrated word
  or decoding evidence. Keep its results in the existing explicit field-review flow.
  Restrict availability to ARM64 processes with 4 KB memory pages: bundled legacy
  FFmpeg/tokenizer dependencies still require a rebuild before 16 KB/Google Play delivery.
  `DSpeechFactory` exposes availability. Use the shared preparation/recording states,
  cancel microphone work on dismissal, serialize the SDK's process-global native state,
  and allow Storage to delete only the application's WhisperKit model cache.
  Keep Android's existing default transcriber unchanged; WhisperKit is an explicit choice.
* Speech platform adapters may expose native lifecycle inputs: Android
  `DSpeechControllerInterface.onInterrupted` receives the application's background
  event; iOS handles native interruption events inside its engine adapters.
  `DSpeechAudioMeter` uses a private JVM monitor for `synchronized`, corresponding
  to iOS `NSLock`. Apple audio-file transcription adapters and their diagnostic
  `DSpeechFileTranscriberError` remain iOS-specific evaluation infrastructure.
  Do not add empty Android counterparts merely to match filenames.
* Robokassa checkout uses the existing protected backend and HTTPS browser URL.
  Persist the owner, paymentId and selected plan as BillingPendingPayment before
  the prepared-context callback and browser launch, matching iOS Keychain behavior.
  Restore the exact payment in the root after recreation. Owner-guarded writes and
  compare-and-remove cleanup preserve newer records; a failed comparison cancels
  stale restoration and permits retry. Propagate storage and decoding failures.
  Only the verified matching
  server payment can complete a purchase. Existing access or a browser return is
  insufficient. Google Play Billing is not an alias of Apple or Robokassa.

Format with `make format-android` and verify with `make check-format-android`.
In `.kt` files, put every nonempty function/constructor declaration parameter and
call argument on its own line, including a single argument. Add a trailing comma
and put the closing parenthesis on a separate line. The pinned ktfmt pipeline
uses Kotlin PSI to enforce these breaks. Preserve empty `()`, function-type and
lambda parameter syntax, trailing lambdas, and string contents/interpolations.
Gradle `.kts` files use ordinary ktfmt layout. Exclude upstream sources and local
configuration. See `tools/README.md`.

For every editable module text field, add a full-module focused Preview matching
iOS. Use `DPreviewFocusModifier` to request native focus on the real control.
Native captures must include the system keyboard and actual toolbar; assert the
focused field, IME visibility and available Previous/Next/Done controls before
capture. Keep this separate from IDE rendering, which cannot display a system
IME. Focused variants retain native focus scrolling and do not get a forced
`ScrollEnd` companion. Keep ordinary scrolling previews and their companions.

## Verification

Environment files are `config/local.properties`, `development.properties` and
`production.properties`. They share `ENVIRONMENT` and `BASE_URL`. Local and Development use development,
Production uses production. Use ordinary URL slashes, without xcconfig escaping.
`make init-client-local` updates only Local BASE_URL on both clients from en0.

Update destinations come only from `application.json.update`: `appleUpdateUrl`,
`ruStoreUpdateUrl` and `googlePlayUpdateUrl` are complete HTTPS URLs. The backend
returns all three fields. Android `UpdateConfig` declares only `ruStoreUpdateUrl`
and `googlePlayUpdateUrl`; iOS declares only `appleUpdateUrl`. Ignore the other
platform's fields during decoding; do not duplicate them in client models. Do not embed
store destinations in BuildConfig or assemble them from an application ID.
`StoreFactory` reads Android's current installing package for update and review
selection. RuStore (`ru.vk.store`) and Google Play (`com.android.vending`) have one
Update button; unknown, absent or unreadable installers have separate RuStore and
Google Play buttons. Keep this bootstrap screen usable before L10N is downloaded.
Both clients block initialization only for a higher configured major version.


Use `make build-android-local`, `make test-android` and `make lint-android`.
See `test/android/README.md` for JVM, instrumentation and E2E scopes.
Run `make check-client-parity` after changing mobile contracts or behavior.
Use the `client-parity` skill for semantic comparison and synchronization.
Contract checks and compilation do not prove UI/E2E parity or payment success.
When reporting remaining implementation, distinguish missing code from release
verification. Store installation, provider checkout, physical-device quality and
Firebase delivery checks belong to verification; an unexecuted check alone is
not an implementation defect. The user owns these release checks unless delegated.

Do not edit or commit local `client/android/config/`, `client/android/firebase/`,
`local.properties`, signing keys or generated build directories.
