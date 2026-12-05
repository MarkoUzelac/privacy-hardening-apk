# Monetization plan

Principles: **no ads, no trackers, no data sales, no telemetry** — ever. A privacy app that
monetizes attention or data defeats its purpose. Core protection stays free and open source (MIT).

## Current state (v1.0.0)

- Everything is free. The "Pro" flag (Paranoia mode) is a **local toggle** in Settings; Google Play
  Billing is **not implemented**.
- No account, no server. Nothing to monetize by design.

## Options, in order of fit

| Option | How | Pros | Cons / notes |
|---|---|---|---|
| **Donations** | GitHub Sponsors, Liberapay, Open Collective; link in About | Zero tracking, fits open source | Low, irregular income |
| **Pay-what-you-want Pro on Play** | One-time in-app purchase (e.g. €3.99) unlocking Paranoia mode in the Play build; F-Droid/GitHub builds stay fully unlocked | Simple; users who want to support can | Needs Play Billing library (Google dependency) only in a separate `play` flavor; must remain optional |
| **Organizational support** | Grants for civil-society security tools: Open Technology Fund, NLnet NGI, Digital Defenders Partnership, EU Horizon/CEF calls | Funds audits, translations, IOC maintenance | Applications take months; reporting duties |
| **Paid deployment help for NGOs/newsrooms** | Hardening workshops, MDM-friendly config, custom IOC feed hosting | Real value for at-risk groups | Services, not product revenue |
| **Hardware/at-risk bundles** | Partnering with privacy-phone sellers (GrapheneOS-device resellers) | Reach | Must not imply guaranteed protection |

## Explicitly rejected

- Ads or ad SDKs (would contradict tracker blocking and add attack surface).
- Selling or "anonymizing" DNS/usage data.
- Subscriptions that hold protection hostage (IOC/malware feeds stay free).
- Fear-based marketing or claims like "Pegasus-proof".

## Pricing honesty rules for any paid tier

1. Paid features must be convenience/advanced features, never the core IOC blocking.
2. Store listing and paywall must repeat the disclaimer: no app can guarantee protection against
   mercenary spyware.
3. Refunds on request within 14 days (EU consumer rules apply anyway).

## Costs to cover

Play developer account (one-time $25), optional code-signing key backup, domain for a landing page
(~€12/yr), and maintainer time for feed curation. CI runs on free GitHub Actions minutes.
