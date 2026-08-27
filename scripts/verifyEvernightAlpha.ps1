[CmdletBinding()]
param(
    [string] $ExpectedVersion = "0.2.0-alpha"
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$failures = [System.Collections.Generic.List[string]]::new()

function Read-RepoFile([string] $relativePath) {
    $path = Join-Path $repoRoot $relativePath
    if (-not (Test-Path -LiteralPath $path)) {
        $failures.Add("Missing file: $relativePath")
        return ""
    }
    return Get-Content -LiteralPath $path -Raw
}

function Assert-Contains([string] $relativePath, [string] $pattern, [string] $description) {
    $content = Read-RepoFile $relativePath
    if ($content -notmatch $pattern) {
        $failures.Add($description)
    }
}

function Assert-NotContains([string] $relativePath, [string] $pattern, [string] $description) {
    $content = Read-RepoFile $relativePath
    if ($content -match $pattern) {
        $failures.Add($description)
    }
}

Assert-Contains "app/build.gradle.kts" 'applicationId\s*=\s*"com\.albiyandc\.evernightwallet"' "The app must use the Evernight applicationId."
$versionPattern = 'version-name\s*=\s*"' + [regex]::Escape($ExpectedVersion) + '"'
Assert-Contains "gradle/libs.versions.toml" $versionPattern "The version must be $ExpectedVersion."
Assert-Contains "settings.gradle.kts" 'rootProject\.name\s*=\s*"EvernightWallet"' "The Gradle project must use the Evernight name."
Assert-Contains "app/build.gradle.kts" 'resValue\("string",\s*"app_name",\s*"Evernight Wallet"\)' "Release label must be Evernight Wallet."
Assert-Contains "app/build.gradle.kts" 'resValue\("string",\s*"app_name",\s*"Evernight Wallet Debug"\)' "Debug label must be Evernight Wallet Debug."

Assert-NotContains "app/build.gradle.kts" 'com\.google\.gms\.google-services|com\.google\.firebase\.crashlytics|bundles\.firebase|firebase\.' "The app must not apply or depend on upstream Firebase integration."
Assert-NotContains "buildSrc/build.gradle.kts" 'google\.services\.plugin|firebase\.crashlytics' "Build logic must not resolve upstream Firebase plugins."
Assert-NotContains "feature/poll/impl/build.gradle.kts" 'firebase\.firestore' "The poll module must not depend on Firestore."
Assert-NotContains "temp/legacy-code/build.gradle.kts" 'bundles\.firebase' "Legacy code must not depend on Firebase."
Assert-NotContains "temp/legacy-code/src/main/java/com/ivy/legacy/utils/FirebaseExt.kt" 'com\.google\.firebase|FirebaseCrashlytics' "Crash reporting must be local-only."
Assert-NotContains "feature/poll/impl/src/main/java/com/ivy/poll/impl/data/PollRepositoryImpl.kt" 'com\.google\.firebase|Firebase\.firestore|firestore' "The expired poll must not call Firestore."

$googleServicesPath = Join-Path $repoRoot "app/google-services.json"
if (Test-Path -LiteralPath $googleServicesPath) {
    $failures.Add("Tracked upstream Google Services configuration must be removed.")
}

Assert-Contains ".gitignore" '(?m)^\*\.jks\s*$' "JKS files must be ignored."
Assert-Contains ".gitignore" '(?m)^\*\.keystore\s*$' "Keystore files must be ignored."
Assert-Contains ".gitignore" '(?m)^google-services\.json\s*$' "Google Services configuration must be ignored."
Assert-Contains ".gitignore" '(?m)^google-play-console-user\.json\s*$' "Play credentials must be ignored."
Assert-Contains "app/build.gradle.kts" 'SIGNING_KEYSTORE_PATH' "Release signing must use an external keystore path."
Assert-Contains "app/build.gradle.kts" 'SIGNING_STORE_PASSWORD' "Release signing must read credentials from the environment."

$dangerousWorkflows = @(
    "internal_release.yml",
    "automatic_release.yml",
    "apk.yml",
    "upgrade-gradle-wrapper.yml",
    "stale.yml",
    "issue_assign.yml",
    "issue_created.yml"
)
foreach ($workflow in $dangerousWorkflows) {
    $workflowPath = Join-Path $repoRoot ".github/workflows/$workflow"
    if (Test-Path -LiteralPath $workflowPath) {
        $failures.Add("Mutating or maintainer-owned workflow must be disabled: $workflow")
    }
    if (-not (Test-Path -LiteralPath (Join-Path $repoRoot ".github/workflows-disabled/$workflow"))) {
        $failures.Add("Disabled workflow copy is missing: $workflow")
    }
}

Assert-Contains "README.md" 'https://github\.com/albiyandc/evernight-wallet' "README must point users to the Evernight repository."
Assert-Contains "CONTRIBUTING.md" 'https://github\.com/albiyandc/evernight-wallet' "Contribution guide must point users to the Evernight repository."
Assert-Contains "feature/releases/src/main/java/com/ivy/releases/ReleasesDataSource.kt" 'albiyandc/evernight-wallet' "In-app release feed must use the Evernight repository."
Assert-Contains "feature/contributors/src/main/java/com/ivy/contributors/IvyWalletRepositoryDataSource.kt" 'albiyandc/evernight-wallet' "In-app contributors feed must use the Evernight repository."
Assert-Contains "shared/ui/core/src/main/java/com/ivy/ui/component/OpenSourceCard.kt" 'albiyandc/evernight-wallet' "Open-source card must use the Evernight repository."
Assert-Contains "temp/legacy-code/src/main/java/com/ivy/legacy/Constants.kt" 'albiyandc/evernight-wallet/blob/main/TERMS\.md' "Terms link must be owned by the Evernight fork."
Assert-Contains "feature/onboarding/src/main/java/com/ivy/onboarding/steps/OnboardingSplashLogin.kt" 'text\s*=\s*"Evernight Wallet"' "Onboarding must show the Evernight name."
Assert-Contains "temp/legacy-code/src/main/java/com/ivy/legacy/notification/TransactionReminderWorker.kt" 'setContentTitle\("Evernight Wallet"\)' "Notifications must show the Evernight name."

if ($failures.Count -gt 0) {
    Write-Output "Evernight $ExpectedVersion verification: FAIL"
    $failures | ForEach-Object { Write-Output "- $_" }
    exit 1
}

Write-Output "Evernight $ExpectedVersion verification: PASS"
