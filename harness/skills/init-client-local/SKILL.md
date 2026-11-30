---
name: init-client-local
description: Prepare DoglyadAI iOS and Android for a local backend run with make init-client-local. Use when asked to refresh the Mac network address in both local client configurations.
---

# Prepare both mobile clients for a local run

Run `make init-client-local` from the repository root. It reads the IPv4 address
of `en0` and updates only `BASE_URL` in these existing files:

* `client/ios/Config/Config.Local.xcconfig`
* `client/android/config/local.properties`

The shared backend address is `http://<en0 IPv4>:8000`. iOS stores the URL as
`http:/$()/...` because xcconfig treats `//` as a comment. Android stores ordinary
`http://...`. Preserve all other values, especially `APP_CHECK_DEBUG_TOKEN`.
The command prints only the resulting address, never the full configuration.

If the address or a required file is missing, report the error instead of
inventing configuration. Both files must contain exactly one BASE_URL assignment;
validation occurs before writes. Do not edit Development, Production or Firebase.

Verify the two BASE_URL values without printing secrets. Report the shared URL
and the local launch selections: `DoglyadAI-Debug-Local` in Xcode, or `localDebug`
and `DoglyadAI-Debug-Local` in Android Studio. An ordinary local launch preserves
data; do not select Local-Clean merely to refresh the address.

This is the narrow configuration-write exception in
[common rules](../../instructions/common.md). Do not start backend services or
perform a client build solely to refresh the address.
