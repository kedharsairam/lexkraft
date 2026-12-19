# German · Unit 10 · Beim Arzt

**Station A1 · Unit 10 of 60 (+ German plates) · target time 45-50 minutes · 37 new entries**

Provenance: every grammar claim below is sourced in `research/20-german-unit10-sources.md`. The modal-verb
description of `sollen` is **open** (de.wikipedia *Modalverb*); the object-order rule is **open**
(en.wikibooks *German/Grammar/Sentences*, checked against de.wikipedia *Deutsche Grammatik*); the `sch`
sound is **open** (en.wikipedia *German orthography*); each noun's plural, each verb's present forms and
past participle, and each meaning were read off its **open** en.wiktionary entry.

**Authoring rule, unchanged:** every German word that appears here is either in this unit's list, in the
lists of units 1-9, or a person's name. The checker in `tools/check_unit_vocab.py` fails the build
otherwise.

---

## Leaf 1 · Sound: `sch` is [ʃ]

| Word | IPA | Meaning | What the spelling is telling you |
|---|---|---|---|
| **die Schulter** | [ˈʃʊltɐ] | shoulder | `sch` is [ʃ] |
| **der Schuh** | [ʃuː] | shoe | `sch` is [ʃ] |
| **schlecht** | [ʃlɛçt] | bad; sick (colloquial) | `sch` is [ʃ] |

**The rule:** en.wikipedia's article on German orthography gives `sch` the sound [ʃ], one sound for
three letters, and not the English *sh* of *shoe* alone: it also begins words like `die Schule` (unit 4).

**With the new words:** `die Schulter` and `schlecht` both begin with [ʃ]. In `schlecht` you also hear
unit 7's rule at the end: the `ch` after `e` is [ç], and the `t` stays [t].

---

## Leaf 2 · Text: Beim Arzt

Listen once with the text covered.

| | German | English |
|---|---|---|
| P | Guten Tag! Mir ist schlecht. Mein Bauch tut weh. | Hello! I feel sick. My belly hurts. |
| D | Haben Sie Schmerzen? | Do you have pain? |
| P | Ja. Mein Kopf tut weh, und ich habe Fieber. | Yes. My head hurts, and I have a fever. |
| D | Ich untersuche Sie jetzt. | I am examining you now. |
| P | Danke! | Thank you! |
| D | Sie sollen viel trinken und im Bett bleiben. Ich gebe Ihnen die Tablette jetzt. | You should drink a lot and stay in bed. I am giving you the tablet now. |
| P | Danke schön! | Thank you very much! |

**Informal version.** Same visit with `du`:

| | German |
|---|---|
| A | Mir ist schlecht. Mein Zahn tut weh. |
| B | Du sollst zum Arzt gehen. Ich gebe dir die Tablette. |
| A | Danke! |

Look at the last line of each version: `Ich gebe Ihnen die Tablette` and `Ich gebe dir die Tablette`,
the person (`Ihnen`, `dir`) comes before the thing (`die Tablette`). And in `Ich untersuche Sie`, the
accusative pronoun `Sie` stands right after the verb.

---

## Leaf 3 · Notice: six constructions

**1. `sollen`, the doctor's modal**

de.wikipedia lists `sollen` among the six modal verbs, "dürfen, können, mögen, müssen, sollen und
wollen", and gives their syntax: "Modalverben ... treten in Verbindung mit einem Infinitiv ohne zu auf"
(the infinitive stands bare at the end), with identical 1st and 3rd person singular: "ich soll, er
soll" (`api_Modalverb.wiki`).

| Person | Form | English |
|---|---|---|
| ich | soll | I should, am to |
| du | sollst | you should |
| er, sie, es | soll | he, she, it should |
| wir | sollen | we should |
| ihr | sollt | you should |
| sie, Sie | sollen | they should · you should |

The same article notes the use: "Modalverben werden häufig mit der Wirkung einer Aufforderung oder
eines Verbots verwendet", they often carry the force of an instruction ("Du sollst das tun!"). That is
the doctor's `Sie sollen viel trinken` above: modal in position 2, infinitive `trinken` at the end.

