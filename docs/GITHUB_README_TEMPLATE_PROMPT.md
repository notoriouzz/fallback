# GitHub README template prompt (reusable)

Use this file to instruct Cline (or yourself) to build a professional GitHub
`README.md` for a **new, different project** in the same visual style as the
Fallback README. The Fallback README is the visual example, **not** a rigid
template: adapt the sections to whatever the project actually needs.

---

## Prompt (copy & paste for a new project)

> Build a polished `README.md` for this project in the same visual style as the
> Fallback README (see it as the reference for look and feel, not as a fixed
> structure).
>
> Before writing anything, explore the repository thoroughly: read the existing
> `README.md` if present, the main source, the build/config files, the docs
> folder, and the CI workflows. Base every claim on what the project actually
> does — never invent features, commands, badges or links.
>
> The README must be in English and use these conventions:
>
> 1. **Header** — a centred title with one emoji, the project name in bold, a
>    one-line tagline, and 3–6 shields.io badges (license, platform/language,
>    and a status badge such as CI or version). Only use badges that are true.
> 2. **Intro** — 2–4 sentences that explain what the project is and who it is
>    for. Keep it calm and direct.
> 3. **Navigation / table of contents** — only if the README is long enough to
>    need one.
> 4. **Features** — grouped with emoji sub-headings and short bullet lists.
>    One idea per bullet; bold the key term at the start of each bullet.
> 5. **Screenshots** — an `## 🖼️ Screenshots` section if image assets exist;
>    otherwise omit it.
> 6. **Install** — the fastest path for an end user (download + install), then a
>    separate **Build** section for developers with exact commands.
> 7. **Usage / Docs** — link to or summarise the manual if one exists.
> 8. **Support / donate** — optional, only if the project has a donation link.
> 9. **Disclaimer / Privacy / Security** — include only where relevant.
> 10. **Sources / Credits / License** — real sources and the correct license
>     name and link.
>
> Style rules: consistent heading hierarchy, generous whitespace, tables only
> when they genuinely improve readability, and no clutter. Do not restructure
> the repository and do not create screenshots that do not exist.

---

## Style guide (the Fallback look, generalised)

| Element | Convention |
| --- | --- |
| Title | `# <emoji> <ProjectName>` centred, then a bold one-line tagline |
| Badges | shields.io, 3–6, licence + platform/language + status |
| Section headings | `## <emoji> <Title>` (emoji at the front) |
| Sub-sections | `### <emoji> <Title>` |
| Bullets | Short; lead with a **bold** key term |
| Tone | Calm, confident, no hype, no exclamation-mark spam |
| Language | English |
| Links | Real, working URLs only |

## Placeholders

Replace these when adapting the prompt to a specific project:

- `{{PROJECT_NAME}}` — the project name (also used in the title).
- `{{TAGLINE}}` — one-line description.
- `{{BADGES}}` — licence, platform, language, CI/version.
- `{{FEATURES}}` — the real, verified feature list grouped by area.
- `{{INSTALL_STEPS}}` — end-user install path.
- `{{BUILD_STEPS}}` — developer build commands (verify they work).
- `{{SUPPORT_LINK}}` — donation/sponsor link, or omit.
- `{{LICENSE}}` — SPDX identifier + link to the licence file.

## Rules for Cline (every new project)

1. Explore the full repository first — never assume.
2. Only state what the code and docs actually do; verify commands run.
3. Keep the existing README's good parts if it already matches this style.
4. Omit any section that does not apply (no empty placeholders in the result).
5. Do not fabricate screenshots, badges, stars, downloads or CI status.
