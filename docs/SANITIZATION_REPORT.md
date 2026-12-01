# Repository preparation and verification report

## Scope

The uploaded Selenova Android project was prepared as a fresh source repository. The original archive is unchanged. This is a repository sanitation/documentation pass, not a certification of application build or runtime behavior.

## Changes

- Excluded 38,199 generated files from build, Gradle, IDE and related cache directories; removed local SDK configuration, Firebase configuration, raw API response samples and upstream-specific funding/contributor automation. Original screenshots were replaced by a consistent ten-slot gallery (five supplied upstream references, five pending cards).
- Kept all 17 Gradle modules, the Gradle wrapper including its JAR, version catalog, Room schema history, Android resources, native source and native dependency archive, and the original GPL-3.0 license.
- Removed hardcoded Gemini key (use Connect Gemini), externalized Last.fm key/secret and embedded Google client keys into optional local/Gradle/environment configuration, and removed fixed Apple Music fallback JWTs. Failed Apple token retrieval now raises an explicit error instead of using an expired embedded fallback. Some previously working remote calls may require authorized configuration or may no longer work. The client-side BuildConfig mechanism is not secure for distributing secret-bearing APKs.
- Removed machine-specific `sdk.dir` from tracked `gradle.properties`; replaced templates and hardened `.gitignore`. Excluded Gemini SharedPreferences file from Android cloud/device-transfer backups.
- Updated README, setup and publishing instructions, GitHub CI workflow and CodeQL build target; disabled upstream contributor automation that rewrote README. Kept upstream acknowledgements and historical source documentation.
- Preserved actual app source and upstream identifiers; did not claim independent authorship of upstream features.

## Verification performed

| Check | Result |
|---|---|
| Included module directories and Gradle scripts | All 17 declared modules present |
| Wrapper and license | Present |
| PNG gallery | All ten linked files exist and decode as PNG |
| Local README links | All checked targets present |
| Known removed credentials | Exact-string scan of retained text passed; common Google API key, JWT, GitHub token, AI key and private-key header patterns also checked |
| Git staging dry run | Confirmed clean source tree stages and representative private paths are ignored; no cache paths, local.properties, Firebase config, APKs or keystores staged |
| Largest retained file | Under 5 MB; below ordinary GitHub per-file size limit |
| XML backup rules | Parse successfully |
| Android compilation, live providers, lint, tests, CI | Not executed in the packaging environment (no Android SDK); must be verified locally |

The above checks are targeted, not a guarantee of zero secrets, license clearance or security. Review every staged file and embedded service configuration before making a repository public. Rotate/revoke credentials you own that appeared in the original archive; contact the owner for third-party credentials. Do not upload the original ZIP. Review the supplied reference screenshots for third-party rights and replace them with your own authorized captures before public use.
