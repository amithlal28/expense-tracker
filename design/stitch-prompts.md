# Google Stitch prompts — Expense Tracker redesign

How to use:
1. Start a new Stitch project in **Mobile** mode and paste **Prompt 0** (design brief) first. It sets the style for everything after it.
2. Then paste the screen prompts **one at a time** (1 → 12), in the same project, so every screen reuses the same design system.
3. When the light set is done, paste **Prompt 13** to generate the dark versions.
4. Optional: Prompt 14 for tablet layouts, Prompt 15 for the home-screen widget.

Tip: if a screen drifts from the style, reply "Match the design system from the Home screen exactly" and regenerate.

---

## Prompt 0 — Design brief and design system

```
Design a professional, production-quality Android personal expense tracker app called "Expense Tracker". Audience: individuals in India who log daily spending in rupees (₹) and track a monthly budget. It must look like a polished, trustworthy fintech app from a top-tier product team: calm, precise, data-first, generous whitespace, no gimmicks, no glassmorphism, no heavy gradients, no neon.

Design system (use consistently on every screen):
- Platform: Android, Material 3 foundations, 360×800 phone frame, edge-to-edge with status bar.
- Typography: Inter. Numbers and amounts use tabular figures. Scale: Display 32/Bold for hero amounts, Title 20/SemiBold for screen titles, Section 13/SemiBold uppercase-free sentence case labels in muted grey, Body 15/Regular, Caption 12/Regular muted.
- Colour (light theme): background #F6F7F9, surface/cards #FFFFFF, primary brand #4F46E5 (indigo), on-primary #FFFFFF, text primary #0F172A, text secondary #64748B, dividers #E2E8F0, success #16A34A, warning #D97706, danger #DC2626. Category colours are muted, harmonious and accessible (no pure lime or pure yellow).
- Shape: cards 20px radius, list rows 16px, inputs and buttons 14px, chips fully rounded, bottom sheets 28px top corners.
- Elevation: flat cards with a 1px border #E2E8F0 or a very soft shadow; never both strong.
- Spacing: 8pt grid, 20px screen side margins, 12px between cards, 24px between sections.
- Icons: rounded outline icon set, 24px, consistent stroke.
- Components: primary filled button 52px tall full-width; secondary tonal button; icon buttons 44px; segmented control for period switching; filter chips; category badge = rounded square tile with the category emoji on a 12% tint of the category colour.
- Money formatting: "₹5,958", short form "₹19.5K"; negative or overspent values shown in danger red with the words "Over by".
- Tone of copy: sentence case everywhere, short and friendly ("Spent this week", "Left to spend").
- Accessibility: WCAG AA contrast, 48px minimum touch targets.

Use realistic sample data throughout: user "Alex"; categories Bills & Subs, EMI, Food, Games, Home, Loan, Personal, Petrol, Rent, Savings, Tithe, Travel; expenses like "Lunch at Asado Cafe ₹340 · Food", "SIP ₹5,000 · Savings", "Turf booking ₹165 · Games", "Pension ₹77 · Personal"; monthly budget ₹25,000 with ₹5,488 spent and 28 days left.

Start with the Home screen (described next) and keep this exact system for every screen I ask for afterwards.
```

---

## Prompt 1 — Sign in

```
Design the Sign in screen. Centred layout on the light background: app logo mark (simple wallet/receipt glyph in the indigo brand colour inside a rounded square), app name "Expense Tracker", one-line value proposition "Track every rupee. Stay on budget.", three small feature highlights in a row with icons (Charts, Budgets, Cloud sync), a full-width "Continue with Google" button with the Google "G" mark (white button with border, Google style), and a small privacy line with a lock icon "Your data is private and synced to your account". Include a loading state of the button (spinner, disabled) and an error snackbar "Sign-in failed. Try again."
```

## Prompt 2 — Home (chart view)