**2. The accusative pronouns (new set)**

Unit 4 taught the dative pronouns. The accusative set:

| Person | Accusative | Dative (unit 4) |
|---|---|---|
| ich | mich | mir |
| du | dich | dir |
| er | ihn | ihm |
| sie | sie | ihr |
| es | es | - |
| wir | uns | uns |
| ihr | euch | euch |
| sie | sie | ihnen |
| Sie | Sie | Ihnen |

`Sie` the formal pronoun is the same word in both cases; `sie` (she/they) also does not change. The
dictionary's doctor question under *Schmerz* uses one: "Haben Sie Schmerzen?", here `Schmerzen` is a
noun, but `Sie` as subject is unit 1's pronoun.

**3. Two objects: pronouns first, then the ADDA order**

en.wikibooks states the middle-field order as a pattern: first the pronouns (accusative, then dative),
then the nouns (dative, then accusative). de.wikipedia *Deutsche Grammatik* gives the same neutral
order for noun objects: "Nominativ vor Dativ vor Akkusativ", and the principle "(Schwach betonte)
Pronomina stehen vor vollen Substantivgruppen".

| German | English |
|---|---|
| Ich gebe dem Arzt die Tablette. | I give the doctor the tablet. (two nouns: dative, then accusative) |
| Ich gebe dir die Tablette. | I give you the tablet. (dative pronoun, then accusative noun) |
| Ich gebe es dir. | I give it to you. (`es` = das Medikament; accusative pronoun, then dative pronoun) |
| Ich gebe es dem Arzt. | I give it to the doctor. (accusative pronoun, then dative noun) |

The dictionary defines `geben` as ditransitive, "[with dative 'someone' and accusative 'something']",
which is why both objects appear. The source's own example under *Objekt* is a noun pair:
"Er schickte seiner Tante eine Postkarte" (dative person before accusative thing).

**4. `wehtun`, how body parts hurt**

`wehtun` is built from `tun` + `weh` and behaves like unit 6's separable verbs: stem in position 2,
`weh` at the end. Its present forms are tue/tust/tut ... weh. The dictionary's examples frame it two ways:
"Mir tut der Rücken weh." (dative person first) and "Mein Bauch tut mir so weh!" (body part as subject).

| German | English |
|---|---|
| Mein Kopf tut weh. | My head hurts. |
| Mir tut der Bauch weh. | My belly hurts. (literally: to me, the belly hurts) |
| Mein Zahn tut weh. | My tooth hurts. |
| Meine Schulter tut weh. | My shoulder hurts. |
| Mein Bein tut weh. | My leg hurts. |
| Mein Fuß tut weh. | My foot hurts. |
| Mein Knie tut weh. | My knee hurts. |
| Meine Hand tut weh. | My hand hurts. |
| Mein Auge tut weh. | My eye hurts. |
| Mein Ohr tut weh. | My ear hurts. |

**5. `krank`, `gesund`, `schlecht` with `sein`**

| German | English |
|---|---|
| Ich bin krank. | I am ill. |
| Er ist gesund. | He is healthy. |
| Mir ist schlecht. | I feel sick. |

The dictionary gives `krank` as "ill, sick", `gesund` as "healthy", and `schlecht` a colloquial sense
"sick, nauseated" with its own example "... wird mir immer schlecht", the `mir ist schlecht` frame above
keeps the person in the dative, as in unit 4's `mir`.

**6. At the doctor and the pharmacy**

| German | English |
|---|---|
| Ich gehe zum Arzt. | I am going to the doctor. |
| Die Ärztin untersucht mich. | The (female) doctor is examining me. |
| Ich kaufe das Medikament in der Apotheke. | I am buying the medicine at the pharmacy. |
| Ich habe Fieber. | I have a fever. |
| Haben Sie Schmerzen? | Do you have pain? |

