# Contribution Rules (IRL CAL Editor)

If you would like to submit new features, refactors, or bugfixes to **IRL CAL Editor**, please read and follow this document carefully. Failure to adhere to these standards results in rejection or reversion until compliance is restored.

These rules keep the codebase clean, modular, and maintainable across contributors and AI assistants, preventing monolithic god-files and entangled global state.

This document has two main sections: ***Feature Contribution Rules*** and ***Code Contribution Rules***.

---

# Feature Contribution Rules (FCR)

## General Principles

- Plan before coding: understand every subsystem, interaction, and shader/irlite implication before editing files.
- Keep existing UI workflows intuitive and backwards-compatible with saved light files (`saved_lights/*.json`) and settings (`cal_lights_settings.json`) unless a migration path is explicitly provided.
- Separate unrelated features and refactors into focused, granular commits so git history remains easy to bisect and audit.
- Test every behavioral or rendering change in-game via `./gradlew runClient` (both with Iris shaders ON and OFF when rendering is touched).
- If an external addon (`irlite`) relies on public integration hooks (`LightManager`, `LightInstance`, `LightConfig`, `CookieArray`, `CALPatcherHost`), preserve or coordinate compatibility cleanly.

---

# Code Contribution Rules (CCR)

## General Principles

- AI-assisted code is allowed as long as it is architected, understood, reviewed against these rules, and tested.
- **No unapproved changes to Gradle configuration** (`gradle/`, `gradlew`, `gradlew.bat`, `gradle.properties`, and `build.gradle`).

## Code Style

Here is a sample of code that adheres to all code style rules of this project:

```java
public static void main(String[] args)
{
    List<String> strings = new ArrayList<>();
    int a = 10;

    /* a is used instead of c, for some reason */
    for (int i = 0; i < a; i++)
    {
        strings.add(String.valueOf(i));
    }

    float x = 10F;
    float y = 15.5F;
    float d = findDistance(0F, 0F, x, y);

    System.out.println("Distance between " + x + " and " + y + " is " + d + " meters!");
}

/**
 * Given two 2D points, calculate the distance between them
 */
private static float findDistance(float x1, float y1, float x2, float y2)
{
    float dx = x2 - x1;
    float dy = y2 - y1;

    return (float) Math.sqrt(dx * dx + dy * dy);
}
```

### Organization

- The structure of any class must follow this order:
  - Fields: constants (`static final`), static fields, instance fields
  - Static constructor (`static { ... }`)
  - Static methods
  - Instance constructors
  - Instance methods
  - Nested classes, interfaces, enums, and records
- Any **dead code** (unused fields, methods, imports, or unreachable branches) must be removed.
- One-line constructions are allowed only **if they look very similar** and remain readable.
- Multiple `if` constructions in a row must be separated with a blank line so they are not mistaken for `else if` chains.
- Variable definitions in a block should be grouped logically (objects before primitives where practical).
- Logical blocks (definitions, conditionals, method calls) should be separated by clean spacing.
- Code repetition/duplication must be avoided. Always check existing math, rendering, and UI helpers before adding new ones.

### Formatting

- `{` is always on the next line (Allman braces).
- All instance method calls and field references must use `this.`.
- Stay under **~150 LOC** per method and **~600–800 LOC** per class. Decompose larger classes into focused collaborators.
- Always run `python tools/organize_imports.py` on modified Java files.

### Types

- No redundant generic type arguments where diamond syntax can be used (e.g., `new ArrayList<>()`).
- Float `1F`, double `2D`, and long `3L` literal suffixes must always be uppercase, and if there is no fractional part, omit `.0` (use `1F`, not `1.0f`).
- No inline fully qualified class names in code bodies unless resolving a genuine name collision (use imports via `organize_imports.py`).
- No `var`!

### Comments

- All comments must be in **English**.
- All comments inside method bodies must use `/* ... */` and never `//`.
- Avoid redundant, self-explanatory comments; explain the non-obvious *why*.
- Javadoc comments must appear above the class or method signature and **before** any annotations (`@Override`, `@Inject`, etc.).

### Localization

- Never hardcode user-facing strings in Java; always use `CALKeys` / `IKey` (`L10n`) and update all supported language JSON files in lockstep.
- Run `python tools/organize_lang.py --parity` whenever translation keys are added, renamed, or removed.
