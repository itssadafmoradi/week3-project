# Design notes — Expense Splitter (Community)

Source file: [Expense Splitter (Community)](https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-)
File key: `dY7WJK9dseSahj1NJszo5Y`

Frames listed in `docs/figma-links.txt`. Component and token names follow `docs/DesignMapping.md`.

## How these notes were taken

The Figma MCP server (`get_design_context`, `create_session`, and the `figma-design-to-code` skill resource) returned HTTP 451: Figma is not available in this location. No design-context call succeeded, so these notes are **not** a Figma Dev Mode dump.

What was inspected instead, once per frame:

- Public oEmbed for each node (`https://www.figma.com/api/oembed?url=...`). Each returned a node-specific thumbnail of the frame.
- Those six thumbnails were downloaded and read visually.
- Exact pixel gaps, auto-layout padding, and named text styles could not be read from the file. Spacing, color, and type below are mapped to the project tokens that already match the frames (`ui/theme/Dimens.kt`, `Color.kt`, `Type.kt`, `Theme.kt`) and to the existing Home implementation. Do not treat a token mapping as a measured Figma value unless it is marked as visible.

All six frames are light-mode phone screens on `Surface` (`#F5FBF8`). No dark-mode frame is in the link list. Copy is English except the home title, which is Persian and renders RTL.

## Shared chrome

| Piece | What the frames show | Token / component |
|---|---|---|
| Screen fill | Pale mint-white | `Surface` `#F5FBF8` |
| Title text | Near-black | `OnSurface` `#171D1B` |
| Secondary text | Dark gray-green | `OnSurfaceVariant` `#3F4946` |
| Field outline (rest) | Gray-green stroke, rounded | `Outline` `#6F7976`, `CornerRadius` 12 |
| Field fill | Same as the screen, not a gray well | `Surface` |
| Primary action | Deep teal fill, white label, full width, pill | `Primary` `#006A60`, `OnPrimary` `#FFFFFF`, `PrimaryButton` |
| Secondary action | Transparent fill, teal label, gray outline, pill | `SecondaryButton` (outlined) |
| FAB | Teal-green circle, white `+`, bottom-end, soft shadow | `Primary` / `OnPrimary`, Material FAB |
| Screen inset | Content does not touch the screen edge | `ScreenPadding` 16 |
| Stack gap | Fields and sections are separated by a consistent medium gap | `spacingMd` 16 between fields; `spacingSm` 8 between a label and its supporting line, and between list cards |
| Control height | Inputs look taller than the buttons; buttons are a single text line | `FieldHeight` 56, `ButtonHeight` 48 |
| Type | Screen titles largest and semi-bold; section titles smaller semi-bold; body and supporting lines regular | `titleLarge` 22/28 SemiBold, `titleMedium` 16/24 SemiBold, `bodyLarge` 16/24, `bodyMedium` 14/20, `labelLarge` 14/20 Medium |

Top bars have no colored app-bar fill. They sit on `Surface`. Home has a title only. Add Expense and Receipt have a back arrow then the title.

## 1) Home — Empty

- URL: https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-45
- Node: `26:45`
- Thumbnail: blank pale `Surface`. No readable text, no FAB, no dialog.

The published thumbnail for this node is an empty surface. It does not show the empty-state sentence that `HomeScreen` already renders (`No groups yet. / Tap the + button to create one.`, `bodyLarge`, centered). Treat that sentence as existing app copy, not as text confirmed in this frame.

State: no groups. No list rows.

## 2) Home — New Group

- URL: https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-53
- Node: `26:53`

A modal over the home screen. The page behind is dimmed gray. The home title and FAB stay visible.

### Visible text

| Text | Role |
|---|---|
| گروه‌ها | Home top-bar title, RTL, `titleLarge`, `OnSurface` |
| New Group | Dialog title, centered, `titleLarge` |
| Group name | Empty `TextInput` label |
| Cancel | `SecondaryButton`, enabled, teal label |
| Create | `PrimaryButton`, disabled |
| + | FAB content description target "New group" |

### Layout

- Dialog card: `Surface` fill, large corner radius (`AppShapes.large` = 24, from `spacingLg`), centered, inset from the screen sides (Home uses `fillMaxWidth(0.85f)`).
- Inner padding around the title, field, and buttons: `spacingLg` (24).
- Vertical gap between title, field, and button row: `spacingMd` (16).
- Buttons share one row. Cancel is on the start side, Create on the end side, equal width, gap `spacingSm` (8).
- FAB stays at the bottom end, above the dialog scrim.

### State

- Group name is empty.
- Cancel is enabled (outlined, teal "Cancel").
- Create is disabled: pale gray-green fill, muted gray label. This is the empty-name state. Home already enables Create only when the name is not blank.

## 3) Home (with groups)

- URL: https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-35
- Node: `26:35`

### Visible text

