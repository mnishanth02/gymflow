$ErrorActionPreference = 'Stop'

function Write-HookOutput {
    param(
        [bool] $Continue = $true,
        [string] $SystemMessage = '',
        [string] $StopReason = ''
    )

    $payload = [ordered]@{
        continue = $Continue
    }

    if (-not [string]::IsNullOrWhiteSpace($SystemMessage)) {
        $payload.systemMessage = $SystemMessage
    }

    if (-not [string]::IsNullOrWhiteSpace($StopReason)) {
        $payload.stopReason = $StopReason
    }

    $payload | ConvertTo-Json -Compress -Depth 10
}

function Read-HookInput {
    if (-not [Console]::IsInputRedirected) {
        return $null
    }

    $raw = [Console]::In.ReadToEnd()
    if ([string]::IsNullOrWhiteSpace($raw)) {
        return $null
    }

    return $raw | ConvertFrom-Json
}

function Get-HookEventName {
    param(
        [object] $HookInput
    )

    if ($null -eq $HookInput) {
        return ''
    }

    foreach ($candidate in @(
        $HookInput.hookEventName,
        $HookInput.eventName,
        $HookInput.hookEvent,
        $HookInput.event,
        $HookInput.hookSpecificInput.hookEventName
    )) {
        if (-not [string]::IsNullOrWhiteSpace([string] $candidate)) {
            return [string] $candidate
        }
    }

    return ''
}

function Get-RepoRoot {
    return [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\..'))
}

function Get-ChangedFiles {
    param(
        [string] $RepoRoot
    )

    $tracked = @(
        git -C $RepoRoot diff --name-only --cached --diff-filter=ACMR 2>$null
        git -C $RepoRoot diff --name-only --diff-filter=ACMR 2>$null
        git -C $RepoRoot ls-files --others --exclude-standard 2>$null
    )

    return $tracked |
        Where-Object { -not [string]::IsNullOrWhiteSpace($_) } |
        ForEach-Object { $_.Trim().Replace('\\', '/') } |
        Sort-Object -Unique
}

function Test-IsImplementationFile {
    param(
        [string] $Path,
        [string] $TrackerRelativePath
    )

    $normalized = $Path.Replace('\\', '/')

    if ([string]::IsNullOrWhiteSpace($normalized)) {
        return $false
    }

    if ($normalized -eq $TrackerRelativePath) {
        return $false
    }

    switch -Wildcard ($normalized) {
        '.idea/*' { return $false }
        '.vscode/*' { return $false }
        '.github/hooks/*' { return $false }
        'scripts/hooks/*' { return $false }
        'docs/impl-plan/*' { return $false }
        'backend/*/target/*' { return $false }
        'backend/*' { return $true }
        'contracts/*' { return $true }
        'infra/seed/*' { return $true }
        'docs/general/backend-build-run-validate-guide.md' { return $true }
        default { return $false }
    }
}

$trackerRelativePath = 'PROGRESS.md'
$repoRoot = Get-RepoRoot
$hookInput = Read-HookInput
$eventName = Get-HookEventName -HookInput $hookInput

switch ($eventName) {
    'SessionStart' {
        Write-HookOutput -Continue $true -SystemMessage (
            "Keep '$trackerRelativePath' updated when implementation-relevant files change. " +
            "Include backend, contracts, infra/seed, and backend validation guide changes that support delivered functionality. " +
            "Exclude IDE settings, hook maintenance, and routine conversational or debugging housekeeping."
        )
        exit 0
    }
    'Stop' {
        $changedFiles = Get-ChangedFiles -RepoRoot $repoRoot
        $implementationFiles = $changedFiles |
            Where-Object { Test-IsImplementationFile -Path $_ -TrackerRelativePath $trackerRelativePath }

        $trackerWasUpdated = $changedFiles -contains $trackerRelativePath

        if ($implementationFiles.Count -gt 0 -and -not $trackerWasUpdated) {
            Write-HookOutput -Continue $false -StopReason (
                "Implementation-relevant changes were detected without updating '$trackerRelativePath'. " +
                "Add or revise the tracker before ending the session. Relevant files: " +
                (($implementationFiles | Select-Object -First 8) -join ', ')
            ) -SystemMessage (
                "Update '$trackerRelativePath' with grouped implementation progress only. " +
                "Do not include IDE churn, hook maintenance, or conversational notes."
            )
            exit 2
        }

        Write-HookOutput -Continue $true
        exit 0
    }
    default {
        Write-HookOutput -Continue $true
        exit 0
    }
}
