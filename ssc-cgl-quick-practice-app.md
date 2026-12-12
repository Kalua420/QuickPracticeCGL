# SSC CGL Quick Practice App — Design & Build Blueprint

> **Platform:** Java Android  
> **Target:** Personal use — solo practice to sharpen memory on SSC CGL fundamentals  
> **Package:** `com.deadx.sscquickpractice` (suggested)

---

## Table of Contents

1. [App Overview](#1-app-overview)
2. [Architecture & Tech Stack](#2-architecture--tech-stack)
3. [Module Breakdown](#3-module-breakdown)
   - [3.1 Reasoning — Alphabet & Number Values](#31-reasoning--alphabet--number-values)
   - [3.2 Math — Fractions & Decimals](#32-math--fractions--decimals)
   - [3.3 Math — Squares & Cubes](#33-math--squares--cubes)
   - [3.4 English — Vocabulary (Synonym / Antonym / Hindi Meaning)](#34-english--vocabulary-synonym--antonym--hindi-meaning)
   - [3.5 Suggested Additional Modules](#35-suggested-additional-modules)
4. [UI / UX Design Guidelines](#4-ui--ux-design-guidelines)
5. [Data Layer Design](#5-data-layer-design)
6. [Core Practice Engine](#6-core-practice-engine)
7. [Progress & Stats System](#7-progress--stats-system)
8. [Screen-by-Screen Spec](#8-screen-by-screen-spec)
9. [File & Folder Structure](#9-file--folder-structure)
10. [Build Roadmap (Phases)](#10-build-roadmap-phases)
11. [Sample Data Snippets](#11-sample-data-snippets)

---

## 1. App Overview

A single personal-use Android app divided into subject **modules**. Each module supports three practice modes:

| Mode | What it does |
|---|---|
| **Flashcard** | Show question → tap to reveal answer |
| **MCQ Quiz** | 4 options, tap to answer, instant feedback |
| **Rapid Fire** | Type answer, auto-advance, timer, score at end |

The home screen is a **module picker**. No login, no server — everything is offline, stored locally.

---

## 2. Architecture & Tech Stack

```
Language         : Java (Android)
Min SDK          : API 24 (Android 7.0)
Target SDK       : API 34
Build            : Gradle (Groovy DSL)
Database         : SQLite via Room (androidx.room)
UI               : XML layouts + Material Design 3 components
Navigation       : Single-Activity + Fragment back-stack
Data format      : JSON assets bundled in assets/ folder
Charts/Progress  : MPAndroidChart (optional) or custom Canvas view
Animations       : Android Property Animator / MotionLayout
```

**Key dependencies (build.gradle):**
```groovy
dependencies {
    // Room
    implementation "androidx.room:room-runtime:2.6.1"
    annotationProcessor "androidx.room:room-compiler:2.6.1"

    // ViewModel + LiveData
    implementation "androidx.lifecycle:lifecycle-viewmodel:2.7.0"
    implementation "androidx.lifecycle:lifecycle-livedata:2.7.0"

    // Material Design 3
    implementation "com.google.android.material:material:1.11.0"

    // Gson (parse bundled JSON)
    implementation "com.google.code.gson:gson:2.10.1"

    // RecyclerView
    implementation "androidx.recyclerview:recyclerview:1.3.2"

    // CardView
    implementation "androidx.cardview:cardview:1.0.0"

    // Lottie (animations — optional)
    implementation "com.airbnb.android:lottie:6.3.0"
}
```

---

## 3. Module Breakdown

### 3.1 Reasoning — Alphabet & Number Values

#### Sub-modules

| Sub-module | Description | Example Q | Example A |
|---|---|---|---|
| **A→Z Forward Values** | A=1, B=2 … Z=26 | Value of M? | 13 |
| **Z→A Reverse Values** | A=26, B=25 … Z=1 | Reverse value of D? | 23 |
| **Opposite Pair** | A↔Z, B↔Y, C↔X ... | Opposite of F? | U |
| **Word Letter Sum** | Sum of letter values | Sum of BOY (forward)? | 2+15+25=42 |
| **Word Position Check** | Given word, find value of Nth letter | 3rd letter of CROWN? | O (15) |
| **Missing Letter** | __ + B + __ = pattern | Complete: A, C, __, G | E |
| **Alphabet Series** | A, C, F, J, __ | Next? | O (+2,+3,+4,+5) |

#### Practice Modes for this Module
- Flashcard: Show letter → reveal value
- MCQ: "Value of P?" → options 15 / 16 / 17 / 14
- Rapid Fire: 30 letters in 60 seconds — type value

#### Data structure (AlphabetCard.java)
```java
public class AlphabetCard {
    public char letter;
    public int forwardValue;   // A=1
    public int reverseValue;   // A=26
    public char oppositeLetter; // A→Z
}
```

---

### 3.2 Math — Fractions & Decimals

#### Data to cover

| Fraction | Decimal | Percentage |
|---|---|---|
| 1/1 | 1.0 | 100% |
| 1/2 | 0.5 | 50% |
| 1/3 | 0.3333… | 33⅓% |
| 1/4 | 0.25 | 25% |
| 1/5 | 0.2 | 20% |
| 1/6 | 0.1666… | 16⅔% |
| 1/7 | 0.142857… | 14 2/7% |
| 1/8 | 0.125 | 12.5% |
| 1/9 | 0.111… | 11 1/9% |
| 1/10 | 0.1 | 10% |
| 1/11 | 0.0909… | 9 1/11% |
| 1/12 | 0.0833… | 8⅓% |
| 2/3 | 0.6666… | 66⅔% |
| 3/4 | 0.75 | 75% |
| 3/8 | 0.375 | 37.5% |
| 5/8 | 0.625 | 62.5% |
| 7/8 | 0.875 | 87.5% |

> Extend to all fractions with denominator ≤ 20 for complete coverage.

#### Practice Modes
- Flashcard: Show "1/7" → reveal decimal + percentage
- MCQ: "What is 3/8 as a percentage?" → 4 options
- Rapid Fire: Type decimal for given fraction in 90 seconds
- **Conversion Drill:** Given %, find the fraction (reverse direction)

#### Data structure
```java
public class FractionCard {
    public int numerator;
    public int denominator;
    public String decimalDisplay;    // "0.3333…" or "0.333"
    public String percentageDisplay; // "33⅓%" or "33.33%"
    public String fractionDisplay;   // "1/3"
    public boolean isRepeating;
    public String mnemonicHint;      // e.g., "1/7 = 142857 cycle"
}
```

---

### 3.3 Math — Squares & Cubes

#### Squares (1–40)

| n | n² | n | n² |
|---|---|---|---|
| 1 | 1 | 21 | 441 |
| 2 | 4 | 22 | 484 |
| 3 | 9 | 23 | 529 |
| 4 | 16 | 24 | 576 |
| 5 | 25 | 25 | 625 |
| 6 | 36 | 26 | 676 |
| 7 | 49 | 27 | 729 |
| 8 | 64 | 28 | 784 |
| 9 | 81 | 29 | 841 |
| 10 | 100 | 30 | 900 |
| 11 | 121 | 31 | 961 |
| 12 | 144 | 32 | 1024 |
| 13 | 169 | 33 | 1089 |
| 14 | 196 | 34 | 1156 |
| 15 | 225 | 35 | 1225 |
| 16 | 256 | 36 | 1296 |
| 17 | 289 | 37 | 1369 |
| 18 | 324 | 38 | 1444 |
| 19 | 361 | 39 | 1521 |
| 20 | 400 | 40 | 1600 |

#### Cubes (1–30)

| n | n³ | n | n³ |
|---|---|---|---|
| 1 | 1 | 16 | 4096 |
| 2 | 8 | 17 | 4913 |
| 3 | 27 | 18 | 5832 |
| 4 | 64 | 19 | 6859 |
| 5 | 125 | 20 | 8000 |
| 6 | 216 | 21 | 9261 |
| 7 | 343 | 22 | 10648 |
| 8 | 512 | 23 | 12167 |
| 9 | 729 | 24 | 13824 |
| 10 | 1000 | 25 | 15625 |
| 11 | 1331 | 26 | 17576 |
| 12 | 1728 | 27 | 19683 |
| 13 | 2197 | 28 | 21952 |
| 14 | 2744 | 29 | 24389 |
| 15 | 3375 | 30 | 27000 |

#### Practice Modes
- Flashcard: Show "√?" for a square value → reveal n
- Flashcard: Show n → reveal n² and n³
- MCQ: "What is 17²?" → 4 options
- **Reverse Drill:** Show 729 → "Is this a perfect square, cube, or both?"
- **Square Root Recognition:** Show number, identify if perfect square

#### Data structure
```java
public class PowerCard {
    public int base;
    public long square;    // base²
    public long cube;      // base³
    public String squareRoot; // "√N = X"
    public String cubicRoot;  // "∛N = X"
    public String trick;      // e.g., "17²: (20-3)² = 400-120+9 = 289"
}
```

---

### 3.4 English — Vocabulary (Synonym / Antonym / Hindi Meaning)

#### Word Card structure
```java
public class VocabCard {
    public int id;
    public String word;
    public String meaning;           // English definition
    public String hindiMeaning;      // Hindi meaning (Devanagari)
    public String[] synonyms;        // 3–5 synonyms
    public String[] antonyms;        // 2–4 antonyms
    public String exampleSentence;   // usage in context
    public String wordType;          // noun/verb/adjective/adverb
    public String difficulty;        // "easy" / "medium" / "hard"
    public String mnemonicHint;      // memory trick, optional
}
```

#### Practice Modes
- **Synonym Quiz:** Show word → "Which of these is a synonym?" (MCQ, 4 options)
- **Antonym Quiz:** Show word → "Which is the antonym?" (MCQ)
- **Hindi Meaning:** Show word → reveal Hindi meaning (flashcard)
- **Spelling Drill:** Show definition in Hindi → type the English word
- **Sentence Fill:** Blank in sentence → pick the right word

#### Word Categories to include
- One-word substitutions (SSC favourite)
- Idioms & phrases
- Commonly confused pairs (affect/effect, then/than, principal/principle)
- SSC CGL word bank (high-frequency previous year words)

#### Sample words (starter set — expand to 500+)
```
ABATE       : कम होना       | Syn: decrease, diminish, reduce  | Ant: increase, escalate
ALACRITY    : तत्परता       | Syn: eagerness, zeal, promptness | Ant: reluctance, laziness
CANDID      : स्पष्टवादी    | Syn: frank, honest, blunt        | Ant: dishonest, evasive
DEBILITATE  : कमज़ोर करना  | Syn: weaken, enfeeble            | Ant: strengthen, invigorate
EPHEMERAL   : क्षणिक       | Syn: transient, fleeting          | Ant: permanent, eternal
FRUGAL      : किफायती      | Syn: thrifty, economical          | Ant: wasteful, extravagant
GREGARIOUS  : मिलनसार      | Syn: sociable, outgoing           | Ant: introverted, solitary
HAUGHTY     : अहंकारी      | Syn: arrogant, proud              | Ant: humble, modest
IMPETUOUS   : आवेगशील      | Syn: rash, hasty, impulsive       | Ant: cautious, deliberate
LOQUACIOUS  : बातूनी       | Syn: talkative, verbose           | Ant: taciturn, reserved
```

---

### 3.5 Suggested Additional Modules

These are additional quick-practice modules suited to SSC CGL preparation:

#### A. General Intelligence & Reasoning

| Module | Description |
|---|---|
| **Analogies** | CAT:KITTEN :: DOG:PUPPY — tap the pattern |
| **Coding-Decoding** | If A=2, B=4 … decode FACE |
| **Blood Relations** | A is B's father, C is A's wife — what is C to B? |
| **Direction Sense** | N→E→S drills with mini-map |
| **Ranking & Order** | A is 5th from left, B is 3rd from right, 10 people — position? |
| **Odd One Out** | Pick the word/number that doesn't belong |
| **Number Series** | 2, 6, 12, 20, __ → 30 |
| **Mirror/Water Images** | Show image → pick correct mirror image |
| **Clock Angles** | Angle between hands at 3:40? (MCQ) |
| **Calendar** | What day was 15 Aug 1947? (Day calculation tricks) |

#### B. Quantitative Aptitude

| Module | Description |
|---|---|
| **Multiplication Tables** | 2–30 rapid fire |
| **Percentage Shortcuts** | 15% of 240 = ? mental math drills |
| **Ratio & Proportion** | Quick MCQ |
| **LCM & HCF Tables** | Common pairs to memorize |
| **Prime Numbers up to 200** | Flashcard drill |
| **Important Formulas** | Area, volume, SI/CI, speed-time — flashcard |
| **Approximation Drills** | √200 ≈ ?, ∛125 = ? |
| **Divisibility Rules** | Is 7482 divisible by 6? (rule drill) |
| **Surds & Indices** | 2³ × 2⁴ = ?, √2 value = 1.414 |

#### C. English Language

| Module | Description |
|---|---|
| **One Word Substitution** | "A person who eats human flesh" → Cannibal |
| **Idioms & Phrases** | "Hit the sack" → To go to sleep |
| **Error Spotting** | Show sentence, tap the erroneous part |
| **Active/Passive Voice** | Convert sentence — MCQ |
| **Prepositions** | Fill in the blank — MCQ |
| **Commonly Confused Words** | affect/effect, lie/lay — MCQ |
| **Spelling Bee** | Show definition, type spelling |

#### D. General Awareness (Static GK)

| Module | Description |
|---|---|
| **Capital & Currency** | Country → Capital → Currency flashcard |
| **Important Dates** | National/International days |
| **PM/Presidents list** | India — chronological flashcard |
| **Important Awards** | Bharat Ratna, Padma awards awardees |
| **National Symbols** | National bird, flower, game, river, etc. |
| **Constitutional Articles** | Article 14, 19, 21 — what they cover |
| **Science Formulae** | F=ma, v=u+at etc. — flashcard |
| **Books & Authors** | MCQ |
| **First in India** | First PM, first President etc. |

---

## 4. UI / UX Design Guidelines

### Theme
- **Color Scheme:** Deep Navy (`#1A237E`) + Amber accent (`#FFC107`) + White
- **Font:** Roboto (default) for UI, Noto Sans Devanagari for Hindi text
- **Mode:** Support both Light and Dark mode (use Material You)

### Key UX Principles
1. **One tap to start** — from home, 1 tap enters any drill
2. **No unnecessary navigation** — back button always works
3. **Answer feedback is instant** — green flash for correct, red shake for wrong
4. **Session length is user-controlled** — 10 / 20 / 50 / unlimited
5. **Swipe to reveal** on flashcards (like Anki)
6. **Score always visible** in quiz mode (top bar: 7/10 ✓)
7. **End screen shows weak areas** — which cards you got wrong

### Navigation Structure
```
MainActivity (BottomNav: Home | Progress | Settings)
 ├── HomeFragment
 │    └── ModuleGrid (RecyclerView, 2-col cards)
 ├── ProgressFragment
 │    └── Subject-wise accuracy, streak, weak cards
 └── SettingsFragment
      └── Quiz size, timer speed, font size, dark mode

Each module launches ModuleActivity:
 ├── FlashcardFragment
 ├── MCQFragment
 └── RapidFireFragment
```

---

## 5. Data Layer Design

### Room Database: `PracticeDatabase`

```java
// Entities
@Entity(tableName = "alphabet_cards")
AlphabetCard { char letter, int forwardVal, int reverseVal, char opposite }

@Entity(tableName = "fraction_cards")
FractionCard { int num, int den, String decimal, String percent, String hint }

@Entity(tableName = "power_cards")
PowerCard { int base, long square, long cube, String trick }

@Entity(tableName = "vocab_cards")
VocabCard { int id, String word, String meaning, String hindi,
            String synonymsJson, String antonymsJson,
            String example, String type, String difficulty }

@Entity(tableName = "quiz_results")
QuizResult { int id, String module, String submodule,
             int cardId, boolean correct, long timestamp }

@Entity(tableName = "daily_stats")
DailyStats { String date, int totalAttempted, int correct,
             int streak, String modulesJson }
```

### DAOs
```java
@Dao
public interface VocabDao {
    @Query("SELECT * FROM vocab_cards ORDER BY RANDOM() LIMIT :count")
    List<VocabCard> getRandom(int count);

    @Query("SELECT * FROM vocab_cards WHERE difficulty = :level ORDER BY RANDOM() LIMIT :count")
    List<VocabCard> getByDifficulty(String level, int count);
    
    // Returns cards answered wrong in last 7 days — for weak card drill
    @Query("SELECT DISTINCT vc.* FROM vocab_cards vc " +
           "JOIN quiz_results qr ON vc.id = qr.cardId " +
           "WHERE qr.module = 'vocab' AND qr.correct = 0 " +
           "AND qr.timestamp > :since")
    List<VocabCard> getWeakCards(long since);
}
```

### JSON Assets (Pre-loaded Data)
```
assets/
 ├── alphabet_data.json
 ├── fraction_data.json
 ├── power_data.json
 ├── vocab_data.json         ← 500+ words
 ├── idioms_data.json
 ├── one_word_sub.json
 ├── gk_capitals.json
 └── number_series.json
```

**Data loaded once at first launch** via a `DataInitializer` worker that checks a SharedPreferences flag `data_seeded = true`.

---

## 6. Core Practice Engine

### QuizEngine.java (shared across all modules)

```java
public class QuizEngine {
    private List<PracticeCard> deck;
    private int currentIndex = 0;
    private int score = 0;
    private int total;
    private List<PracticeCard> wrongCards = new ArrayList<>();

    // Shuffle and trim deck to session size
    public void initSession(List<PracticeCard> allCards, int sessionSize) {
        Collections.shuffle(allCards);
        this.deck = allCards.subList(0, Math.min(sessionSize, allCards.size()));
        this.total = deck.size();
    }

    public PracticeCard getCurrentCard() { return deck.get(currentIndex); }

    public boolean submitAnswer(String userAnswer) {
        boolean correct = deck.get(currentIndex).isCorrect(userAnswer);
        if (correct) score++;
        else wrongCards.add(deck.get(currentIndex));
        return correct;
    }

    public boolean advance() {
        currentIndex++;
        return currentIndex < total; // false = session over
    }

    public SessionResult getResult() {
        return new SessionResult(score, total, wrongCards);
    }
}
```

### PracticeCard.java (interface)
```java
public interface PracticeCard {
    String getQuestion();
    String getAnswer();
    List<String> generateOptions(List<PracticeCard> pool); // for MCQ
    boolean isCorrect(String userInput);
    int getCardId();
    String getModule();
}
```

### MCQ Option Generator
```java
// Generates 3 wrong options + 1 correct option for MCQ
public List<String> generateOptions(List<PowerCard> pool, PowerCard current, String field) {
    List<String> options = new ArrayList<>();
    options.add(current.getAnswer(field)); // correct
    Random rng = new Random();
    while (options.size() < 4) {
        PowerCard distractor = pool.get(rng.nextInt(pool.size()));
        String wrong = distractor.getAnswer(field);
        if (!options.contains(wrong)) options.add(wrong);
    }
    Collections.shuffle(options);
    return options;
}
```

---

## 7. Progress & Stats System

### What to track
- **Daily streak** (practice at least once a day)
- **Accuracy per module** (%) — updated after every session
- **Weak card list** — cards answered wrong 2+ times in last 7 days
- **Session history** — date, module, score/total
- **Mastered cards** — answered correctly 3 times in a row → marked green

### Weak Card Drill
- Special "Revise Weak Cards" button on home screen
- Pulls cards from `quiz_results` where `correct = 0` in last 7 days
- Shows them in flashcard mode first, then MCQ

### Spaced Repetition (Simple version)
```
Card answer history:
  Wrong → show again in same session
  Correct once → show in next session
  Correct 3× → "Mastered" (shown weekly)
  Wrong after mastered → demoted
```

Store `correct_streak` and `last_seen` per card in Room. No complex algorithm needed — a simple interval multiplier (1 day → 3 days → 7 days → 30 days) works well for personal use.

---

## 8. Screen-by-Screen Spec

### Screen 1: Home / Dashboard
```
[ App Bar: "SSC Quick Practice" | ☰ ]

[ Streak Card: 🔥 7 day streak | Today: 42 cards ]

[ Grid: Module Cards (2 columns) ]
  ┌─────────────┐  ┌─────────────┐
  │  🔡 Alphabet │  │  ➗ Fractions│
  │  Reasoning  │  │  & Decimals │
  │  Acc: 78%   │  │  Acc: 65%   │
  └─────────────┘  └─────────────┘
  ┌─────────────┐  ┌─────────────┐
  │  ² Squares  │  │  📚 Vocab   │
  │  & Cubes    │  │  English    │
  │  Acc: 91%   │  │  Acc: 55%   │
  └─────────────┘  └─────────────┘
  ┌─────────────┐  ┌─────────────┐
  │  🌍 GK      │  │  🧮 Tables  │
  │  Static GK  │  │  Multiply   │
  │  Acc: 70%   │  │  Acc: 88%   │
  └─────────────┘  └─────────────┘

[ ⚠️ Revise Weak Cards (12 pending) ]

[ Bottom Nav: Home | Progress | Settings ]
```

### Screen 2: Module Screen (e.g., Vocab)
```
[ Back | Vocabulary Practice ]

[ Tab Row: Flashcard | MCQ | Rapid Fire ]

[ Session Size: (10) (20) (50) (All) ]
[ Difficulty:   (Easy) (Medium) (Hard) (Mix) ]
[ Category:     (Synonyms) (Antonyms) (Hindi) (All) ]

[ ▶ START SESSION ]
```

### Screen 3: Flashcard Mode
```
[ 7 / 20       ✓ 5  ✗ 2 ]

┌──────────────────────────────────┐
│                                  │
│           EPHEMERAL              │
│                                  │
│    (Adjective)                   │
│                                  │
│  [ TAP TO REVEAL ]               │
│                                  │
└──────────────────────────────────┘

   ← Swipe left = Don't know
   → Swipe right = Got it!
```

After tap:
```
┌──────────────────────────────────┐
│  EPHEMERAL                       │
│  ─────────────────────────────── │
│  Meaning: Lasting for a very     │
│           short time             │
│  Hindi:   क्षणिक                 │
│  Syn:     Transient, Fleeting    │
│  Ant:     Permanent, Eternal     │
│  Ex: "His fame was ephemeral."   │
│  💡 Tip: Epi (upon) + hemera     │
│          (day) = lasting one day │
└──────────────────────────────────┘

[ ✗ Didn't Know ]        [ ✓ Got It ]
```

### Screen 4: MCQ Mode
```
[ 4 / 10        ⏱ 00:15 ]
[ ████████░░  Progress ]

  What is the value of 17² ?

  ○  289    ○  269
  ○  299    ○  279

```
On selection — instant color feedback (green = ✓, red = ✗ with correct highlighted)

```
  ✓  289    ✗  269
  ✗  299    ✗  279

[ Trick: (20-3)² = 400-120+9 = 289 ]

[ NEXT → ]
```

### Screen 5: Rapid Fire Mode
```
[ 🔥 RAPID FIRE ]
[ Score: 8   |   ⏱ 00:34 remaining ]

     What is the value of P?

  ┌────────────────────────┐
  │  16                    │  ← Type answer
  └────────────────────────┘

   [ SUBMIT / Enter ]

[ Keypad: 0-9 (number modules) or Keyboard (vocab) ]
```

### Screen 6: Session Result
```
[ Session Complete! ]

     Score: 17 / 20
     Accuracy: 85% ⬆ (+7%)
     Time: 3 min 42 sec

[ Weak Cards This Session ]
  • LOQUACIOUS  (got wrong)
  • IMPETUOUS   (got wrong)
  • 23²         (got wrong)

[ Practice Weak Cards Now ]
[ Back to Modules           ]
```

### Screen 7: Progress Screen
```
[ Progress ]

Overall Accuracy: 74%
Daily Streak: 🔥 9 days
Cards Mastered: 148 / 350

[ Subject-wise Bar ]
  Alphabet  |████████░░| 82%
  Fractions |██████░░░░| 61%
  Squares   |█████████░| 90%
  Vocab     |████░░░░░░| 48%
  GK        |███████░░░| 71%

[ Last 7 Days Activity ]
  Mon Tue Wed Thu Fri Sat Sun
   ✓   ✓   ✓   -   ✓   ✓   ✓
   32  18  45   0  27  61  14  ← cards

[ Weak Cards Waiting: 23 ]
```

---

## 9. File & Folder Structure

```
app/
├── src/main/
│   ├── AndroidManifest.xml
│   ├── assets/
│   │   ├── alphabet_data.json
│   │   ├── fraction_data.json
│   │   ├── power_data.json
│   │   ├── vocab_data.json
│   │   ├── idioms_data.json
│   │   ├── one_word_sub.json
│   │   └── gk_capitals.json
│   │
│   ├── java/com/deadx/sscquickpractice/
│   │   ├── MainActivity.java
│   │   │
│   │   ├── data/
│   │   │   ├── db/
│   │   │   │   ├── PracticeDatabase.java       (Room DB)
│   │   │   │   ├── AlphabetDao.java
│   │   │   │   ├── FractionDao.java
│   │   │   │   ├── PowerDao.java
│   │   │   │   ├── VocabDao.java
│   │   │   │   └── StatsDao.java
│   │   │   ├── model/
│   │   │   │   ├── AlphabetCard.java
│   │   │   │   ├── FractionCard.java
│   │   │   │   ├── PowerCard.java
│   │   │   │   ├── VocabCard.java
│   │   │   │   ├── QuizResult.java
│   │   │   │   └── DailyStats.java
│   │   │   └── repository/
│   │   │       ├── AlphabetRepository.java
│   │   │       ├── FractionRepository.java
│   │   │       ├── PowerRepository.java
│   │   │       └── VocabRepository.java
│   │   │
│   │   ├── engine/
│   │   │   ├── PracticeCard.java               (interface)
│   │   │   ├── QuizEngine.java
│   │   │   ├── SessionResult.java
│   │   │   └── SpacedRepetitionManager.java
│   │   │
│   │   ├── ui/
│   │   │   ├── home/
│   │   │   │   ├── HomeFragment.java
│   │   │   │   └── ModuleCardAdapter.java
│   │   │   ├── module/
│   │   │   │   ├── ModuleActivity.java
│   │   │   │   ├── FlashcardFragment.java
│   │   │   │   ├── MCQFragment.java
│   │   │   │   └── RapidFireFragment.java
│   │   │   ├── result/
│   │   │   │   └── ResultFragment.java
│   │   │   ├── progress/
│   │   │   │   └── ProgressFragment.java
│   │   │   └── settings/
│   │   │       └── SettingsFragment.java
│   │   │
│   │   └── util/
│   │       ├── DataInitializer.java            (seeds DB from JSON)
│   │       ├── JsonLoader.java
│   │       ├── PrefsManager.java
│   │       └── StringUtils.java
│   │
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml
│       │   ├── activity_module.xml
│       │   ├── fragment_home.xml
│       │   ├── fragment_flashcard.xml
│       │   ├── fragment_mcq.xml
│       │   ├── fragment_rapid_fire.xml
│       │   ├── fragment_result.xml
│       │   ├── fragment_progress.xml
│       │   ├── item_module_card.xml
│       │   ├── item_mcq_option.xml
│       │   └── item_weak_card.xml
│       ├── values/
│       │   ├── colors.xml
│       │   ├── strings.xml
│       │   ├── themes.xml
│       │   └── dimens.xml
│       ├── drawable/
│       │   └── (card backgrounds, icons)
│       └── menu/
│           └── bottom_nav_menu.xml
│
├── build.gradle (app)
└── build.gradle (project)
```

---

## 10. Build Roadmap (Phases)

### Phase 1 — Core Foundation (Week 1–2)
- [ ] Project setup: Gradle, Room, Material Design
- [ ] JSON data files for Alphabet, Fractions, Squares/Cubes
- [ ] DataInitializer — seed DB on first launch
- [ ] Home screen with module grid (static, no data yet)
- [ ] AlphabetCard data + FlashcardFragment working end-to-end

### Phase 2 — All 4 Modules Functional (Week 3–4)
- [ ] FractionCard module with all 3 practice modes
- [ ] PowerCard (squares/cubes) with reverse drill
- [ ] VocabCard with synonym/antonym/hindi flashcard
- [ ] MCQFragment with option generator working for all modules
- [ ] RapidFireFragment with timer and auto-advance

### Phase 3 — Stats & Progress (Week 5)
- [ ] QuizResult logging to Room after each session
- [ ] DailyStats update and streak tracking
- [ ] ProgressFragment with accuracy bars
- [ ] Weak card computation and "Revise Weak Cards" mode

### Phase 4 — Polish & Extra Modules (Week 6–8)
- [ ] Spaced repetition (simple interval logic)
- [ ] Dark mode / Light mode toggle
- [ ] Add Idioms & Phrases module
- [ ] Add One-Word Substitution module
- [ ] Add Multiplication Tables rapid fire
- [ ] Add GK — Capitals & Currencies module
- [ ] Result screen with wrong-card summary
- [ ] Swipe gesture on flashcards

### Phase 5 — Advanced Features (Optional)
- [ ] Export progress to CSV/PDF
- [ ] "Challenge Mode" — mixed subjects, 50 questions, timed
- [ ] Notification reminder: "Practice time!" (daily alarm)
- [ ] Backup/Restore progress (local JSON export)
- [ ] Search within vocab module

---

## 11. Sample Data Snippets

### alphabet_data.json
```json
[
  { "letter": "A", "forwardValue": 1, "reverseValue": 26, "opposite": "Z" },
  { "letter": "B", "forwardValue": 2, "reverseValue": 25, "opposite": "Y" },
  { "letter": "C", "forwardValue": 3, "reverseValue": 24, "opposite": "X" },
  { "letter": "M", "forwardValue": 13, "reverseValue": 14, "opposite": "N" },
  { "letter": "Z", "forwardValue": 26, "reverseValue": 1,  "opposite": "A" }
]
```

### fraction_data.json
```json
[
  { "numerator": 1, "denominator": 2, "decimal": "0.5",    "percent": "50%",    "hint": "Half" },
  { "numerator": 1, "denominator": 3, "decimal": "0.3333", "percent": "33⅓%",   "hint": "33.33 repeating" },
  { "numerator": 1, "denominator": 7, "decimal": "0.142857","percent": "14 2/7%","hint": "142857 — multiply cycle" },
  { "numerator": 3, "denominator": 8, "decimal": "0.375",  "percent": "37.5%",  "hint": "3 × 12.5" }
]
```

### power_data.json
```json
[
  { "base": 12, "square": 144, "cube": 1728, "trick": "12²=144 → 'one dozen squared'" },
  { "base": 17, "square": 289, "cube": 4913, "trick": "17²=(20-3)²=400-120+9=289" },
  { "base": 25, "square": 625, "cube": 15625,"trick": "25²: last 2 digits always 25" },
  { "base": 35, "square": 1225,"cube": 42875,"trick": "n5²: n×(n+1) then 25 → 3×4=12 → 1225" }
]
```

### vocab_data.json (excerpt)
```json
[
  {
    "id": 1,
    "word": "ABATE",
    "meaning": "To become less intense or widespread",
    "hindi": "कम होना / शांत होना",
    "synonyms": ["diminish", "decrease", "subside", "wane", "reduce"],
    "antonyms": ["increase", "intensify", "escalate"],
    "example": "The storm abated after midnight.",
    "type": "verb",
    "difficulty": "medium",
    "mnemonic": "A-BATE = A (not) + BATE (anger) → anger gone → calmed down"
  },
  {
    "id": 2,
    "word": "EPHEMERAL",
    "meaning": "Lasting for a very short time",
    "hindi": "क्षणिक / अल्पकालिक",
    "synonyms": ["transient", "fleeting", "momentary", "short-lived"],
    "antonyms": ["permanent", "eternal", "everlasting", "enduring"],
    "example": "Social media trends are often ephemeral.",
    "type": "adjective",
    "difficulty": "hard",
    "mnemonic": "Epi (upon) + hemera (day in Greek) = lasting only a day"
  }
]
```

---

## Quick Reference — Key SSC CGL Memory Tables

### Alphabet Position Summary
```
A B C D E F G H I J  K  L  M  N  O  P  Q  R  S  T  U  V  W  X  Y  Z
1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23 24 25 26

EJOTY Rule: E=5, J=10, O=15, T=20, Y=25  ← anchor letters for quick lookup
```

### Fraction Shortcuts (Must memorize)
```
1/1=100%  1/2=50%   1/3=33.33%  1/4=25%   1/5=20%
1/6=16.67% 1/7=14.28% 1/8=12.5%  1/9=11.11% 1/10=10%
1/11=9.09% 1/12=8.33% 2/3=66.67% 3/4=75%   3/8=37.5%
5/8=62.5%  7/8=87.5%  4/5=80%    2/5=40%   3/5=60%
```

### Square Tricks
```
Numbers ending in 5:  n5² → n×(n+1) then append 25
  Example: 35² → 3×4=12 → 1225 ✓
  Example: 45² → 4×5=20 → 2025 ✓

Numbers near 50: (50±n)² = 2500 ± 100n + n²
  Example: 48² = 2500-200+4 = 2304 ✓
  Example: 53² = 2500+300+9 = 2809 ✓

Numbers near 100: (100±n)² = 10000 ± 200n + n²
  Example: 97² = 10000-600+9 = 9409 ✓
```

---

*Blueprint version 1.0 — Build starting point for `com.deadx.sscquickpractice`*  
*Designed for SSC CGL 2027 personal preparation*
