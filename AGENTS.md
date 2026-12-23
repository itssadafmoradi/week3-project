# ExpenseSplit workshop

ExpenseSplit is a Kotlin Android app built with Jetpack Compose and Material 3. The supplied Home screen creates and opens groups. The workshop starts at `GroupScreen.kt`, where students build the Add Expense form and Receipt view.

Package: `com.mse.expensesplit`. Min SDK 24, target SDK 35. The app is light-theme screens on `Surface`, with a Persian RTL home title and English form and receipt copy.

## Key files

| Path | Role |
|---|---|
| `app/src/main/java/com/mse/expensesplit/MainActivity.kt` | `NavHost`: `home` → `HomeScreen`, `group/{groupId}` → `GroupScreen`. Do not add a new route; keep the group id argument. |
| `app/src/main/java/com/mse/expensesplit/ui/screens/HomeScreen.kt` | Group list, empty state, FAB, and the New Group dialog. Already matches the Home frames. Leave the flow in place. |
| `app/src/main/java/com/mse/expensesplit/ui/screens/GroupScreen.kt` | Stub. This is the only screen to extend: Add Expense and Receipt. |
| `app/src/main/java/com/mse/expensesplit/data/GroupStore.kt` | In-memory groups. `createGroup` starts with zero members and zero expenses. Write with `addMember` and `addExpense`. |
| `app/src/main/java/com/mse/expensesplit/data/SettlementCalculator.kt` | `Member`, `Expense`, `Transfer`, and `calculateTransfers`. Call it; do not recalculate shares. |
| `app/src/main/java/com/mse/expensesplit/ui/components/Buttons.kt` | `PrimaryButton`, `SecondaryButton`. |
| `app/src/main/java/com/mse/expensesplit/ui/components/Inputs.kt` | `TextInput`, `NumberInput`, `SelectInput`, `TextSelectInput`. No `isError` parameter. |
| `app/src/main/java/com/mse/expensesplit/ui/theme/` | Color, type, spacing, and shape tokens. |
| `docs/DesignMapping.md` | Figma name → code component or token. |
| `docs/design-notes.md` | Frame-by-frame copy, layout, color, type, and states. |
| `docs/figma-links.txt` | The six frame URLs. |
| `SETUP.md` | SDK path, install, and build failures. |

`GroupStore.allGroups()` is a snapshot state list, so a screen that reads `groupById` during composition recomposes after `addMember` or `addExpense`.

## Locked starter code

Do not edit these files. Compose the provided APIs in screen code.

- `app/src/main/java/com/mse/expensesplit/data/SettlementCalculator.kt`
- `app/src/main/java/com/mse/expensesplit/ui/components/Buttons.kt`
- `app/src/main/java/com/mse/expensesplit/ui/components/Inputs.kt`
- `app/src/main/java/com/mse/expensesplit/ui/theme/Color.kt`
- `app/src/main/java/com/mse/expensesplit/ui/theme/Type.kt`
- `app/src/main/java/com/mse/expensesplit/ui/theme/Dimens.kt`
- `app/src/main/java/com/mse/expensesplit/ui/theme/Theme.kt`

Also leave `HomeScreen.kt` and `MainActivity.kt` alone unless a navigation bug blocks the group flow. Do not add an `isError` parameter to the inputs, and do not fork `OutlinedTextField`.

## Scope

In scope, all inside `GroupScreen.kt` (private composables in that file are fine):

- Add members to the open group before an expense can be saved.
- Add Expense form: title, whole-toman amount, payer, participants, and add-member row.
- Validate on submit, show the design's error sentences beside the fields, and call `GroupStore.addExpense` only when the expense is valid.
- Validate the member name when Add member is pressed, not when Save expense is pressed.
- Receipt built from saved expenses: list, total, and `SettlementCalculator.calculateTransfers`, with member ids resolved to names.
- Empty group, no expenses, and no payments to settle.

Out of scope:

- Rewriting Home, the calculator, the button and input components, or the theme.
- A second settlement algorithm. Remainder tomans stay inside `calculateTransfers`.
- `TextSelectInput`. The frames do not use it.
- Dark-mode frames. None are in the link list.
- New Gradle dependencies.

## Figma frames

File: [Expense Splitter (Community)](https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-). Read [DesignMapping.md](docs/DesignMapping.md) and [design-notes.md](docs/design-notes.md) before screen work. Reuse the supplied buttons and inputs, and use theme tokens for color, typography, and spacing.