| Text | Role |
|---|---|
| گروه‌ها | Top-bar title |
| Northern trip | `GroupRow` headline, `titleMedium`, `OnSurface` |
| 3 members · 2 expenses | Supporting line, `bodyMedium`, `OnSurfaceVariant`. Separator is a middle dot `·` with spaces |
| + | FAB |

### Layout

- One tappable row under the app bar, start-aligned, inset by `ScreenPadding`.
- No card fill, divider, or trailing chevron is visible. The row is text on `Surface`.
- Headline then supporting line, stacked tightly (a `ListItem`, about `RowHeight` 64).
- FAB bottom-end, same as the new-group frame: teal circle, white plus, shadow.
- The sample group is "Northern trip" with 3 members and 2 expenses. That matches the receipt sample (Taxi fare + Lunch).

### State

- List is non-empty. The empty-state message is not shown.
- The create dialog is closed.

## 4) Add Expense

- URL: https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-2
- Node: `26:2`

Valid, filled form. This is the screen students build from `GroupScreen`.

### Visible text

| Text | Role | Style |
|---|---|---|
| ← | Back | Icon, `OnSurface` |
| Add expense | Screen title | `titleLarge` |
| Northern trip | Group name under the app bar | `titleMedium` |
| Expense title | `TextInput` label | floating label |
| Taxi fare | `TextInput` value | `bodyLarge` |
| Amount (tomans) | `NumberInput` label | floating label |
| 90000 | `NumberInput` value, no thousands separator | `bodyLarge` |
| Payer | `SelectInput` label | floating label |
| Sara | Selected payer | `bodyLarge` |
| Split among | Section title | `titleMedium` |
| Split equally among selected members. | Section support | `bodyMedium`, `OnSurfaceVariant` |
| Sara / Ali / Nima | Participant names, each on its own row | `bodyLarge` |
| Member name | Empty `TextInput` label | — |
| Add member | `SecondaryButton` | teal label |
| Save expense | `PrimaryButton`, full width | white on `Primary` |

### Layout, top to bottom

1. Top bar: back arrow, then "Add expense". No overflow menu.
2. Group name, start-aligned, `ScreenPadding` from the edges.
3. Expense title field, full width.
4. Amount field, full width. Label includes the unit: "Amount (tomans)".
5. Payer field, full width, trailing chevron. It is a `SelectInput`, not free text.
6. "Split among" heading, then the one-line explanation directly under it.
7. Three checkbox rows. Each row is a square checkbox then the name. Checked boxes are filled `Primary` with a white check. Rows are stacked with a clear gap, larger than the gap inside a single field.
8. A row: member-name field (about two thirds) and "Add member" (about one third), same vertical center, gap `spacingSm`.
9. "Save expense" pinned to the bottom, full width, horizontal inset `ScreenPadding`. It is not inline with the form fields; the form scrolls above it.

### State

- Title "Taxi fare", amount "90000", payer "Sara".
- Sara, Ali, and Nima are all checked.
- Member name is empty, and that field is not in error.
- No error lines are visible.
- Save expense is enabled.

## 5) Add Expense — Errors

- URL: https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-99
- Node: `26:99`

Same screen as frame 4 after a failed save (and a failed add-member). Every validated control is in error at once.

### Visible text

| Field | Value shown | Error under the field |
|---|---|---|
| Expense title | empty | Enter an expense title. |
| Amount (tomans) | 0 | Enter a whole amount greater than zero. |
| Payer | placeholder "Select a payer" (not a floating-label-only empty) | Select who paid. |
| Split among | Sara, Ali, Nima all unchecked | Select at least one participant. |
| Member name | empty | Enter a name to add a member. |

Section copy is unchanged: "Split among" and "Split equally among selected members." Buttons stay "Add member" and "Save expense". Header and group name are unchanged.

### Error styling

- Error color is `Error` `#BA1A1A` (a red, not the theme teal).
- The field outline turns red.
- The floating label turns red ("Expense title", "Amount (tomans)", "Member name").
- The message sits just under its control, start-aligned, smaller than body text (`labelMedium` 12/16), red.
- Amount keeps the value "0" in the normal value color; only the chrome and the message go red.
- Payer shows "Select a payer" as the field value in `OnSurface`, with a red outline and a red chevron. The "Payer" label is not clearly floating above that sentence in this state.
- Unchecked boxes are outlined in red, not `Outline`. Names stay `OnSurface`.
- The participant error is under the last checkbox (Nima), not under the section title.
- The member-name error is under the text field only. "Add member" keeps a normal gray outline and teal label. It is not an error button.
- "Save expense" stays enabled and primary. The frame does not disable it; invalid input is shown as field errors instead.

### What this state implies

- Title: required, non-blank.
- Amount: whole number, strictly greater than zero. "0" is the example of invalid.
- Payer: required, and must be one of the current members. Empty selection uses the sentence "Select a payer".
- Participants: at least one checked member.
- Member name: validated when adding a member, not only when saving the expense. Empty name on add shows "Enter a name to add a member."
- Messages are full sentences with a period, placed beside (under) the field they describe.

