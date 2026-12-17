# 🔐 Caesar Cipher

**A Caesar cipher that also breaks itself: encrypt, decrypt, and rank all 25 shifts by how much they look like English.**

A Caesar cipher hides a message by sliding every letter a fixed number of places along the alphabet: with a shift of 3, `A` becomes `D`, `B` becomes `E`, and `Z` wraps back round to `C`. It is the oldest trick in the book, and it is broken just as easily as it is made, which is exactly what the crack mode shows.

One program, two files, no dependencies, no build tool.

---

## ⚡ Quick Start

You need Java 11 or newer. Check with:

```bash
java -version
```

Compile it:

```bash
javac -d out src/Caesar.java src/Main.java
```

Encrypt something:

```bash
java -cp out Main encrypt "Hello, World!" 3
```

```text
Khoor, Zruog!
```

Decrypt it again:

```bash
java -cp out Main decrypt "Khoor, Zruog!" 3
```

```text
Hello, World!
```

Break a message when you do not know the shift:

```bash
java -cp out Main crack "Wkh txlfn eurzq ira mxpsv ryhu wkh odcb grj"
```

```text
Trying all 25 shifts, best guess first:

shift     score  guess
    3    -56.97  The quick brown fox jumps over the lazy dog  <-- most likely
    9    -70.25  Nby kocwe vliqh zir dogjm ipyl nby futs xia
   15    -73.82  Hvs eiwqy pfckb tcl xiadg cjsf hvs zonm rcu
   ...
```

Run the tests:

```bash
javac -d out src/Caesar.java test/CaesarTest.java
java -cp out CaesarTest
```

```text
  ok    encrypts a known sentence
  ok    decrypts it back
  ...
25 passed, 0 failed
```

---

## 🧭 What It Does

1. **Encrypts** any text with any shift: `encrypt "Hello, World!" 3` gives `Khoor, Zruog!`.
2. **Decrypts** with the same shift, going the other way round the alphabet.
3. **Wraps the alphabet** in both directions, so `xyz` with a shift of 3 is `abc`, and `abc` with a shift of -3 is `xyz`.
4. **Accepts any whole number as a shift**, including negative numbers and numbers bigger than the alphabet: 26 is no change, 29 is the same as 3, and -1 is the same as 25.
5. **Keeps the shape of the text**: capitals stay capitals, lowercase stays lowercase, and spaces, punctuation, digits and accented letters are copied through untouched.
6. **Cracks a message** by trying all 25 shifts and printing every one of them, best guess first, with the most likely one marked.
7. **Explains itself** if you get the command wrong, instead of printing a stack trace.
8. **Tests itself** with 25 checks and no test library, so `java -cp out CaesarTest` either prints all green or exits with an error.

---

## 🧠 How the cracking works

Every one of the 25 shifts produces a readable-looking string, so the program needs a way to ask "which of these is English?". It scores each guess with two measurements:

- **Letter mix.** English uses `e` about 12.7% of the time and `z` about 0.07%. The program measures how far each guess's letter mix is from real English (a chi-square distance) and treats that as a penalty.
- **Common words.** It counts small words that appear in almost every sentence (`the`, `and`, `of`, `to`, `in`, ...) and treats each one as a bonus.

The right shift normally wins on both counts. The scores themselves are relative: only the order matters, so a negative number is not a failure, it just means "less English than the winner". Longer messages crack more reliably than short ones, because there is more text to measure.

---

## 🛠️ Built With

- **Plain Java, no libraries** (the cipher is arithmetic on `char`, and adding a dependency to do it would be bigger than the program)
- **Two classes, `Caesar` and `Main`** (the cipher and the scoring stay separate from the command line, which is what makes them testable)
- **A hand-written test class instead of JUnit** (the brief was no dependencies, and 25 checks with a tiny `check()` helper run anywhere Java does)
- **`javac -d out`** (the compiled classes go to `out/`, which `.gitignore` keeps out of the repo)
- **Chi-square plus a word list for the scoring** (frequency alone is enough on a paragraph but fails on a sentence; common words are what make a short crack land)

---

## 📝 Notes

- **This is not encryption.** A Caesar cipher has 25 possible keys and any of them can be tried in a millisecond. It is a teaching tool and a puzzle, not a way to keep a secret.
- **Crack mode tries shifts 1 to 25.** Shift 0 would just hand the text back, so it is skipped.
- **The scoring is a heuristic.** On a long sentence it is reliable; on a single short word it can guess wrong, because there is not enough text to measure.
- **Accents and other alphabets are left alone.** `é` and `日` are not in the 26-letter alphabet, so they pass through unchanged rather than being mangled.
- **Text comes in as one quoted argument.** `"Hello, World!"` in quotes keeps the spaces and punctuation in one piece for the shell.
- **Nothing is written to disk.** The program reads its arguments, prints one line, and exits.

---

## 📄 License

MIT License with Attribution. Reuse is fine, but you must give visible credit to [muhammed-a-coder](https://github.com/muhammed-a-coder). See [LICENSE](LICENSE).

---

**Author:** [Muhammed Azzouz Ali](https://github.com/muhammed-a-coder)
