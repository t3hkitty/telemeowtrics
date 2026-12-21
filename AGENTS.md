# Telemeowtrics Agent Rules

Read [docs/decisions.md](docs/decisions.md) before changing architecture, schemas, or onboarding.

## Execution
- Execute live by default (no dry-run modes or preview toggles unless requested).
- Prefer move-over-copy when archiving or reorganizing; verify before clearing staging paths.
- No Docker / containers for app hosting. Run natively via local tools or `systemd`.
- Never commit or print private IPs, SSH keys, tokens, or `.env` secrets.

## Verification
- Run `./gradlew assembleDebug` (or relevant Gradle check) and verify zero hardcoded secrets or telemetry leakage.

## Code & Communication Style
- Lead with direct answers first; keep formatting compact and scannable.
- Put runnable scripts in complete fenced code blocks.
- Preserve all upstream `LICENSE` files and FOSS attributions (`izoreal/OpenlibExtended` AGPL-3.0, `dteviot/WebToEpub` GPL-3.0, `lnreader/lnreader-plugins` MIT, `LagradOst/QuickNovel` GPL-3.0).

## Pay It Forward (For Forks & Future Maintainers)

If you fork this repo, make it your own! A few small favors help whoever picks it up next:

- **Keep the context:** Leave `AGENTS.md` and `docs/decisions.md` intact, and append your own settled choices (`YYYY-MM-DD · Decision · Why · Rejected`) so future contributors—human or tooling—know what changed and why.
- **Keep the credit:** Preserve existing `LICENSE` notices and FOSS attributions when rebranding or remixing.
- **Share back if you can:** If you fix a bug, smooth out onboarding, or find a cleaner pattern, feel free to open a PR or drop a quick note upstream—even a small fix helps the next person who forks it.