## 6) Receipt

- URL: https://www.figma.com/design/dY7WJK9dseSahj1NJszo5Y/Expense-Splitter--Community-?node-id=26-71
- Node: `26:71`

The group after expenses exist. Sample data is the Northern trip, not the single 90,000 taxi case in `AGENTS.md`.

### Visible text

| Text | Role |
|---|---|
| ← Receipt | Top bar, `titleLarge` |
| Northern trip | Summary card title, `titleMedium` |
| Total spent | Summary label, `bodyMedium` |
| 150,000 tomans | Total, `titleLarge`, `OnSurface` |
| Expenses | Section title, `titleMedium` |
| Taxi fare | Expense title, `titleMedium` |
| Paid by Sara · 3 participants | Expense support, `bodyMedium`, `OnSurfaceVariant` |
| 90,000 tomans | Expense amount, end-aligned, `bodyLarge` |
| Lunch | Expense title |
| Paid by Ali · 3 participants | Expense support |
| 60,000 tomans | Expense amount |
| Who pays whom | Section title, `titleMedium` |
| Payments that settle all balances. | Section support, `bodyMedium` |
| Nima pays Sara | Transfer, `titleMedium` |
| 40,000 tomans | Transfer amount, `Primary` (teal), end-aligned |
| Nima pays Ali | Transfer |
| 10,000 tomans | Transfer amount, teal |
| Add expense | Bottom `PrimaryButton` |

### Layout

- Top bar matches Add Expense: back arrow, then title. No group name in the bar; the name is inside the summary card.
- Summary card: `PrimaryContainer` `#9CF2E5`, text `OnSurface` (the large total is near-black, not `OnPrimaryContainer`). Corner radius about `CornerRadius` (12). Padding inside the card is about `spacingMd`.
- Card content is stacked and start-aligned: group name, "Total spent", then the amount on its own line. The amount uses a thousands separator and the word "tomans".
- "Expenses" heading, then one card per expense.
- Expense card: `SurfaceVariant` `#DBE5E0`, radius about 12, padding about `spacingMd`.
- Inside an expense card: title at the start, amount at the end on the same line; supporting line under the title only ("Paid by {name} · {n} participants").
- "Who pays whom", then the supporting sentence, then one card per transfer.
- Transfer card: same `SurfaceVariant` fill. "{from} pays {to}" at the start in `OnSurface`; "{amount} tomans" at the end in `Primary`.
- Vertical gap between cards is `ListItemSpacing` (8). Gap between a section title and the first card is similar.
- "Add expense" is a full-width primary button at the bottom, same placement as "Save expense".

### Numbers in this sample

- Taxi fare 90,000 paid by Sara, 3 participants.
- Lunch 60,000 paid by Ali, 3 participants.
- Total spent 150,000 tomans.
- Transfers: Nima pays Sara 40,000; Nima pays Ali 10,000.
- Amounts on the receipt use `#,###` grouping. The amount field on Add Expense does not (it shows `90000`).

### States the frame does not show

- Empty group (no members).
- Group with members but no expenses.
- A group where balances are already even ("no payments to settle").
- The frame always has both an expense list and a transfer list. Those empty cases still need copy in the screen, but it is not in this design.

## Component checklist

| UI in the frames | Use this | Do not invent |
|---|---|---|
| Save expense, Add expense, Create | `PrimaryButton` | a new filled button |
| Cancel, Add member | `SecondaryButton` | a text button |
| Expense title, Group name, Member name | `TextInput` | a raw `OutlinedTextField` |
| Amount (tomans) | `NumberInput` | a decimal field |
| Payer | `SelectInput` | `TextSelectInput` (that one is not in these frames) |
| Home row | `GroupRow` | a new list component |
| Colors, type, spacing | theme tokens | raw hex, sp, or dp in screen code |

`Inputs.kt` does not currently expose an error parameter. These notes only record the design. They do not change that API.

## Copy to keep exact

- Home title: `گروه‌ها`
- Dialog: `New Group`, `Group name`, `Cancel`, `Create`
- Add expense: `Add expense`, `Expense title`, `Amount (tomans)`, `Payer`, `Split among`, `Split equally among selected members.`, `Member name`, `Add member`, `Save expense`
- Errors: `Enter an expense title.` / `Enter a whole amount greater than zero.` / `Select who paid.` / `Select at least one participant.` / `Enter a name to add a member.`
- Payer empty value: `Select a payer`
- Receipt: `Receipt`, `Total spent`, `Expenses`, `Paid by {name} · {count} participants`, `Who pays whom`, `Payments that settle all balances.`, `{from} pays {to}`, `{amount} tomans`
- Home row support: `{n} members · {n} expenses`