`untersuchen` is a weak verb ("to examine, investigate"); the dictionary's sense for the doctor setting
is the one used here.

**Also in this unit, listed not taught:** the Perfekt of modal verbs (they use the infinitive with
`sollen`, unit 7's note) · reflexive verbs with `sich` (unit 16) · `sollen` in its reported-speech
sense ("is said to") · genitive pronoun forms.

---

## Leaf 4 · Drill: four ways to move a sentence

**4.1 Substitution.** Replace the person with `sollen`.
`Sie sollen viel trinken.` → du · er · wir · ihr
> Du sollst viel trinken. · Er soll viel trinken. · Wir sollen viel trinken. · Ihr sollt viel trinken.

`Ich gebe dir die Tablette.` → ihm · ihr · Ihnen · uns
> Ich gebe ihm die Tablette. · Ich gebe ihr die Tablette. · Ich gebe Ihnen die Tablette. · Ich gebe uns die Tablette.

**4.2 Variation.** Nouns → pronouns (the ADDA order).

| Given | Answer |
|---|---|
| Ich gebe dem Arzt das Medikament. | Ich gebe es ihm. |
| Ich gebe der Ärztin die Tablette. | Ich gebe sie ihr. |
| Ich gebe dem Kind die Tablette. | Ich gebe sie ihm. |
| Der Arzt gibt mir die Tablette. | Er gibt sie mir. |
| Die Ärztin gibt dir das Medikament. | Sie gibt es dir. |

**4.3 Response.** You hear the question; answer for yourself.

| Heard | Model answer |
|---|---|
| Was tut weh? | Mein Kopf tut weh. |
| Haben Sie Fieber? | Ja, ich habe Fieber. |
| Soll ich viel trinken? | Ja, Sie sollen viel trinken. |
| Wohin gehen Sie jetzt? | Ich gehe zur Apotheke. |
| Was gibt Ihnen der Arzt? | Er gibt mir die Tablette. |
| Ist Ihnen schlecht? | Ja, mir ist schlecht. |

**4.4 Translation.**

| English | German |
|---|---|
| My back hurts. | Mir tut der Rücken weh. |
| My tooth hurts. | Mein Zahn tut weh. |
| You should stay in bed. | Du sollst im Bett bleiben. |
| The doctor is examining me. | Der Arzt untersucht mich. |
| She is healthy. | Sie ist gesund. |
| I am going to the pharmacy. | Ich gehe zur Apotheke. |
| I give it to you. | Ich gebe es dir. |
| I give the doctor the tablet. | Ich gebe dem Arzt die Tablette. |
| He has pain. | Er hat Schmerzen. |
| I feel sick. | Mir ist schlecht. |
| My face hurts. | Mein Gesicht tut weh. |
| My nose hurts. | Meine Nase tut weh. |
| My mouth hurts. | Mein Mund tut weh. |
| My arm hurts. | Mein Arm tut weh. |

**4.5 Accusative pronouns aloud.** Say the accusative pronoun for each person.
`ich · du · er · sie · es`
> mich · dich · ihn · sie · es

---

## Leaf 5 · Speak: eight things to say

1. Say that you feel sick.
2. Say that your head hurts.
3. Say that you have a fever.
4. Say that you should drink a lot and stay in bed. (Advice to yourself with `sollen`.)
5. Say that you are going to the doctor.
6. Say that the doctor is giving you the tablet. (Use `mir`.)
7. Ask a friend what hurts.
8. Say that you are buying the medicine at the pharmacy. (`in der Apotheke`)

Model answers after the attempt, never before. No score, no accent judgement.

---

## Leaf 6 · Write: copy, then swap the objects

**6.1 Copy.** `Sie sollen viel trinken und im Bett bleiben.` · `Ich gebe Ihnen die Tablette jetzt.`

**6.2 Transform.** Replace the noun objects with pronouns, keeping the order.
`Ich gebe dem Arzt die Tablette.` · `Die Ärztin gibt mir das Medikament.` · `Ich gebe dir das Medikament.` · `Der Arzt gibt Ihnen die Tablette.`
> Ich gebe sie ihm. · Sie gibt es mir. · Ich gebe es dir. · Er gibt sie Ihnen.

**6.3 Compose.** Four sentences about a doctor visit: what hurts, what the doctor says you should do,
what he or she gives you, and where you buy the medicine.

---

## Leaf 7 · Listen: no transcript

> Guten Tag! Ich heiße Jonas Klein. Mir ist schlecht. Mein Bauch tut weh, und ich habe Fieber. Der Arzt untersucht mich jetzt. Ich soll viel trinken und im Bett bleiben. Er gibt mir die Tablette. Ich kaufe das Medikament in der Apotheke. Jetzt gehe ich nach Hause.

1. Was tut Jonas weh? → **Der Bauch.**
2. Was hat Jonas? → **Fieber.**
3. Was soll Jonas tun? → **Viel trinken und im Bett bleiben.**
4. Was gibt der Arzt Jonas? → **Die Tablette.**
5. Wo kauft Jonas das Medikament? → **In der Apotheke.**

---

## Leaf 8 · Recombine: a text built from units 1-10

> Hallo! Ich heiße Max Berger. Heute ist mir schlecht. Mein Kopf tut weh, und ich habe Fieber. Ich gehe zum Arzt. Die Ärztin untersucht mich. Ich soll viel trinken und im Bett bleiben. Sie gibt mir die Tablette. Ich kaufe das Medikament in der Apotheke. Jetzt geht es mir besser. Tschüss!

**Coverage: 100%, by construction, and checkable** against the vocabulary lists of units 1-10 plus names.

1. Was tut Max weh?
2. Was hat Max?
3. Wohin geht Max?
4. Was soll Max tun?
5. Wo kauft Max das Medikament?

Unit closes on 4 of 5 correct. The drills did not decide it.

---

## Vocabulary: 37 new entries

**Nouns (22, article + plural)**: der Kopf, ¨-e · das Gesicht, -er · das Auge, -n · die Nase, -n · der Mund, ¨-er · das Ohr, -en · der Arm, -e · die Hand, ¨-e · das Bein, -e · der Fuß, ¨-e · der Rücken, - · der Bauch, ¨-e · der Zahn, ¨-e · das Knie, - · die Schulter, -n · der Arzt, ¨-e · die Ärztin, -nen · die Apotheke, -n · das Medikament, -e · die Tablette, -n · das Fieber, - · der Schmerz, -en

**Verbs (4)**: sollen *(soll, sollst, soll, sollen, sollt, sollen)* · wehtun *(tue weh, tust weh, tut weh, tun weh, tut weh, tun weh; Perfekt: hat wehgetan)* · untersuchen *(untersuche, untersuchst, untersucht, untersuchen, untersucht, untersuchen; Perfekt: hat untersucht)* · geben *(gebe, gibst, gibt, geben, gebt, geben; Perfekt: hat gegeben)*

**Adjectives (3)**: krank · gesund · schlecht

**Accusative pronouns (8)**: mich · dich · ihn · sie · es · uns · euch · Sie

**Reused from units 1-9**: the complete vocabulary of units 1-9, not repeated here.

**Proper names:** Anna Weber, Jonas Klein, Lena Fischer, Tom Berger, Jan, Nina Weber, Max.

---

## What this unit does not do

- **No reflexive verbs.** `sich` and the `sich fühlen` pattern wait for unit 16; symptoms here use
  `mir ist schlecht` and the `tut weh` frame instead.
- **No reported-speech `sollen`.** The "is said to" sense of `sollen` is not taught; only the advice
  sense.
- **No Perfekt of modal verbs.** `sollen` appears here in the present only, as in unit 7's note.
- **No genitive pronouns.**
- **No claim that the object order never varies.** The sources describe the neutral order; emphasis can
  move objects in real speech (the *Deutsche Grammatik* article says so explicitly). This unit teaches
  the neutral order.