```
Design the Home screen (default view). From top to bottom:
1. Header: circular profile photo, "Good evening," small muted text above the name "Alex", settings icon button on the right.
2. Summary card (most prominent element): a segmented control Today / Week / Month / Year / All (Week selected); label "Spent this week"; big amount "₹5,958"; on the right a compact circular budget ring showing "₹19.5K left"; under it a thin budget progress bar with "₹5.5K of ₹25K budget" on the left and "28 days left" on the right. Tapping the ring opens budget details.
3. Section header "Spending" with a 3-option icon toggle on the right: Chart / List / Table (Chart selected).
4. Filter row: a period dropdown chip ("This week") and a category dropdown chip ("All categories").
5. Spending breakdown card: a clean donut chart (thin ring, small gaps between slices, total "₹6.0K" in the centre with label "Total") and a category breakdown list next to it — each row: colour dot, emoji + category name, percentage, amount, aligned in columns (Savings 83% ₹5,000; Food 12% ₹716; Games 2% ₹165; Personal 1% ₹77). Show "4 categories" in the card header.
6. Bottom: a floating bottom bar with Search (left), a prominent circular "+" Add expense button (centre), and Transactions (right).
Also show the state where a slice is tapped: the slice is emphasised, other slices dimmed, centre shows "Food · ₹716 · 12%", and the matching list row is highlighted.
```

## Prompt 3 — Home (list and table views)

```
Design two variants of the Home screen below the summary card, keeping the header, summary card, section header, filters and bottom bar identical to the chart view:
A) List view selected: expense rows, each with a category badge (emoji tile), expense name (bold), a second line "Food · 02 Dec 2026", an optional third line note in muted text ("Asado Cafe Zomato"), and the amount right-aligned. Show 6–7 rows. Indicate swipe actions: swipe right reveals an indigo "Edit" action, swipe left reveals a red "Delete" action (show one row mid-swipe).
B) Table view selected: a compact data table card with columns Date | Item | Category (emoji) | Amount, zebra-free, thin dividers, amounts right-aligned with tabular numbers.
Also design the empty state for both: illustration-free, an icon in a soft circle, "No expenses yet", "Add your first expense or change the filters", and an "Add expense" button.
```

## Prompt 4 — Home (search mode)

```
Design the Home screen in search mode: the summary card stays, below it a full-width search field with a search icon, placeholder "Search by name, amount or note" and a clear (×) button. Show three states: (1) empty query with a hint "Type to search this period", (2) results — matching expense rows in the same style as the list view with the matched text highlighted, (3) no results — "No matches for 'pizza'" with a suggestion to change the period filter. The bottom bar's Search item is active.
```

## Prompt 5 — Filters, month picker and date range

```
Design the filter interactions for Home and Transactions:
1. Period dropdown menu opened from the "This week" chip: Today, This week (checked), This month, This year, All time, a divider, "Select month…", "Custom period…".
2. Category multi-select dropdown: "All categories" at the top, then each category with its emoji and a check mark for selected ones (two selected); the chip label reads "2 categories".
3. Month picker dialog: year switcher with previous/next arrows ("2026"), a 3×4 grid of months (Jan–Dec), the current month highlighted, Cancel button.
4. Custom period: full-screen date-range picker with a top bar (close icon, title "Select period", "Save" text button), month calendar with a selected range highlighted.
```

## Prompt 6 — Add / Edit expense (bottom sheet)

```
Design the "New expense" bottom sheet over a dimmed Home screen. Contents: drag handle; title "New expense" with a close icon; a large centred amount input "₹0" with the currency symbol (numeric keypad style focus); "Name" text field; "Category" section with wrapping chips, each chip = emoji + name, one selected (filled with a tint of its category colour and a check), plus a dashed "+ New category" chip at the end; a "Date" row showing "03 Dec 2026" with a calendar icon and chevron (opens a date picker); an optional "Note" multi-line field; a full-width primary "Save expense" button pinned at the bottom above the keyboard.
Also show: (a) validation state — "Enter an amount", "Name is required", "Pick a category" in red under the fields; (b) the edit variant titled "Edit expense" with values filled in and the button "Save changes"; (c) the date picker dialog for the Date row.
```

## Prompt 7 — Transactions

```
Design the Transactions screen. Top app bar with a back arrow and title "Transactions". Below it a period filter chip ("This week"). A summary card: "This week", "8 transactions", total "₹5,958" right-aligned. Then a list grouped by day with sticky day headers ("Yesterday", "1 Dec 2026", "30 Nov 2026") each showing the day total on the right, and expense rows under each header (category badge, name, category, note, amount). Rows support swipe to edit / delete. Include a delete confirmation dialog: "Delete expense?", "This can't be undone.", Cancel / Delete (red). Include the empty state "No transactions in this period".
```

## Prompt 8 — Budget overview

