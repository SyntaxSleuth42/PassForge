(() => {
  "use strict";

  const STORAGE_KEY = "tryagain_state_v1";
  const STATS_KEY = "tryagain_stats_v1";
  const SETTINGS_KEY = "tryagain_settings_v1";

  const TARGET_DIGIT_SUM = 30;
  const TARGET_ROMAN_PRODUCT = 35;
  const TARGET_ELEMENT_SUM = 30;
  const MIN_LENGTH = 6;
  const REQUIRED_FOOD_COUNT = 3;

  const MONTHS = [
    "january", "february", "march", "april", "may", "june",
    "july", "august", "september", "october", "november", "december"
  ];
  const SPONSOR_POOL = ["byte", "frog", "beep", "kite", "taco", "panda", "zap", "puff", "echo"];
  const FOOD_EMOJIS = ["🐛", "🍓", "🍎", "🥨", "🍕", "🌮", "🍣", "🍉", "🍪", "🥕", "🍩", "🍇"];
  const MUSIC_SYMBOLS = ["♪", "♫", "🎵", "🎶", "🎹", "🎸", "🎷", "🥁"];
  const SEAL_SYMBOLS = ["✓", "✔", "⭐", "★", "✨"];
  const ALL_MOONS = ["🌑", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗", "🌘"];

  const SAFE_ELEMENTS = [
    { symbol: "He", name: "Helium", atomicNumber: 2 },
    { symbol: "Be", name: "Beryllium", atomicNumber: 4 },
    { symbol: "Na", name: "Sodium", atomicNumber: 11 },
    { symbol: "Mg", name: "Magnesium", atomicNumber: 12 },
    { symbol: "Si", name: "Silicon", atomicNumber: 14 },
    { symbol: "Ar", name: "Argon", atomicNumber: 18 },
    { symbol: "Fe", name: "Iron", atomicNumber: 26 },
    { symbol: "Ag", name: "Silver", atomicNumber: 47 },
    { symbol: "Au", name: "Gold", atomicNumber: 79 },
    { symbol: "Ne", name: "Neon", atomicNumber: 10 },
    { symbol: "H", name: "Hydrogen", atomicNumber: 1 },
    { symbol: "B", name: "Boron", atomicNumber: 5 },
    { symbol: "N", name: "Nitrogen", atomicNumber: 7 },
    { symbol: "O", name: "Oxygen", atomicNumber: 8 },
    { symbol: "F", name: "Fluorine", atomicNumber: 9 },
    { symbol: "P", name: "Phosphorus", atomicNumber: 15 },
    { symbol: "S", name: "Sulfur", atomicNumber: 16 },
    { symbol: "K", name: "Potassium", atomicNumber: 19 }
  ];
  const TWO_LETTER_ELEMENTS = SAFE_ELEMENTS.filter(e => e.symbol.length === 2);
  const ONE_LETTER_ELEMENTS = SAFE_ELEMENTS.filter(e => e.symbol.length === 1);

  const CAPITALS = [
    "tokyo", "paris", "london", "berlin", "madrid", "rome", "oslo", "bern",
    "vienna", "prague", "warsaw", "athens", "lisbon", "dublin", "cairo",
    "nairobi", "rabat", "accra", "ottawa", "havana", "lima", "quito",
    "bogota", "santiago", "seoul", "beijing", "hanoi", "bangkok", "manila",
    "jakarta", "delhi", "dhaka", "ankara", "doha", "muscat", "amman",
    "canberra", "wellington", "suva", "reykjavik", "helsinki", "stockholm"
  ];

  const MOON_PHASES = [
    { name: "New Moon", emoji: "🌑" },
    { name: "Waxing Crescent", emoji: "🌒" },
    { name: "First Quarter", emoji: "🌓" },
    { name: "Waxing Gibbous", emoji: "🌔" },
    { name: "Full Moon", emoji: "🌕" },
    { name: "Waning Gibbous", emoji: "🌖" },
    { name: "Last Quarter", emoji: "🌗" },
    { name: "Waning Crescent", emoji: "🌘" }
  ];

  const COLOR_CHALLENGES = [
    { name: "Electric Berry", hex: "#ffaa02" },
    { name: "Neon Plum", hex: "#ee01bb" },
    { name: "Violet Spark", hex: "#aa11ee" },
    { name: "Hot Crimson", hex: "#bb002f" },
    { name: "Sky Cyan", hex: "#20aaff" },
    { name: "Mint Surge", hex: "#01ffaa" }
  ];

  const CHESS_PUZZLES = [
    {
      title: "Back-Rank Finish",
      turnPrompt: "White to move · Mate in 1",
      answerMove: "Re8#",
      board: ["......k.", ".....ppp", "........", "........", "........", "........", ".....PPP", "....R.K."],
      hint: "Slide your rook straight up the e-file for checkmate: Re8#"
    },
    {
      title: "Queen's Final Kiss",
      turnPrompt: "White to move · Mate in 1",
      answerMove: "Qg7#",
      board: ["......k.", "........", ".....Q.K", "........", "........", "........", "........", "........"],
      hint: "Move the White queen right next to the Black king on g7: Qg7#"
    },
    {
      title: "Corner Trap",
      turnPrompt: "White to move · Mate in 1",
      answerMove: "Qa8#",
      board: ["......k.", ".....ppp", "........", "........", "........", "........", "Q....PPP", "......K."],
      hint: "Deliver back-rank mate from the a-file corner: Qa8#"
    },
    {
      title: "Rook Ladder",
      turnPrompt: "White to move · Mate in 1",
      answerMove: "Rh8#",
      board: ["...k....", "R.......", "........", "........", "........", "........", ".......R", "......K."],
      hint: "Lift the h-file rook all the way to the 8th rank: Rh8#"
    }
  ];

  const WORDLE_CANDIDATES = [
    ["grape", "crane", "plane"],
    ["flame", "glare", "stare"],
    ["smile", "crisp", "shine"],
    ["peach", "beach", "heart"],
    ["frost", "stone", "ghost"],
    ["spark", "crisp", "sharp"]
  ];

  const CIPHER_WORDS = ["code", "luck", "nova", "hero", "mint", "echo", "star", "frog", "gold"];
  const CAPTCHA_LETTERS = "AEGJQRTUWYZ";
  const ROMAN_CHARS = new Set(["I", "V", "X", "L", "C", "D", "M"]);
  const ROMAN_VALUES = { I: 1, V: 5, X: 10, L: 50, C: 100, D: 500, M: 1000 };
  const PIECE_UNICODE = {
    K: "♔", Q: "♕", R: "♖", B: "♗", N: "♘", P: "♙",
    k: "♚", q: "♛", r: "♜", b: "♝", n: "♞", p: "♟"
  };

  /* ---------- Deterministic PRNG ---------- */
  function createRng(seed) {
    let s = (seed >>> 0) || 1;
    return () => {
      s = (s + 0x6D2B79F5) >>> 0;
      let t = Math.imul(s ^ (s >>> 15), 1 | s);
      t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  function shuffle(arr, rng) {
    const out = arr.slice();
    for (let i = out.length - 1; i > 0; i--) {
      const j = Math.floor(rng() * (i + 1));
      [out[i], out[j]] = [out[j], out[i]];
    }
    return out;
  }

  function currentDayOfWeek() {
    return new Intl.DateTimeFormat("en-US", { weekday: "long" }).format(new Date());
  }

  function caesarShift(text, shift) {
    return [...text].map(ch => {
      const code = ch.charCodeAt(0);
      if (code >= 97 && code <= 122) return String.fromCharCode(97 + ((code - 97 + shift) % 26));
      if (code >= 65 && code <= 90) return String.fromCharCode(65 + ((code - 65 + shift) % 26));
      return ch;
    }).join("");
  }

  function scoreWordleGuess(guess, answer) {
    const g = guess.toUpperCase();
    const a = answer.toUpperCase();
    const result = Array(a.length).fill("absent");
    const remaining = {};
    for (let i = 0; i < a.length; i++) {
      if (g[i] === a[i]) result[i] = "correct";
      else remaining[a[i]] = (remaining[a[i]] || 0) + 1;
    }
    for (let i = 0; i < a.length; i++) {
      if (result[i] === "correct") continue;
      if ((remaining[g[i]] || 0) > 0) {
        result[i] = "present";
        remaining[g[i]] -= 1;
      }
    }
    return [...g].map((letter, idx) => ({ letter, state: result[idx] }));
  }

  function generateCaptcha(rng) {
    const letters = Array.from({ length: 4 }, () =>
      CAPTCHA_LETTERS[Math.floor(rng() * CAPTCHA_LETTERS.length)]
    );
    const digit = ["2", "3", "4"][Math.floor(rng() * 3)];
    letters.splice(Math.floor(rng() * (letters.length + 1)), 0, digit);
    return letters.join("");
  }

  function generateChallenge(seed = Date.now()) {
    const rng = createRng(seed);
    const sponsorOptions = shuffle(SPONSOR_POOL, rng).slice(0, 3);
    const captchaCode = generateCaptcha(rng);
    const chessPuzzle = CHESS_PUZZLES[Math.floor(rng() * CHESS_PUZZLES.length)];
    const [answer, g1, g2] = WORDLE_CANDIDATES[Math.floor(rng() * WORDLE_CANDIDATES.length)];
    const wordlePuzzle = {
      answer,
      clueRows: [scoreWordleGuess(g1, answer), scoreWordleGuess(g2, answer)]
    };
    const moonChallenge = MOON_PHASES[Math.floor(rng() * MOON_PHASES.length)];
    const colorChallenge = COLOR_CHALLENGES[Math.floor(rng() * COLOR_CHALLENGES.length)];
    const plaintext = CIPHER_WORDS[Math.floor(rng() * CIPHER_WORDS.length)];
    const shift = [1, 2, 3][Math.floor(rng() * 3)];
    const cipherPuzzle = { plaintext, shift, encoded: caesarShift(plaintext, shift) };
    const dayOfWeek = currentDayOfWeek();

    const used = (
      captchaCode + answer + plaintext + dayOfWeek +
      chessPuzzle.answerMove + colorChallenge.hex + sponsorOptions[0]
    ).toLowerCase();
    const forbiddenLetter = ["z", "q", "j", "x", "w", "y"].find(ch => !used.includes(ch)) || "z";

    return {
      seed,
      sponsorOptions,
      captchaCode,
      chessPuzzle,
      wordlePuzzle,
      moonChallenge,
      colorChallenge,
      cipherPuzzle,
      dayOfWeek,
      forbiddenLetter
    };
  }

  /* ---------- Evaluators ---------- */
  function digitSum(pw) {
    let sum = 0;
    for (const ch of pw) {
      if (ch >= "0" && ch <= "9") sum += Number(ch);
    }
    return sum;
  }

  function isLeapYear(year) {
    return (year % 4 === 0 && year % 100 !== 0) || (year % 400 === 0);
  }

  function intToRoman(num) {
    const pairs = [
      [1000, "M"], [900, "CM"], [500, "D"], [400, "CD"],
      [100, "C"], [90, "XC"], [50, "L"], [40, "XL"],
      [10, "X"], [9, "IX"], [5, "V"], [4, "IV"], [1, "I"]
    ];
    let n = num, out = "";
    for (const [v, s] of pairs) {
      while (n >= v) { out += s; n -= v; }
    }
    return out;
  }

  function romanToInt(roman) {
    if (!roman) return null;
    let total = 0, prev = 0;
    for (let i = roman.length - 1; i >= 0; i--) {
      const value = ROMAN_VALUES[roman[i]];
      if (!value) return null;
      total += value < prev ? -value : value;
      prev = value;
    }
    if (total <= 0 || total > 3999) return null;
    return intToRoman(total) === roman ? total : null;
  }

  function extractRomanTokens(pw) {
    const tokens = [];
    let current = "";
    for (const ch of pw) {
      if (ROMAN_CHARS.has(ch)) current += ch;
      else if (current) { tokens.push(current); current = ""; }
    }
    if (current) tokens.push(current);
    return tokens;
  }

  function extractSafeElements(pw) {
    const result = [];
    let i = 0;
    while (i < pw.length) {
      let matched = false;
      if (i + 1 < pw.length) {
        const two = pw.slice(i, i + 2);
        const elem = TWO_LETTER_ELEMENTS.find(e => e.symbol === two);
        if (elem) { result.push(elem); i += 2; matched = true; }
      }
      if (!matched) {
        const one = pw[i];
        const elem = ONE_LETTER_ELEMENTS.find(e => e.symbol === one);
        if (elem) result.push(elem);
        i += 1;
      }
    }
    return result;
  }

  function findPalindrome(pw) {
    const words = pw.match(/[A-Za-z]+/g) || [];
    for (const w of words) {
      const lower = w.toLowerCase();
      if (lower.length >= 3 && lower === [...lower].reverse().join("")) return lower;
    }
    return null;
  }

  function hasBalancedNonEmptyBrackets(pw) {
    const stack = [];
    const pairs = { ")": "(", "]": "[", "}": "{" };
    let foundNonEmpty = false;
    for (const ch of pw) {
      if (ch === "(" || ch === "[" || ch === "{") {
        stack.push([ch, false]);
      } else if (pairs[ch]) {
        if (!stack.length) return false;
        const [open, hasContent] = stack.pop();
        if (open !== pairs[ch]) return false;
        if (hasContent) foundNonEmpty = true;
        if (stack.length) stack[stack.length - 1][1] = true;
      } else if (stack.length) {
        stack[stack.length - 1][1] = true;
      }
    }
    return stack.length === 0 && foundNonEmpty;
  }

  function countOccurrences(text, sub) {
    if (!sub) return 0;
    let count = 0, idx = 0;
    while ((idx = text.indexOf(sub, idx)) !== -1) {
      count++;
      idx += sub.length;
    }
    return count;
  }

  function buildRules(c) {
    return [
      {
        number: 1, category: "Basics", title: `At least ${MIN_LENGTH} characters`,
        description: `Your password must be at least ${MIN_LENGTH} characters long.`,
        hint: "Just keep typing — it gets much longer soon!",
        evaluate: pw => ({ passed: pw.length >= MIN_LENGTH, detail: `Length: ${pw.length} / ${MIN_LENGTH}` })
      },
      {
        number: 2, category: "Basics", title: "Include a digit",
        description: "Your password must include at least one number (0–9).",
        hint: "Try adding a digit like 5 or 7.",
        evaluate: pw => {
          const count = [...pw].filter(ch => ch >= "0" && ch <= "9").length;
          return { passed: count > 0, detail: count > 0 ? `Digits: ${count}` : "No digits yet" };
        }
      },
      {
        number: 3, category: "Basics", title: "Include an uppercase letter",
        description: "Your password must include an uppercase letter (A–Z).",
        hint: "Capitalize any letter like A or R.",
        evaluate: pw => {
          const count = [...pw].filter(ch => ch >= "A" && ch <= "Z").length;
          return { passed: count > 0, detail: count > 0 ? `Uppercase: ${count}` : "Need A–Z" };
        }
      },
      {
        number: 4, category: "Basics", title: "Include a special character",
        description: "Your password must include a special character (e.g. ! @ # $ %).",
        hint: "Type ! or @ or - anywhere in your password.",
        evaluate: pw => {
          const has = /[^A-Za-z0-9\s]/.test(pw);
          return { passed: has, detail: has ? "Symbol found" : "Try ! @ # $" };
        }
      },
      {
        number: 5, category: "Math", title: `Digits add up to ${TARGET_DIGIT_SUM}`,
        description: `Every digit in your password must add up to exactly ${TARGET_DIGIT_SUM}.`,
        hint: "Watch the live sum badge as you type. Remember: leap years, CAPTCHAs, and length digits count too!",
        evaluate: pw => {
          const sum = digitSum(pw);
          const diff = TARGET_DIGIT_SUM - sum;
          const detail = diff === 0
            ? `Sum: ${sum} / ${TARGET_DIGIT_SUM} ✓`
            : diff > 0 ? `Sum: ${sum} / ${TARGET_DIGIT_SUM} (add ${diff})` : `Sum: ${sum} / ${TARGET_DIGIT_SUM} (drop ${-diff})`;
          return { passed: sum === TARGET_DIGIT_SUM, detail };
        }
      },
      {
        number: 6, category: "Words", title: "Include a month",
        description: "Your password must include a month of the year.",
        hint: "Write it in lowercase (like \"april\" or \"may\") so it won't mess with Roman numerals later.",
        evaluate: pw => {
          const lower = pw.toLowerCase();
          const found = MONTHS.find(m => lower.includes(m));
          return { passed: Boolean(found), detail: found ? `Found: ${found}` : "Try april, june, may..." };
        }
      },
      {
        number: 7, category: "Math", title: "Include a Roman numeral",
        description: "Your password must include an uppercase Roman numeral (I, V, X, L, C, D, or M).",
        hint: "Use uppercase V (5) and VII (7) — you'll thank yourself at Rule 13!",
        evaluate: pw => {
          const tokens = extractRomanTokens(pw);
          return { passed: tokens.length > 0, detail: tokens.length ? `Found: ${tokens.join(", ")}` : "Use uppercase I, V, X..." };
        }
      },
      {
        number: 8, category: "Story", title: "Include a sponsor",
        description: "Your password must include one of our playful sponsors (lowercase is best!).",
        hint: `Pick one of the three chips shown above: ${c.sponsorOptions.join(", ")}.`,
        widget: { type: "tokens", items: c.sponsorOptions, emoji: false },
        evaluate: pw => {
          const lower = pw.toLowerCase();
          const found = c.sponsorOptions.find(s => lower.includes(s));
          return { passed: Boolean(found), detail: found ? `Sponsor: ${found}` : "Pick a sponsor above" };
        }
      },
      {
        number: 9, category: "Words", title: "Two-letter element symbol",
        description: "Include a two-letter periodic table symbol (exact case, e.g. He, Ne, Fe).",
        hint: "Try He (2), Ne (10), or Na (11) — they also help with Rule 22!",
        evaluate: pw => {
          const found = TWO_LETTER_ELEMENTS.find(e => pw.includes(e.symbol));
          return { passed: Boolean(found), detail: found ? `Found: ${found.symbol} (${found.name})` : "Try He, Ne, Na, Mg" };
        }
      },
      {
        number: 10, category: "Words", title: "Today's day of the week",
        description: `Include today's day of the week (${c.dayOfWeek}).`,
        hint: `Type "${c.dayOfWeek.toLowerCase()}" in lowercase to avoid extra Roman numerals.`,
        evaluate: pw => {
          const has = pw.toLowerCase().includes(c.dayOfWeek.toLowerCase());
          return { passed: has, detail: has ? `Includes ${c.dayOfWeek}` : `Add ${c.dayOfWeek.toLowerCase()}` };
        }
      },
      {
        number: 11, category: "Words", title: "Include a palindrome word",
        description: "Include a word of 3+ letters that reads the same forwards and backwards.",
        hint: "Easy examples: level, radar, mom, wow, pop, noon.",
        evaluate: pw => {
          const found = findPalindrome(pw);
          return { passed: Boolean(found), detail: found ? `Palindrome: ${found}` : "Try level, mom, or radar" };
        }
      },
      {
        number: 12, category: "Math", title: "Include a leap year",
        description: "Your password must include a valid 4-digit leap year.",
        hint: "2000 is the sneakiest choice — its digits only add up to 2!",
        evaluate: pw => {
          const matches = pw.match(/\d{4}/g) || [];
          const leap = matches.map(Number).find(isLeapYear);
          return { passed: leap !== undefined, detail: leap !== undefined ? `Leap year: ${leap}` : "Try 2000 or 2024" };
        }
      },
      {
        number: 13, category: "Math", title: `Roman numerals multiply to ${TARGET_ROMAN_PRODUCT}`,
        description: `All uppercase Roman numerals in your password must multiply to exactly ${TARGET_ROMAN_PRODUCT}.`,
        hint: "Separate them with a non-Roman character, e.g. V-VII (5 × 7 = 35). Keep words lowercase!",
        evaluate: pw => {
          const tokens = extractRomanTokens(pw);
          if (!tokens.length) return { passed: false, detail: "No uppercase Roman numerals found" };
          const values = tokens.map(romanToInt);
          if (values.some(v => v === null)) {
            return { passed: false, detail: `Invalid Roman numeral: ${tokens.join(", ")}` };
          }
          const product = values.reduce((acc, v) => acc * v, 1);
          const expr = tokens.map((t, i) => `${t}(${values[i]})`).join(" × ");
          return { passed: product === TARGET_ROMAN_PRODUCT, detail: `${expr} = ${product} / ${TARGET_ROMAN_PRODUCT}` };
        }
      },
      {
        number: 14, category: "Puzzle", title: "Best move in Chess",
        description: "Include the winning chess move in standard algebraic notation.",
        hint: c.chessPuzzle.hint,
        widget: { type: "chess", puzzle: c.chessPuzzle },
        evaluate: pw => {
          const has = pw.includes(c.chessPuzzle.answerMove);
          return { passed: has, detail: has ? `Checkmate found: ${c.chessPuzzle.answerMove}` : "Look for mate in 1 (include #)" };
        }
      },
      {
        number: 15, category: "Puzzle", title: "Solve the CAPTCHA",
        description: "Include the distorted CAPTCHA code shown below (exact match).",
        hint: `Read each tilted character left-to-right: ${c.captchaCode}`,
        widget: { type: "captcha", code: c.captchaCode },
        evaluate: pw => {
          const has = pw.includes(c.captchaCode);
          return { passed: has, detail: has ? "CAPTCHA verified" : "Type the 5 characters shown" };
        }
      },
      {
        number: 16, category: "Puzzle", title: "Mini-Wordle answer",
        description: "Deduce the 5-letter Wordle word from the clue grid and include it.",
        hint: `Green = right spot, yellow = wrong spot. Answer: ${c.wordlePuzzle.answer}`,
        widget: { type: "wordle", puzzle: c.wordlePuzzle },
        evaluate: pw => {
          const has = pw.toLowerCase().includes(c.wordlePuzzle.answer.toLowerCase());
          return { passed: has, detail: has ? "Wordle solved!" : "5-letter word (lowercase)" };
        }
      },
      {
        number: 17, category: "Puzzle", title: "Moon phase emoji",
        description: `Include the emoji for: ${c.moonChallenge.name}.`,
        hint: `Tap ${c.moonChallenge.emoji} right inside this card.`,
        widget: { type: "moon", moon: c.moonChallenge },
        evaluate: pw => {
          const has = pw.includes(c.moonChallenge.emoji);
          return { passed: has, detail: has ? `${c.moonChallenge.emoji} matched` : `Need ${c.moonChallenge.name}` };
        }
      },
      {
        number: 18, category: "Story", title: "Meet Paul the egg",
        description: "This is my egg Paul 🥚. Please include him and keep him safe!",
        hint: "Tap 🥚 in this card (once Paul hatches at Rule 24, 🐣 also counts!).",
        widget: { type: "tokens", items: ["🥚"], emoji: true },
        evaluate: pw => {
          const has = pw.includes("🥚") || pw.includes("🐣");
          return { passed: has, detail: has ? "Paul is safe!" : "Add 🥚" };
        }
      },
      {
        number: 19, category: "Words", title: "Include a country capital",
        description: "Your password must include the capital city of any country.",
        hint: "Try a short lowercase one like tokyo, paris, rome, oslo, or lima.",
        evaluate: pw => {
          const lower = pw.toLowerCase();
          const found = CAPITALS.find(cap => lower.includes(cap));
          return { passed: Boolean(found), detail: found ? `Capital: ${found}` : "Try tokyo, paris, oslo..." };
        }
      },
      {
        number: 20, category: "Story", title: "Fire safety!",
        description: "Uh oh, sparks are flying! Include 🧯 or 💧 and keep 🔥 out of your password.",
        hint: "Tap 🧯 or 💧 to add protection and remove any 🔥 emoji.",
        widget: { type: "tokens", items: ["🧯", "💧"], emoji: true },
        evaluate: pw => {
          const hasFire = pw.includes("🔥");
          const safe = (pw.includes("🧯") || pw.includes("💧")) && !hasFire;
          return { passed: safe, detail: hasFire ? "Remove 🔥!" : safe ? "Protected from fire" : "Add 🧯 or 💧" };
        }
      },
      {
        number: 21, category: "Puzzle", title: "Match the color hex",
        description: `Include this color's hex code (${c.colorChallenge.name}).`,
        hint: `Use lowercase ${c.colorChallenge.hex} — its digits only add a tiny amount!`,
        widget: { type: "swatch", color: c.colorChallenge },
        evaluate: pw => {
          const has = pw.toLowerCase().includes(c.colorChallenge.hex.toLowerCase());
          return { passed: has, detail: has ? "Hex matched!" : `Include ${c.colorChallenge.hex}` };
        }
      },
      {
        number: 22, category: "Math", title: `Element atomic numbers = ${TARGET_ELEMENT_SUM}`,
        description: `Exact-case element symbols (like He, Ne, O, N) in your password must sum to ${TARGET_ELEMENT_SUM}.`,
        hint: "Tip: Ne (10) + Ne (10) + Ne (10) = 30, or add O (8) / H (1) to dial in exactly 30!",
        evaluate: pw => {
          const matches = extractSafeElements(pw);
          const sum = matches.reduce((a, e) => a + e.atomicNumber, 0);
          const detail = matches.length
            ? `${matches.map(e => `${e.symbol}(${e.atomicNumber})`).join("+")} = ${sum} / ${TARGET_ELEMENT_SUM}`
            : `Sum: 0 / ${TARGET_ELEMENT_SUM}`;
          return { passed: sum === TARGET_ELEMENT_SUM, detail };
        }
      },
      {
        number: 23, category: "Words", title: "Twin letters",
        description: 'Include two consecutive identical letters (like "oo", "ee", or "ll").',
        hint: 'Try "ee", "oo", or "ll" anywhere.',
        evaluate: pw => {
          const m = pw.match(/([a-zA-Z])\1/);
          return { passed: Boolean(m), detail: m ? `Found: ${m[0]}` : "Try ee, oo, ll, ss" };
        }
      },
      {
        number: 24, category: "Story", title: "Paul has hatched!",
        description: "Paul cracked out of his shell! Replace 🥚 with 🐣.",
        hint: "Remove 🥚 and add 🐣 (Rule 18 accepts 🐣 too!).",
        widget: { type: "tokens", items: ["🐣"], emoji: true },
        evaluate: pw => {
          const hasEgg = pw.includes("🥚");
          const hatched = pw.includes("🐣") && !hasEgg;
          return { passed: hatched, detail: hasEgg ? "Remove 🥚 after hatching" : hatched ? "Paul is thriving!" : "Add 🐣" };
        }
      },
      {
        number: 25, category: "Story", title: "Feed Paul!",
        description: `Paul is hungry! Include at least ${REQUIRED_FOOD_COUNT} food emojis.`,
        hint: "Tap any 3 tasty chips above (repeats count too!).",
        widget: { type: "tokens", items: FOOD_EMOJIS.slice(0, 6), emoji: true },
        evaluate: pw => {
          const count = FOOD_EMOJIS.reduce((a, emoji) => a + countOccurrences(pw, emoji), 0);
          return { passed: count >= REQUIRED_FOOD_COUNT, detail: `Snacks: ${count} / ${REQUIRED_FOOD_COUNT}` };
        }
      },
      {
        number: 26, category: "Puzzle", title: "Decode the cipher",
        description: `Each letter below was shifted forward by +${c.cipherPuzzle.shift}. Include the decoded word.`,
        hint: `Shift each letter back by ${c.cipherPuzzle.shift}: "${c.cipherPuzzle.plaintext}".`,
        widget: { type: "cipher", puzzle: c.cipherPuzzle },
        evaluate: pw => {
          const has = pw.toLowerCase().includes(c.cipherPuzzle.plaintext.toLowerCase());
          return { passed: has, detail: has ? "Cipher cracked!" : `Decode ${c.cipherPuzzle.encoded}` };
        }
      },
      {
        number: 27, category: "Story", title: "Add a musical note",
        description: "Paul likes tunes! Include at least one music symbol (♪ ♫ 🎵 🎶).",
        hint: "Tap one of the music chips above.",
        widget: { type: "tokens", items: MUSIC_SYMBOLS.slice(0, 5), emoji: true },
        evaluate: pw => {
          const has = MUSIC_SYMBOLS.some(sym => pw.includes(sym));
          return { passed: has, detail: has ? "Music playing!" : "Pick a music symbol" };
        }
      },
      {
        number: 28, category: "Words", title: `Forbidden letter: '${c.forbiddenLetter}'`,
        description: `Your password must NOT contain the letter '${c.forbiddenLetter}' (upper or lower case).`,
        hint: `Search your password for '${c.forbiddenLetter}' and swap that word or letter out.`,
        evaluate: pw => {
          const count = [...pw.toLowerCase()].filter(ch => ch === c.forbiddenLetter).length;
          return { passed: count === 0, detail: count === 0 ? "Clean — 0 found" : `Remove ${count} '${c.forbiddenLetter}'` };
        }
      },
      {
        number: 29, category: "Basics", title: "Balanced brackets",
        description: "Include a non-empty pair of (), [], or {} and keep all brackets balanced.",
        hint: "Wrapping something short like [ok] or (hi) satisfies this cleanly.",
        evaluate: pw => {
          const ok = hasBalancedNonEmptyBrackets(pw);
          return { passed: ok, detail: ok ? "Brackets balanced" : "Try wrapping text in () or []" };
        }
      },
      {
        number: 30, category: "Words", title: "Vowel harmony",
        description: "Your password must contain all 5 English vowels: a, e, i, o, and u.",
        hint: "Missing any? Just add it inside your brackets!",
        evaluate: pw => {
          const lower = pw.toLowerCase();
          const missing = ["a", "e", "i", "o", "u"].filter(v => !lower.includes(v));
          return { passed: missing.length === 0, detail: missing.length ? `Missing: ${missing.join(", ")}` : "All 5 vowels!" };
        }
      },
      {
        number: 31, category: "Meta", title: "Include password length",
        description: "Your password must contain its own exact character length as a number.",
        hint: "Watch the live LEN counter — adding digits shifts length by 1, and affects Rule 5's sum!",
        evaluate: pw => {
          const lenStr = String(pw.length);
          const has = pw.includes(lenStr);
          return { passed: has, detail: has ? `Length ${lenStr} found!` : `Current length: ${pw.length}` };
        }
      },
      {
        number: 32, category: "Meta", title: "Final Seal",
        description: "Include a seal symbol (✓, ★, ⭐, ✨) and end your password with !, ?, or .",
        hint: "Almost there! Tap ★ above and put a ! at the very end.",
        widget: { type: "tokens", items: SEAL_SYMBOLS, emoji: true },
        evaluate: pw => {
          const hasSeal = SEAL_SYMBOLS.some(s => pw.includes(s));
          const endsPunct = pw.endsWith("!") || pw.endsWith("?") || pw.endsWith(".");
          const ok = hasSeal && endsPunct;
          return {
            passed: ok,
            detail: ok ? "Ready to lock in!" : !hasSeal && !endsPunct ? "Add seal & end with ! ? ." : !hasSeal ? "Add ✓ ★ ⭐ or ✨" : "End with ! ? or ."
          };
        }
      }
    ];
  }

  /* ---------- Retro Web Audio ---------- */
  let audioCtx = null;
  function playToneSequence(notes, volume = 0.08) {
    if (!settings.soundEnabled) return;
    try {
      audioCtx = audioCtx || new (window.AudioContext || window.webkitAudioContext)();
      if (audioCtx.state === "suspended") audioCtx.resume();
      let now = audioCtx.currentTime;
      for (const [freq, ms] of notes) {
        const osc = audioCtx.createOscillator();
        const gain = audioCtx.createGain();
        osc.type = "sine";
        osc.frequency.setValueAtTime(freq, now);
        gain.gain.setValueAtTime(0.001, now);
        gain.gain.linearRampToValueAtTime(volume, now + 0.01);
        gain.gain.exponentialRampToValueAtTime(0.001, now + ms / 1000);
        osc.connect(gain);
        gain.connect(audioCtx.destination);
        osc.start(now);
        osc.stop(now + ms / 1000 + 0.02);
        now += ms / 1000;
      }
    } catch (_) { /* ignore audio blocks */ }
  }

  const sfx = {
    tap: () => playToneSequence([[880, 30]], 0.03),
    hint: () => playToneSequence([[698.46, 60]], 0.045),
    pass: () => playToneSequence([[523.25, 60], [659.25, 90]], 0.07),
    fail: () => playToneSequence([[220, 70], [174.61, 90]], 0.05),
    unlock: () => playToneSequence([[440, 50], [587.33, 60], [783.99, 110]], 0.08),
    win: () => playToneSequence([[523.25, 90], [659.25, 90], [783.99, 90], [1046.5, 240]], 0.1)
  };

  /* ---------- Persistence ---------- */
  function loadJSON(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (_) {
      return fallback;
    }
  }

  function saveJSON(key, value) {
    try { localStorage.setItem(key, JSON.stringify(value)); } catch (_) {}
  }

  const settings = Object.assign({ themeMode: "system", soundEnabled: true }, loadJSON(SETTINGS_KEY, {}));
  const stats = Object.assign({ gamesWon: 0, bestTimeSeconds: null, bestRuleReached: 1 }, loadJSON(STATS_KEY, {}));
  const saved = loadJSON(STORAGE_KEY, null);

  let state = {
    password: saved?.password || "",
    challenge: saved?.challenge || generateChallenge(),
    unlockedCount: saved?.unlockedCount || 1,
    elapsedSeconds: saved?.elapsedSeconds || 0,
    hintsRevealed: new Set(saved?.hintsRevealed || []),
    showCompleted: false,
    showMenu: true,
    isWon: Boolean(saved?.isWon),
    newlyUnlockedRule: null
  };

  let rules = buildRules(state.challenge);
  let prevPassedMap = {};
  let confettiRaf = null;
  let toastTimer = null;

  /* ---------- DOM Refs ---------- */
  const $ = id => document.getElementById(id);
  const menuScreen = $("menu-screen");
  const gameScreen = $("game-screen");
  const passwordInput = $("password-input");
  const failingList = $("failing-list");
  const passedList = $("passed-list");

  function formatTime(secs) {
    const m = Math.floor(secs / 60);
    const s = secs % 60;
    return `${m}:${String(s).padStart(2, "0")}`;
  }

  function showToast(msg) {
    const el = $("toast");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 2000);
  }

  function applyTheme() {
    const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    const isDark = settings.themeMode === "dark" || (settings.themeMode === "system" && prefersDark);
    document.documentElement.classList.toggle("dark", isDark);
    document.querySelectorAll("#theme-segment button").forEach(btn => {
      btn.classList.toggle("active", btn.dataset.theme === settings.themeMode);
    });
    $("toggle-sound").checked = settings.soundEnabled;
    drawAllCaptchas();
  }

  function persistSession() {
    saveJSON(STORAGE_KEY, {
      password: state.password,
      challenge: state.challenge,
      unlockedCount: state.unlockedCount,
      elapsedSeconds: state.elapsedSeconds,
      hintsRevealed: [...state.hintsRevealed],
      isWon: state.isWon
    });
  }

  function updateMenuUI() {
    const hasResume = state.password.length > 0 || state.unlockedCount > 1;
    $("btn-resume").classList.toggle("hidden", !hasResume);
    $("btn-new-game").classList.toggle("primary", !hasResume);
    $("new-game-icon").textContent = hasResume ? "↻" : "▶";
    $("new-game-subtitle").textContent = hasResume ? "Fresh puzzles & clean slate" : "Begin Rule 1";
    $("resume-subtitle").textContent = state.isWon
      ? `Cleared 32/32 · ${formatTime(state.elapsedSeconds)}`
      : `Rule ${state.unlockedCount}/32 · ${formatTime(state.elapsedSeconds)}`;

    const pill = $("menu-footer-pill");
    if (stats.gamesWon > 0) {
      pill.textContent = `WINS ${stats.gamesWon}  ·  BEST ${stats.bestTimeSeconds !== null ? formatTime(stats.bestTimeSeconds) : "—"}`;
      pill.classList.remove("hidden");
    } else if (stats.bestRuleReached > 1) {
      pill.textContent = `BEST RULE ${stats.bestRuleReached}/32`;
      pill.classList.remove("hidden");
    } else {
      pill.classList.add("hidden");
    }
  }

  function updateStatsModal() {
    $("stat-wins").textContent = stats.gamesWon;
    $("stat-best-rule").textContent = `${stats.bestRuleReached}/32`;
    $("stat-best-time").textContent = stats.bestTimeSeconds !== null ? formatTime(stats.bestTimeSeconds) : "—";
  }

  function drawCaptcha(canvas, code) {
    const dpr = window.devicePixelRatio || 1;
    const width = canvas.clientWidth || 280;
    const height = 68;
    canvas.width = width * dpr;
    canvas.height = height * dpr;
    const ctx = canvas.getContext("2d");
    ctx.scale(dpr, dpr);

    const styles = getComputedStyle(document.documentElement);
    ctx.fillStyle = styles.getPropertyValue("--captcha-bg").trim() || "#EDE7D9";
    ctx.fillRect(0, 0, width, height);

    const rng = createRng([...code].reduce((a, c) => (a * 31 + c.charCodeAt(0)) >>> 0, 7));
    ctx.strokeStyle = styles.getPropertyValue("--captcha-noise").trim() || "rgba(150,140,120,0.5)";
    ctx.lineWidth = 1.5;
    for (let i = 0; i < 8; i++) {
      ctx.beginPath();
      ctx.moveTo(0, rng() * height);
      ctx.lineTo(width, rng() * height);
      ctx.stroke();
    }

    ctx.strokeStyle = styles.getPropertyValue("--accent").trim() || "#5B5FEF";
    ctx.globalAlpha = 0.45;
    ctx.lineWidth = 2.5;
    ctx.beginPath();
    ctx.moveTo(0, height * 0.5);
    ctx.bezierCurveTo(width * 0.25, height * 0.1, width * 0.7, height * 0.9, width, height * 0.45);
    ctx.stroke();
    ctx.globalAlpha = 1;

    ctx.fillStyle = styles.getPropertyValue("--captcha-ink").trim() || "#1E222A";
    ctx.font = `italic 800 ${Math.round(height * 0.52)}px ui-monospace, monospace`;
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";

    const step = width / (code.length + 1);
    [...code].forEach((ch, idx) => {
      const x = step * (idx + 1);
      const y = height * 0.52 + (rng() * 14 - 7);
      const angle = (rng() * 34 - 17) * (Math.PI / 180);
      ctx.save();
      ctx.translate(x, y);
      ctx.rotate(angle);
      ctx.fillText(ch, 0, 0);
      ctx.restore();
    });
  }

  function drawAllCaptchas() {
    document.querySelectorAll("canvas.captcha-canvas").forEach(canvas => {
      drawCaptcha(canvas, canvas.dataset.code || state.challenge.captchaCode);
    });
  }

  function buildWidgetElement(widget) {
    if (!widget) return null;
    const wrap = document.createElement("div");

    if (widget.type === "tokens") {
      wrap.className = "chip-row";
      widget.items.forEach(token => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = widget.emoji ? "token-chip emoji" : "token-chip";
        btn.textContent = token;
        btn.addEventListener("click", () => insertToken(token));
        wrap.appendChild(btn);
      });
      return wrap;
    }

    if (widget.type === "moon") {
      wrap.style.display = "flex";
      wrap.style.flexDirection = "column";
      wrap.style.gap = "8px";
      const label = document.createElement("div");
      label.style.fontFamily = "var(--font-mono)";
      label.style.fontSize = "12px";
      label.style.fontWeight = "800";
      label.style.color = "var(--accent)";
      label.textContent = `Target: ${widget.moon.name}`;
      wrap.appendChild(label);
      const row = document.createElement("div");
      row.className = "chip-row";
      ALL_MOONS.forEach(m => {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "token-chip emoji";
        btn.textContent = m;
        btn.addEventListener("click", () => insertToken(m));
        row.appendChild(btn);
      });
      wrap.appendChild(row);
      return wrap;
    }

    if (widget.type === "captcha") {
      wrap.className = "captcha-row";
      const canvas = document.createElement("canvas");
      canvas.className = "captcha-canvas";
      canvas.dataset.code = widget.code;
      const refreshBtn = document.createElement("button");
      refreshBtn.type = "button";
      refreshBtn.className = "icon-btn";
      refreshBtn.title = "New CAPTCHA";
      refreshBtn.textContent = "↻";
      refreshBtn.addEventListener("click", refreshCaptcha);
      wrap.appendChild(canvas);
      wrap.appendChild(refreshBtn);
      return wrap;
    }

    if (widget.type === "chess") {
      wrap.className = "chess-wrap";
      const cap = document.createElement("div");
      cap.className = "chess-caption";
      cap.textContent = `${widget.puzzle.title} — ${widget.puzzle.turnPrompt}`;
      const board = document.createElement("div");
      board.className = "chess-board";
      const files = ["a", "b", "c", "d", "e", "f", "g", "h"];
      widget.puzzle.board.forEach((row, r) => {
        [...row].forEach((ch, f) => {
          const sq = document.createElement("div");
          const isLight = (r + f) % 2 === 0;
          sq.className = `chess-sq ${isLight ? "light" : "dark"}`;
          if (f === 0) {
            const rank = document.createElement("span");
            rank.className = "chess-coord rank";
            rank.textContent = String(8 - r);
            sq.appendChild(rank);
          }
          if (r === 7) {
            const file = document.createElement("span");
            file.className = "chess-coord file";
            file.textContent = files[f];
            sq.appendChild(file);
          }
          if (PIECE_UNICODE[ch]) {
            const piece = document.createElement("span");
            piece.textContent = PIECE_UNICODE[ch];
            sq.classList.add(ch === ch.toUpperCase() ? "white-piece" : "black-piece");
            sq.appendChild(piece);
          }
          board.appendChild(sq);
        });
      });
      wrap.appendChild(cap);
      wrap.appendChild(board);
      return wrap;
    }

    if (widget.type === "wordle") {
      wrap.className = "wordle-wrap";
      widget.puzzle.clueRows.forEach(row => {
        const rowEl = document.createElement("div");
        rowEl.className = "wordle-row";
        row.forEach(tile => {
          const t = document.createElement("div");
          t.className = `wordle-tile ${tile.state}`;
          t.textContent = tile.letter;
          rowEl.appendChild(t);
        });
        wrap.appendChild(rowEl);
      });
      const legend = document.createElement("div");
      legend.className = "wordle-legend";
      legend.textContent = "Green = exact spot · Yellow = in word · Gray = absent";
      wrap.appendChild(legend);
      return wrap;
    }

    if (widget.type === "swatch") {
      wrap.className = "swatch-row";
      const box = document.createElement("div");
      box.className = "swatch-box";
      box.style.background = widget.color.hex;
      const meta = document.createElement("div");
      meta.className = "swatch-meta";
      meta.innerHTML = `<strong>${widget.color.name}</strong><small>Tap chip to insert hex code</small>`;
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "token-chip";
      btn.textContent = widget.color.hex;
      btn.addEventListener("click", () => insertToken(widget.color.hex));
      wrap.append(box, meta, btn);
      return wrap;
    }

    if (widget.type === "cipher") {
      wrap.className = "cipher-box";
      wrap.innerHTML = `
        <div><small>ENCRYPTED WORD</small><div class="cipher-word">${widget.puzzle.encoded.toUpperCase()}</div></div>
        <div class="cipher-shift">SHIFT +${widget.puzzle.shift}</div>
      `;
      return wrap;
    }

    return null;
  }

  function buildRuleCard(item) {
    const { rule, passed, detail } = item;
    const card = document.createElement("article");
    card.className = `rule-card${passed ? " passed" : ""}`;

    const header = document.createElement("div");
    header.className = "rule-header";

    const statusIcon = document.createElement("div");
    statusIcon.className = "rule-status-icon";
    statusIcon.textContent = passed ? "✓" : "✕";

    const headerText = document.createElement("div");
    headerText.className = "rule-header-text";

    const meta = document.createElement("div");
    meta.className = "rule-meta";
    meta.innerHTML = `<span class="rule-num">RULE ${rule.number}</span><span>· ${rule.category.toUpperCase()}</span>`;
    if (state.newlyUnlockedRule === rule.number && !passed) {
      const nb = document.createElement("span");
      nb.className = "new-badge";
      nb.textContent = "NEW";
      meta.appendChild(nb);
    }

    const title = document.createElement("h3");
    title.className = "rule-title";
    title.textContent = rule.title;
    headerText.append(meta, title);

    header.append(statusIcon, headerText);

    const hintOpen = state.hintsRevealed.has(rule.number) && !passed;
    if (!passed) {
      const hintBtn = document.createElement("button");
      hintBtn.type = "button";
      hintBtn.className = `hint-btn${hintOpen ? " active" : ""}`;
      hintBtn.textContent = "💡 Hint";
      hintBtn.addEventListener("click", () => {
        sfx.hint();
        if (state.hintsRevealed.has(rule.number)) state.hintsRevealed.delete(rule.number);
        else state.hintsRevealed.add(rule.number);
        persistSession();
        recompute(true);
      });
      header.appendChild(hintBtn);
    }

    const body = document.createElement("div");
    body.className = "rule-body";

    const desc = document.createElement("p");
    desc.className = "rule-desc";
    desc.textContent = rule.description;
    body.appendChild(desc);

    const widgetEl = buildWidgetElement(rule.widget);
    if (widgetEl) body.appendChild(widgetEl);

    if (detail) {
      const det = document.createElement("div");
      det.className = "rule-detail";
      det.textContent = detail;
      body.appendChild(det);
    }

    if (hintOpen) {
      const hintBox = document.createElement("div");
      hintBox.className = "rule-hint";
      hintBox.textContent = `💡 ${rule.hint}`;
      body.appendChild(hintBox);
    }

    card.append(header, body);
    return card;
  }

  function recompute(silent = false) {
    const pw = state.password;
    const prevUnlocked = state.unlockedCount;
    const prevWon = state.isWon;

    let unlocked = Math.max(1, Math.min(rules.length, state.unlockedCount));
    let evaluated = [];

    while (true) {
      evaluated = rules.slice(0, unlocked).map(rule => {
        const res = rule.evaluate(pw);
        return { rule, passed: res.passed, detail: res.detail };
      });
      if (evaluated.every(e => e.passed) && unlocked < rules.length) {
        unlocked++;
      } else {
        break;
      }
    }

    const unlockedNew = unlocked > prevUnlocked;
    if (unlockedNew) state.newlyUnlockedRule = unlocked;
    state.unlockedCount = unlocked;

    const passedCount = evaluated.filter(e => e.passed).length;
    const allPassed = unlocked === rules.length && passedCount === rules.length;
    state.isWon = allPassed;

    if (!silent) {
      if (allPassed && !prevWon) sfx.win();
      else if (unlockedNew) sfx.unlock();
      else {
        const gained = evaluated.some(e => e.passed && prevPassedMap[e.rule.number] === false);
        const lost = evaluated.some(e => !e.passed && prevPassedMap[e.rule.number] === true);
        if (gained) sfx.pass();
        else if (lost) sfx.fail();
      }
    }

    prevPassedMap = {};
    evaluated.forEach(e => { prevPassedMap[e.rule.number] = e.passed; });

    // Stats update
    if (unlocked > stats.bestRuleReached) {
      stats.bestRuleReached = unlocked;
      saveJSON(STATS_KEY, stats);
    }
    if (allPassed && !prevWon) {
      stats.gamesWon += 1;
      stats.bestTimeSeconds = stats.bestTimeSeconds === null
        ? state.elapsedSeconds
        : Math.min(stats.bestTimeSeconds, state.elapsedSeconds);
      saveJSON(STATS_KEY, stats);
      openWinModal();
    }

    // Update HUD
    const pct = Math.round((passedCount / rules.length) * 100);
    $("progress-label").textContent = `${passedCount} / ${rules.length} rules passed`;
    $("progress-pct").textContent = `${pct}%`;
    $("progress-fill").style.width = `${pct}%`;
    $("progress-fill").classList.toggle("won", allPassed);
    $("input-card").classList.toggle("won", allPassed);
    $("won-banner").classList.toggle("hidden", !allPassed);
    $("btn-win-trophy").classList.toggle("hidden", !allPassed);
    $("btn-copy-pw").classList.toggle("hidden", pw.length === 0);
    $("btn-clear-pw").classList.toggle("hidden", pw.length === 0);

    $("pill-len").textContent = `LEN ${pw.length}`;
    const sum = digitSum(pw);
    const pillSum = $("pill-sum");
    pillSum.classList.toggle("hidden", unlocked < 5);
    pillSum.textContent = `SUM ${sum}/${TARGET_DIGIT_SUM}`;
    pillSum.classList.toggle("good", sum === TARGET_DIGIT_SUM);
    pillSum.classList.toggle("bad", sum !== TARGET_DIGIT_SUM);
    $("pill-roman").classList.toggle("hidden", unlocked < 13);
    $("pill-hints").textContent = `HINTS ${state.hintsRevealed.size}`;
    $("timer-badge").textContent = formatTime(state.elapsedSeconds);

    // Render lists (failing first, reversed so newest is on top)
    const failing = evaluated.filter(e => !e.passed).reverse();
    const passing = evaluated.filter(e => e.passed).reverse();

    failingList.innerHTML = "";
    failing.forEach(item => failingList.appendChild(buildRuleCard(item)));

    const toggleBtn = $("btn-toggle-passed");
    toggleBtn.classList.toggle("hidden", passing.length === 0);
    $("passed-toggle-label").textContent = `Passed Rules (${passing.length})`;
    $("passed-toggle-arrow").textContent = state.showCompleted ? "▴" : "▾";
    passedList.classList.toggle("hidden", !state.showCompleted || passing.length === 0);
    passedList.innerHTML = "";
    if (state.showCompleted) {
      passing.forEach(item => passedList.appendChild(buildRuleCard(item)));
    }

    drawAllCaptchas();
    updateMenuUI();
    updateStatsModal();
    persistSession();
  }

  function insertToken(token) {
    sfx.tap();
    passwordInput.value += token;
    state.password = passwordInput.value;
    recompute(false);
    passwordInput.focus();
  }

  function refreshCaptcha() {
    sfx.tap();
    const nextCode = generateChallenge(Date.now()).captchaCode;
    state.challenge.captchaCode = nextCode;
    rules = buildRules(state.challenge);
    recompute(true);
  }

  function startNewGame() {
    sfx.tap();
    state.password = "";
    state.challenge = generateChallenge(Date.now());
    state.unlockedCount = 1;
    state.elapsedSeconds = 0;
    state.hintsRevealed = new Set();
    state.showCompleted = false;
    state.isWon = false;
    state.newlyUnlockedRule = null;
    state.showMenu = false;
    prevPassedMap = {};
    rules = buildRules(state.challenge);
    passwordInput.value = "";
    closeAllModals();
    switchScreen();
    recompute(true);
    passwordInput.focus();
  }

  function switchScreen() {
    menuScreen.classList.toggle("hidden", !state.showMenu);
    gameScreen.classList.toggle("hidden", state.showMenu);
    if (!state.showMenu) drawAllCaptchas();
  }

  function closeAllModals() {
    $("modal-how").classList.add("hidden");
    $("modal-stats").classList.add("hidden");
    $("modal-win").classList.add("hidden");
    cancelAnimationFrame(confettiRaf);
  }

  function openWinModal() {
    $("win-time").textContent = formatTime(state.elapsedSeconds);
    $("win-rules").textContent = String(rules.length);
    $("win-length").textContent = String(state.password.length);
    $("win-hints").textContent = String(state.hintsRevealed.size);
    $("modal-win").classList.remove("hidden");
    startConfetti();
  }

  function startConfetti() {
    const canvas = $("confetti-canvas");
    const rect = canvas.parentElement.getBoundingClientRect();
    const dpr = window.devicePixelRatio || 1;
    canvas.width = rect.width * dpr;
    canvas.height = rect.height * dpr;
    const ctx = canvas.getContext("2d");
    ctx.scale(dpr, dpr);
    const palette = ["#5B5FEF", "#17A56B", "#F5A623", "#E5484D", "#EC4899", "#0EA5E9"];
    const pieces = Array.from({ length: 34 }, () => ({
      x: Math.random() * rect.width,
      y: Math.random() * rect.height,
      speed: 0.7 + Math.random() * 1.4,
      size: 6 + Math.random() * 6,
      color: palette[Math.floor(Math.random() * palette.length)]
    }));

    cancelAnimationFrame(confettiRaf);
    const tick = () => {
      ctx.clearRect(0, 0, rect.width, rect.height);
      pieces.forEach(p => {
        p.y = (p.y + p.speed) % (rect.height + 12);
        ctx.fillStyle = p.color;
        ctx.globalAlpha = 0.4;
        ctx.fillRect(p.x, p.y, p.size, p.size * 0.6);
      });
      ctx.globalAlpha = 1;
      confettiRaf = requestAnimationFrame(tick);
    };
    tick();
  }

  function buildShareText() {
    return [
      "🔐 TryAgain Victory!",
      `✅ ${rules.length} / ${rules.length} rules cleared`,
      `⏱️ Time: ${formatTime(state.elapsedSeconds)}`,
      `📏 Length: ${state.password.length} chars`,
      `💡 Hints used: ${state.hintsRevealed.size}`,
      "",
      "Think you can survive all 32 rules? #TryAgain"
    ].join("\n");
  }

  async function copyText(text, msg = "Password copied!") {
    try {
      await navigator.clipboard.writeText(text);
      showToast(msg);
    } catch (_) {
      showToast("Copy unavailable in this browser");
    }
  }

  /* ---------- Event Wiring ---------- */
  $("btn-resume").addEventListener("click", () => {
    sfx.tap();
    state.showMenu = false;
    switchScreen();
    recompute(true);
    passwordInput.focus();
  });
  $("btn-new-game").addEventListener("click", startNewGame);
  $("btn-back-menu").addEventListener("click", () => {
    sfx.tap();
    state.showMenu = true;
    persistSession();
    updateMenuUI();
    switchScreen();
  });
  $("btn-menu-stats").addEventListener("click", () => { updateStatsModal(); $("modal-stats").classList.remove("hidden"); });
  $("btn-game-stats").addEventListener("click", () => { updateStatsModal(); $("modal-stats").classList.remove("hidden"); });
  $("btn-close-stats").addEventListener("click", () => $("modal-stats").classList.add("hidden"));
  $("btn-how-to-play").addEventListener("click", () => { sfx.tap(); $("modal-how").classList.remove("hidden"); });
  $("btn-close-how").addEventListener("click", () => $("modal-how").classList.add("hidden"));
  $("btn-reset-game").addEventListener("click", startNewGame);

  passwordInput.addEventListener("input", () => {
    state.password = passwordInput.value;
    recompute(false);
  });

  $("btn-copy-pw").addEventListener("click", () => copyText(state.password));
  $("btn-clear-pw").addEventListener("click", () => {
    sfx.tap();
    passwordInput.value = "";
    state.password = "";
    recompute(false);
  });

  $("btn-toggle-passed").addEventListener("click", () => {
    sfx.tap();
    state.showCompleted = !state.showCompleted;
    recompute(true);
  });

  $("won-banner").addEventListener("click", openWinModal);
  $("btn-win-trophy").addEventListener("click", openWinModal);
  $("btn-close-win").addEventListener("click", () => {
    $("modal-win").classList.add("hidden");
    cancelAnimationFrame(confettiRaf);
  });
  $("btn-copy-win").addEventListener("click", () => copyText(state.password));
  $("btn-new-win").addEventListener("click", startNewGame);
  $("btn-share-win").addEventListener("click", async () => {
    const text = buildShareText();
    if (navigator.share) {
      try { await navigator.share({ title: "TryAgain", text }); return; } catch (_) {}
    }
    copyText(text, "Result copied to share!");
  });

  document.querySelectorAll("#theme-segment button").forEach(btn => {
    btn.addEventListener("click", () => {
      settings.themeMode = btn.dataset.theme;
      saveJSON(SETTINGS_KEY, settings);
      applyTheme();
    });
  });

  $("toggle-sound").addEventListener("change", e => {
    settings.soundEnabled = e.target.checked;
    saveJSON(SETTINGS_KEY, settings);
  });

  document.querySelectorAll(".modal-backdrop").forEach(bd => {
    bd.addEventListener("click", e => {
      if (e.target === bd) closeAllModals();
    });
  });

  window.addEventListener("resize", () => drawAllCaptchas());
  if (window.matchMedia) {
    window.matchMedia("(prefers-color-scheme: dark)").addEventListener("change", applyTheme);
  }

  /* ---------- Timer ---------- */
  setInterval(() => {
    if (!state.showMenu && !state.isWon && state.password.length > 0) {
      state.elapsedSeconds += 1;
      $("timer-badge").textContent = formatTime(state.elapsedSeconds);
      if (state.elapsedSeconds % 5 === 0) persistSession();
    }
  }, 1000);

  /* ---------- Init ---------- */
  passwordInput.value = state.password;
  applyTheme();
  recompute(true);
  switchScreen();
})();
