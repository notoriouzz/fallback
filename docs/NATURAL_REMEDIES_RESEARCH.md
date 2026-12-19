# Natural remedies research (v1, 2026-12-19)

Status: **needs human review** (FALLBACK.md 2.2.9). Cards: `app/src/main/assets/content/{nl,en}/natural.json`.
Grades: A = guideline-backed (Thuisarts/NHS), B = some evidence or guideline-level tip, C = popular, little evidence.
Only URLs that were actually opened are listed. Thuisarts overview pages often give only an intro, so details come from the "ik heb ..." subpages where those loaded.

## Source URLs opened
- Thuisarts: https://www.thuisarts.nl/hoofdpijn/ik-heb-hoofdpijn , /keelpijn/ik-heb-keelpijn , /koorts/ik-heb-koorts , /diarree/ik-heb-diarree , /hoesten/ik-hoest , /brandend-maagzuur , /slecht-slapen (intro only), /stress (intro only), /zonnebrand (intro only)
- NHS: https://www.nhs.uk/conditions/ common-cold/ , cough/ , feeling-sick-nausea/ , constipation/ , insomnia/ , period-pain/ , insect-bites-and-stings/ , sunburn/ , burns-and-scalds/ , cuts-and-grazes/ , sprains-and-strains/ , heartburn-and-acid-reflux/ ; https://www.nhs.uk/mental-health/self-help/guides-tools-and-activities/breathing-exercises-for-stress/ ; https://www.nhs.uk/conditions/stress-anxiety-depression/reduce-stress/
- NCCIH: https://www.nccih.nih.gov/health/valerian , /ginger , /peppermint-oil

## Per complaint
**Headache (nat-headache)** - Evidence: Thuisarts (A): sleep, stress, caffeine, neck/shoulder relaxation, activity. Peppermint oil topical (C): NCCIH says limited evidence for tension headache. Contra: peppermint oil not near face of babies/small children. Red flags: Thuisarts list (thunderclap, stiff neck, rash, vomiting, stroke signs, recent head injury, pregnancy). Open: head injury and pregnancy red flags were left out of the card for the word limit; consider adding.

**Cold / blocked nose (nat-cold)** - Rest and fluids (NHS, A). Saline drops/spray: Thuisarts cough page (A). Steam from hot shower (NHS, graded B). Contra: no steam bowls for children. Open: Thuisarts page for verkoudheid returned 404; Dutch steaming advice (15 min, water only) came from a search snippet and was NOT used.

**Cough (nat-cough)** - Honey, fluids, clean air, no throat clearing (Thuisarts, A). Hot lemon and honey (NHS, "limited evidence", B). Contra: honey not under 1 year; no hot drinks for small children. Pelargonium (NHS: 12+) was left out. Red flags: Thuisarts.

**Sore throat (nat-sore-throat)** - Cold water, sweets, rest voice (Thuisarts, A). Salt gargle is an NHS cold tip (B); not for children. Red flags: Thuisarts (dyspnoea, drooling, cannot swallow, weak immunity). Open: no Dutch guideline source for gargling.

**Fever, adult (nat-fever)** - Fluids 2 L, rest, light clothing (Thuisarts, A); cool cloth is comfort only. Paracetamol is mentioned by Thuisarts but deliberately not in the natural card. Red flags: Thuisarts. Open: card covers adults only.

**Nausea (nat-nausea)** - Fresh air, small meals, cold sips (NHS, A). Ginger/peppermint tea (NHS lists; NCCIH: evidence mainly pregnancy, not motion sickness) = B. Contra: ginger with blood thinners (NCCIH only says "check with provider"; the blood-thinner wording is common pharmacological caution, verify), stomach problems. Red flag: heart attack signs (NHS).

**Diarrhoea (nat-diarrhea)** - Fluids 2-3 L, avoid milk and sugary drinks, ORS, eat when hungry, hygiene (Thuisarts, A). Loperamide not included (medication). Red flags and medicine list: Thuisarts.

**Constipation (nat-constipation)** - Fibre, fluids, activity, toilet routine and footstool (NHS, A/B). Contra: do not stop prescribed medicine. Open: Thuisarts constipation subpage 404; Dutch-guideline confirmation missing.

**Heartburn (nat-heartburn)** - Smaller meals, raised bed head, trigger avoidance, stop smoking (Thuisarts + NHS, A). NHS says extra pillows are not recommended; Thuisarts allows them. Card lists both; flag for review. Iberogast not proven (Thuisarts). Antacids not included.

**Sleep (nat-sleep, tool: breathing)** - Sleep hygiene (NHS, A). Valerian (C): NCCIH reports inconsistent evidence, AASM 2017 advises against for chronic insomnia; contra: alcohol/sedatives, pregnancy, breastfeeding, rare liver injury. Open: CBT-I referral not covered.

**Stress (nat-stress, tool: breathing)** - Breathing 5 min (NHS), exercise, social contact (NHS). Graded B as NHS self-help rather than Dutch guideline. Open: Thuisarts stress subpages not opened; 113 Zelfmoordpreventie number added from general knowledge (not from a fetched page) - verify.

**Muscle pain (nat-muscle)** - NHS sprains/strains (A): cold 2-3 days, no heat/alcohol/massage early, then gentle movement. Open: no source opened for heat after day 3 or for delayed-onset muscle soreness (DOMS); not included.

**Period pain (nat-period-pain)** - Heat, gentle exercise, massage, less alcohol/smoking (NHS, A/B). Ginger (C, NCCIH: "might reduce severity, weak research"). Open: Thuisarts menstruatie page 404.

**Insect bite/sting (nat-insect-bite)** - Stinger scraping, tick removal, wash, cold compress, no scratching (NHS, A). Red flags: anaphylaxis, mouth/throat sting, tick with fever/rash, baby under 1. Open: Dutch source (Thuisarts/Rode Kruis) not reached; tick advice (see also Rode Kruis/RIVM) should be cross-checked.

**Sunburn (nat-sunburn)** - Cool, fluids, unscented moisturiser, cover (NHS, A). Thuisarts subpage not reached. Avoid petroleum jelly/ice.

**Minor burn / graze (nat-minor-burn)** - Graze: NHS cuts-and-grazes (A). Burn: NHS says cool **20 min**; the card uses **10 min** to match the existing Dutch app card (Brandwondenstichting, not opened by me). Open: owner must decide 10 vs 20 min and align `burns` card. Tetanus advice not included (NL guidance not verified).

## Cross-cutting open questions
1. Thuisarts verkoudheid, misselijkheid, insectenbeten, schaafwond, menstruatieklachten pages 404 on guessed URLs; NHS used instead. Prefer Dutch sources on review.
2. Phrases such as "gargle", "cold cloth for fever" are comfort measures; no Dutch guideline text confirms them.
3. Grades B for stress/exercise are my judgement, not an official scale.
4. Language: all card text is paraphrased, but step titles like "Pepermuntolie" are generic names.
5. No remedy is positioned as replacement for prescribed medicine; medication options (paracetamol, loperamide, antacids) were intentionally excluded from natural cards.