```
Design the Budget screen (monthly budget details). Top app bar: back arrow, title "Budget", an "Edit" tonal button on the right. Hero card: a large progress ring showing "₹19.5K" "Left to spend" in the centre and "28 days left" under it; below the ring two stat tiles side by side: "Spent ₹5.5K" and "Budget ₹25.0K". Section "Splits": each split is a card for a group of categories with its own limit — header with category emojis and names (e.g. "🍕 Food · 🎮 Games"), "Left to spend ₹4.5K" in green, a progress bar, "₹500 of ₹5,000", and an expand chevron. Show one split expanded listing its expenses (name, date, amount). Show one split overspent: red border accent, "Over by ₹1,200" in red, full red progress bar. Also design the "no budget yet" state: icon, "No budget yet", "Set a monthly budget to see what's left to spend", button "Set up budget".
```

## Prompt 9 — Budget setup

```
Design the Budget setup screen. Top app bar: back arrow, title "Set up budget". Card "Total monthly budget" with a large ₹ amount input ("25,000"). Section "Splits" with cards: each has an amount input ("₹5,000"), "20% of total" helper with a thin bar, a remove (×) icon button, and wrapping category chips to assign categories to that split (selected chips filled; chips already used by another split shown disabled with a small "in use" hint). A dashed full-width "+ Add split" button. A sticky footer above the navigation bar showing an allocation summary — "Unallocated ₹3,000" in green, or the error state "Over-allocated by ₹2,000" in red with the message "Splits add up to more than the total budget" — and a full-width primary "Save budget" button (disabled when invalid, loading spinner while saving). Also show the "Discard changes?" dialog with Keep editing / Discard (red).
```

## Prompt 10 — Settings

```
Design the Settings screen. Top app bar: back arrow, title "Settings". Profile card: photo, name "Alex", "Signed in with Google". Section "Appearance": a "Theme" row with a Light / Dark / System segmented control; a "Country and currency" row showing "India (₹)" with a chevron. Section "Data": "Manage categories" (subtitle "Add, edit or remove categories"), "Monthly budget" (subtitle "Set limits for each category"). Section "Account": "Sign out" in red. Footer: "Expense Tracker · v1.0.0" in muted text. Also design: (a) the Country and currency picker dialog — searchable list of countries with flag emoji, currency name and symbol, the current one checked; (b) the sign-out confirmation dialog "Sign out?" Cancel / Sign out (red).
```

## Prompt 11 — Manage categories

```
Design the Manage categories screen. Top app bar: back arrow, title "Categories" with a small count badge "14". A list of category rows: category badge (emoji on tinted tile), name, a small colour dot with the colour name, and edit (pencil) and delete (trash) icon buttons. A floating "+" add button at bottom-right. Include the delete confirmation dialog "Delete category?" — "Food will be removed. This can't be undone." Cancel / Delete (red). Include the empty state "No categories yet" with an "Add category" button.
```

## Prompt 12 — Add / Edit category (bottom sheet)

```
Design the "New category" bottom sheet. Drag handle, title "New category", a live preview chip at the top showing the emoji and name in the chosen colour, a "Name" field, an "Emoji" field (single emoji), a colour palette grid of 12 harmonious swatches (2 rows of 6) with the selected one ringed and checked, and a full-width "Save category" button (disabled until name and emoji are filled). Also show the edit variant "Edit category" with "Save changes".
```

---

## Prompt 13 — Dark theme

```
Create dark-theme versions of every screen in this project with the same layout and components. Dark palette: background #0B0F17, surfaces/cards #131A24 with 1px border #1F2937, elevated surfaces #1A2230, primary #818CF8 (indigo, lighter for contrast), on-primary #0B0F17, text primary #F1F5F9, text secondary #94A3B8, dividers #1F2937, success #22C55E, warning #F59E0B, danger #F87171. Keep category colours but slightly desaturate them so they sit well on dark surfaces. Keep WCAG AA contrast.
```

## Prompt 14 — Tablet layouts (optional)

```
Create tablet (800×1280, portrait) layouts for Home, Transactions, Budget and Settings. Keep content in a centred column with a maximum width of 640px on Settings and Transactions. For Home use two columns: left column = header, summary card and filters; right column = the spending breakdown (donut + category list) or the expense list/table. Bottom bar becomes a compact centred floating bar.
```

## Prompt 15 — Home-screen widget (optional)

```
Design an Android home-screen widget (4×2) for the app: "This month" label, total spent "₹5,488", a thin budget progress bar with "₹19.5K left", and a small "+" button to add an expense. Light and dark variants, matching the app's design system.
```