| Frame | Node | What it specifies |
|---|---|---|
| [Home — Empty](https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-45) | `26:45` | Empty home surface. Already implemented. |
| [Home — New Group](https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-53) | `26:53` | New Group dialog. Create stays disabled until the name is non-blank. Already implemented. |
| [Home (with groups)](https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-35) | `26:35` | `GroupRow`: name plus `{n} members · {n} expenses`. Already implemented. |
| [Add Expense](https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-2) | `26:2` | Form to build. Title, amount, payer, checked participants, add-member row, Save expense. |
| [Add Expense — Errors](https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-99) | `26:99` | Red field chrome plus the five error sentences. Save expense stays enabled. |
| [Receipt](https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-71) | `26:71` | Summary card, expense cards, transfer cards, Add expense button. |

Copy to match is listed at the bottom of `docs/design-notes.md`.

## Implementation

- Start from `app/src/main/java/com/mse/expensesplit/ui/screens/GroupScreen.kt`. Follow the selected group ID from `MainActivity.kt` and preserve the existing Home flow.
- Use `GroupStore` for members and expenses. A newly created group starts with zero members, so the workflow must let users add members before recording an expense.
- Validate the expense title, positive whole-toman amount representable as a `Long`, payer from the current group, and at least one participant from the group. Show errors beside their fields and save only valid expenses. Validate the member name when the user tries to add a member.
- The supplied inputs cannot show the red outline themselves. Draw that error chrome in the screen, around the unchanged components. See the error-state note below.
- Build the receipt from the saved expenses. Show the list, total, and the transfers from `SettlementCalculator.calculateTransfers`, resolving member IDs to names. Handle empty groups and groups with no payments to settle.
- Amounts on the receipt use thousands separators (`90,000 tomans`). The amount field shows digits only (`90000`).

### Error state without editing the inputs

`TextInput`, `NumberInput`, and `SelectInput` always draw a normal `OutlinedTextField`. They have no `isError`, `supportingText`, or `colors` parameter, and `Inputs.kt` is locked.

Show the frame 5 state from the screen:

- Keep using those three composables for the value, label, and payer menu.
- On error, draw a rounded rectangle in `MaterialTheme.colorScheme.error` over the field border only (stroke about 1 dp, corner `Dimens.CornerRadius`, size `Dimens.FieldHeight`). Do not fill the field.
- Put the design sentence directly under that field: `MaterialTheme.typography.labelMedium` and `colorScheme.error`.
- Checkboxes are not supplied components. Use Material 3 `Checkbox` and, when the participant error is set, pass `error` for the unchecked border. Names stay `onSurface`.
- Leave `PrimaryButton` and `SecondaryButton` on their normal colors. Do not disable Save expense.
- Clear a field's error when the user edits that field. Member-name error is set only by Add member.

Sentences:

- `Enter an expense title.`
- `Enter a whole amount greater than zero.`
- `Select who paid.`
- `Select at least one participant.`
- `Enter a name to add a member.`

Empty payer shows the value `Select a payer` only as design copy. `SelectInput` displays `selectedOption` or an empty string, so the screen passes `null` until a member is chosen and relies on the label plus the error line.

## Verification

Run these commands from the repository root in PowerShell or Command Prompt. `gradlew.bat` is the Windows wrapper. Git Bash on this machine can also run `./gradlew`.

```bat
gradlew.bat assembleDebug
gradlew.bat testDebugUnitTest
gradlew.bat installDebug
```

Use `installDebug` when an emulator or Android device is connected. For setup or build failures, read [SETUP.md](SETUP.md).

Launch after install:

```bat
adb shell am start -n com.mse.expensesplit/.MainActivity
```

For the end-to-end check, create a group and add Sara, Ali, and Nima. Submit an incomplete expense and verify that the relevant fields show errors and the receipt stays empty. Then save a 90,000-toman taxi expense paid by Sara and shared by all three. The receipt should list the expense, show a total of 90,000 tomans, and show Ali and Nima each paying Sara 30,000 tomans.

## Submission

The demo video is required. Have your coding agent run the end-to-end check on an emulator or Android device and record the screen with ADB. The recording should show group creation, adding members, form validation, and the saved expense and transfers on the receipt.

Fork the [starter repository](https://github.com/AmirhosseinAghighi/week3-project) on GitHub. Keep your fork public and push your finished code and `AGENTS.md` to it.

Submit `Week3_{STUDENT_NUMBER}.zip` with `transcript.md` (the Markdown export of your OpenCode conversations for this exercise), `repo.txt` (the URL of your public fork), `app-debug.apk`, and `demo.mp4`. In each relevant OpenCode terminal session, run `/export`, choose Markdown, and save the result. If you used multiple sessions, combine their exports in order in `transcript.md`.
