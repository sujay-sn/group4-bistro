# Frontend redesign: critique and plan

Draft, Dec 14 2026. Covers `code/frontend` (React 19 + Vite, plain CSS, no router). Built on branch `feature/frontend-redesign`; the plan below is kept as the design record.

## What the frontend is for

Group 4 Bistro has two kinds of viewer:

- **Restaurant staff** (waiter, chef, manager). Officially, the frontend is their tool: take an order, cook it, check it out.
- **The grader, during the demo.** They need to watch the patterns work together: the order changing state, the kitchen screen updating live, undo, the pricing options changing the bill.

So the frontend's one job is to **make the order's journey visible**: a ticket goes from the waiter to the kitchen line to the till, and every pattern touches it along the way. Right now the frontend works, but it hides that journey.

---

## Critique of the current frontend

Based on running the app (desktop and 375px mobile) as manager, with orders in every state, and reading every file in `src/`.

### Visual identity

- **The palette is the generic AI default.** `#faf8f5` cream with a `#b4532a` terracotta accent is the most common "warm restaurant" look an assistant produces. Only the name "Bistro" says restaurant.
- **The only font is `system-ui`, with no type scale.** Page titles, table numbers, prices and order ids all use the same face at almost the same sizes. Prices aren't tabular, so columns of money don't line up.
- **Everything is the same rounded white card with a beige border, and everything is a pill.** Nav tabs, add-on chips, status badges, secondary buttons and the "Find order" button share one shape. `nav-btn active` doubles as the primary action style, so the active nav tab and "Kitchen accepted" look identical.
- **State colours carry no information.** PREPARING and READY get the same terracotta outline, and SERVED and PAID the same green. PLACED is grey. The State pattern is a headline pattern, yet you can't tell the states apart at a glance.
- **Ad hoc colours.** `#c0392b` is hard-coded in five places, and `--danger` exists only inside `.kitchen` in dark mode.

### Shell and navigation

- **No URLs.** Reloading always returns to Menu, and the kitchen can't be opened on a second screen at `/kitchen`. That second screen is the most convincing way to show the Observer pattern live, with one laptop as POS and a projector as kitchen.
- **"manager · manager"**: username and role are the same word for every demo account, so it reads as a bug.
- **On mobile the header wraps to three rows (~180px).** On the POS, the ticket sits below all 13 dish cards, so you add dishes without seeing what you've added.

### Waiter POS

- **Table is an empty number input.** You only find out it's needed when "Place order" fails.
- **Every add-on chip shows on every line**, including Combo on a soup and Extra Cheese on lemonade. Each line carries four chips and the ticket gets noisy fast.
- **The waiter has the kitchen's buttons.** Open orders show "Kitchen accepted" and "Mark ready", which are the kitchen's moves, next to "Send to kitchen", which is the waiter's. "Kitchen accepted" is disabled with only a tooltip to explain why.
- **"Orders this shift" is a long column of same-looking cards below the fold.** There's no grouping by state or table, so finding "what's ready to serve" means reading every badge.

### Kitchen

- **The kitchen notes never reach the kitchen.** The waiter types "No onions", but `/api/kitchen/queue` only sends item strings, so the cook never sees it. This is the most important functional gap on the page.
- **Add-ons are joined into one wrapped sentence** ("Classic Cheeseburger + Extra Cheese + Combo"). Real kitchen tickets put each modifier on its own indented line, and that layout would also show the Decorator wrapping.
- **No sense of time.** No ticket shows how long it's been waiting, so "oldest first" is only something you're told.
- **Cancel sits at the same weight right next to the main action**, with no confirmation.
- **"Undo last action" doesn't say what it will undo.** It's the Command pattern's showcase, and the button gives no hint which command is on top of the stack.
- **"Latest updates" sits below the rail**, out of sight once there are more than four tickets.

### Checkout

- **You have to type an order id from memory**, even though the app already knows which orders are SERVED.
- **The receipt only appears after you pay.** Choosing Happy hour or Student discount has no visible effect until the money is taken, so the Strategy pattern's effect is invisible until it's too late to compare.
- **After paying, the order card and the receipt show the same lines twice.** The line "Regular price $22.00" reads like a duplicate of the subtotal.

### Menu (guest-facing)

- **Internal ids (`S101`, `M204`) are shown to guests.**
- The nested categories (Mains > Pasta, From the Grill) are the Composite pattern, and they're there, but only as a faint left border.

### Code

- One 180-line global stylesheet, with class names reused for unrelated purposes (`nav-btn`, `chip`, `item-name`).
- `money()` is copied into two files, and the order card markup is copied between the POS and Checkout.
- Accessibility basics: there are no designed focus styles, important info is set in 0.8rem `.small`, and status is shown by colour plus all-caps text only.

What works and should stay: the SSE live updates, the dark mode support, the role-based landing page, the clear error messages from the API, and the one-click demo accounts.

---

## Direction: "The pass"

In a restaurant, the **pass** is where the kitchen and the floor meet: a steel counter, a rail of paper tickets and a heat lamp. Everything in this app is about one object travelling across it, the **order ticket**. The redesign makes that ticket a real, recognisable object and lets it travel.

### Signature: one ticket, three places

A single `Ticket` component, styled as **thermal-printer paper**, appears in all three staff screens:

| Where | What the ticket does |
|---|---|
| Take order (POS) | **Prints** as you build it: each dish adds a line, and each add-on adds an indented `+ Extra Cheese  1.50` line beneath it. The Builder and Decorator are visible without being labelled. |
| Kitchen | **Clips onto the rail**, oldest left, with a waiting timer and the kitchen notes printed at the bottom. READY tickets move to the pass, under an amber heat-lamp glow. |
| Checkout | **Becomes the receipt**: subtotal, then the pricing line, then the order-type charge, then amount due. These are the Template Method steps, one line each, and they update live as options are picked. A **PAID** stamp lands on it when the payment goes through, with the POS terminal's approval code beneath (the Adapter). |

The order's state is shown as a **rubber stamp** on the ticket (`PLACED`, `PREPARING`, `READY`, `SERVED`, `PAID`, `CANCELLED`), using the exact state names from the code so the grader can match screen to class. A state change is the one deliberate animation in the app: the new stamp lands with a short press. With `prefers-reduced-motion` it simply appears.

**The aesthetic risk:** only the ticket is physical (paper, monospace print, a torn bottom edge, ink stamps). Everything around it stays flat, quiet and digital. If the paper treatment spreads to buttons, headers or the background, it turns into a costume, so the rule is strict: only the ticket is paper.

### Colour: steel, paper, ink, and colour means state

Not cream and terracotta. The palette comes from the back of house:

| Token | Hex | Use |
|---|---|---|
| `--steel` | `#DFE3E6` | Staff screen background (the counter) |
| `--paper` | `#FBFBF8` | Tickets, and the guest menu background |
| `--ink` | `#1E2230` | Text, primary buttons, PLACED stamp (thermal print is blue-black, not pure black) |
| `--carbon` | `#2C4FA0` | PREPARING (carbon-copy order-pad blue) |
| `--lamp` | `#E9A21A` | READY (the heat lamp at the pass) |
| `--paid` | `#2E7A4E` | SERVED outline, PAID stamp |
| `--void` | `#C41E3A` | CANCELLED, refusals, destructive actions |

**Rule: the interface chrome has no accent colour.** Primary buttons are solid ink. The only colour on a staff screen is order state, so a glance at the kitchen tells you what's cooking (blue) and what's waiting under the lamp (amber). This turns the State pattern into the colour system.

Dark mode: the counter goes to dark steel (`#16191C`), but **tickets stay paper**, dimmed to `#E8E8E2`. Paper doesn't turn black at night, and keeping it light keeps the ticket recognisable as the same object.

Guest Menu page: `--paper` background instead of steel, so the guest-facing page reads differently from the staff screens.

### Type

| Role | Face | Why |
|---|---|---|
| Display | **Big Shoulders Display** (condensed, 700–800) | Chicago kitchen-signage letterforms. Used **only** for table numbers on tickets ("TABLE 7", large) and page titles. A cook reads table numbers from across the line. |
| Body / UI | **Atkinson Hyperlegible Next** | Designed for fast, unambiguous reading (1/l/I, 0/O), which suits staff glancing mid-service. |
| Ticket print, prices, ids | **Martian Mono** (condensed width) | Looks like a receipt printer and gives tabular figures, so money columns line up. |

Scale (rem): 0.8125 caption · 1 body · 1.25 section · 2 page title · 3.5 table number on tickets. Self-host the fonts (Fontsource packages or files in `public/fonts`) so the demo works without internet.

### Layout per screen

**Shell:** a single slim bar with the wordmark, then *Take order · Floor · Kitchen · Checkout*, *Menu* pushed right, and a role chip ("Waiter", with the username in a tooltip). Under 768px it becomes a bottom tab bar. Routing is hash-based (`#/kitchen`) and hand-written, so no new dependency.

**Take order**

```
┌ Table ─────────────────────────────────────────────────────────┐
│ [1] [2•] [3] [4••] [5] [6] [7•] [8] [9] [10] [11] [12]         │  dots = open orders, in state colour
├──────────────────────────────────────────┬─────────────────────┤
│ Starters │ Mains │ Desserts │ Beverages  │  ┌ TABLE 4 ────────┐ │
│ ┌───────┐┌───────┐┌───────┐              │  │ Cheeseburger    │ │
│ │Garlic ││Wings  ││Soup   │              │  │   + Extra Cheese│ │
│ │ 6.50  ││ 9.75  ││ 7.25  │              │  │   + Combo       │ │
│ └───────┘└───────┘└───────┘              │  │ Lemonade        │ │
│                                          │  │ NOTE no onions  │ │
│                                          │  │ TOTAL     25.75 │ │
│                                          │  └╲╱╲╱╲╱╲╱╲╱╲╱╲╱╲╱╲┘ │
│                                          │  [ Place order ]    │
└──────────────────────────────────────────┴─────────────────────┘
```

- Pick the table from a strip of numbered table buttons. Tables with open orders show a dot in their state colour.
- Category tabs replace one long scroll of every dish.
- Tap a ticket line to open its add-on tray. No chips on every line.
- On mobile the ticket collapses into a bottom sheet ("Table 4 · 3 items · $25.75").

**Floor** (new; this is the "Orders this shift" list, moved off the POS)

```
 PLACED          PREPARING        READY             SERVED
 ┌ T4 ────┐      ┌ T7 ────┐       ┌ T2 ──── lamp ┐  ┌ T8 ────┐
 │ ...    │      │ ...    │       │ ...          │  │ ...    │
 [Send to kitchen]                [Mark served]     [Check out →]
```

Open orders sit in lanes by lifecycle state. Lane order is the real state order, so position carries meaning. **Each ticket offers only the waiter's legal next move.** Kitchen moves aren't the waiter's to make here. "Check out →" opens `#/checkout/ORD-1012` with the order already loaded. When the backend refuses a move (409), the message prints on that ticket in `--void`.

**Kitchen**

```
═══ rail ═══════════════════════════════════════════╦══ THE PASS ═══
 ┌ TABLE 5 ┐ ┌ TABLE 3 ┐ ┌ TABLE 4 ┐ ┌ TABLE 7 ┐   ║  ┌ TABLE 2 ┐
 │ 04:12   │ │ 07:40   │ │ 01:05   │ │ 06:22   │   ║  │ Salmon  │  amber glow
 │ Burger  │ │ Salmon  │ │ ...     │ │ Penne   │   ║  └─────────┘
 │  + X Chz│ │         │ │         │ │  + Spicy│   ║  Waiting for
 │ [Start] │ │ [Ready] │ │ [Start] │ │ NOTE: no│   ║  the waiter
 └─────────┘ └─────────┘ └─────────┘ │ onions  │   ║
                                     └─────────┘   ║
────────────────────────────────────────────────────────────────────
 14:02 ORD-1010 sent · 14:03 ORD-1011 now preparing · …   [Undo: send ORD-1010]
```

- Tickets hang from a steel rail. The waiting timer turns `--void` after a threshold, say 10 minutes.
- Cancel moves into a small overflow on the ticket and asks for confirmation.
- The updates feed becomes a one-line ticker pinned to the bottom. The undo button names the command it will reverse, using the last command event seen on the stream.

**Checkout**

```
┌ Ready to check out ─┐   ┌ receipt (live) ──────────────┐
│ T2  ORD-1012  22.00 │   │ TABLE 2 · ORD-1012           │
│ T8  ORD-1006  15.75 │   │ Grilled Salmon        22.00  │
└─────────────────────┘   │ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─  │
 Order type               │ Subtotal              22.00  │
 [Dine-in] [Takeout]      │ Happy hour  −20%      −4.40  │
 Pricing                  │ Service charge 10%    +1.76  │
 [Regular] [Happy] [Stu]  │ AMOUNT DUE            19.36  │
 [ Pay $19.36 ]           │            ╔═PAID═╗          │
                          │ POS-48215 approved           │
                          └──────────────────────────────┘
```

- Pick from the SERVED orders instead of typing an id. Manual lookup stays as a fallback.
- The receipt is the only copy of the lines. No duplicate order card.
- The pay button states the amount.

**Menu (guests)**: paper background, Big Shoulders section heads, dish names in Atkinson, mono prices on dotted leaders, two columns on desktop. Nested categories are indented under their parent with a fine steel guide, so the Composite tree reads as structure. Item ids and item counts are hidden from guests and shown when signed in as staff.

**Sign in**: three role cards (Waiter, Chef, Manager), each with one line on what that role can do and a "Sign in as waiter" button. The username/password form sits underneath.

### Optional: the pattern lens

A switch in the footer, off by default. Pressing `P` also toggles it. When on, small mono tags appear next to the elements each pattern drives: `State` on stamps, `Decorator` on add-on lines, `Command` on undo, `Observer` on the live dot, `Strategy` on pricing options, `Composite` on menu sections. The product reads like a real tool by default, and the grader can turn on the annotations during the presentation. The tags are styled plainly so they don't compete with the ticket.

### Revisions made while planning

- I first drafted the stamps in kitchen slang ("FIRED", "UP", "86"). I dropped that for the code's state names, because AGENTS.md puts clarity first and the grader has to match the screen to `OrderState` classes.
- I first styled the pattern lens as masking-tape labels with marker handwriting. I cut that: it was a second signature competing with the ticket.
- I first merged Checkout into the Floor page. I kept it as its own route, reachable from Floor with the order loaded, so each teammate's page stays theirs.

---

## Backend asks (each needs its owner's OK)

These are small, but they cross ownership lines, so raise them with each owner before building. Each one also needs a `docs/CHANGELOG.md` line.

| Ask | Why | Area |
|---|---|---|
| Kitchen queue items include `notes`, plus each item's add-ons as a list rather than one joined string | Notes reach the cook, and modifiers print as indented lines | Kitchen (Ganesh) |
| Kitchen queue includes `sentAt` | Waiting timers survive a reload. Without it the client times from first sight, which resets on refresh | Kitchen (Ganesh) |
| `POST /api/checkout/quote` (same steps as checkout, no payment, no state change) | Live receipt and "Pay $19.36". Keeps pricing logic in the domain, not copied into JS | Checkout (Thejashvi) |
| Optional: which add-ons apply to which item kinds | No Combo on lemonade | Orders (Sakshi) |

If the quote endpoint doesn't happen, the receipt shows the known lines and fills in the pricing lines after payment. That's still better than today.

---

## Build plan

The frontend pages map to owners (POS: Sakshi, Kitchen: Ganesh, Checkout: Thejashvi, Menu and shell: Sujay). Either each owner restyles their page on top of the shared foundation, or one person does it all after a team heads-up. Decide before Phase C.

**Phase A: foundation** (`feature/frontend-foundation`). Visual change only, no behaviour change.
- `src/styles/tokens.css` (colour, type, spacing, radius), `base.css`, then one CSS file per component, ordered with `@layer tokens, base, components, pages` so specificity never fights.
- Self-hosted fonts.
- Hash router (`src/router.js`, ~30 lines) with deep links for every page and `#/checkout/:orderId`.
- Shared `src/lib/format.js` (`money`, elapsed time).
- Components: `Button` (primary / secondary / danger / quiet), `Segmented` (option groups), `StateStamp`, `Money`, `Tabs`.
- Designed `:focus-visible` ring, minimum body size 1rem, reduced-motion guard.

**Phase B: the ticket, then the Kitchen** (`feature/frontend-kitchen`). This is the biggest visual win and the live-demo screen, so it goes first.
- `Ticket` component with `variant="draft" | "rail" | "receipt"`, a torn edge, and the stamp slot.
- Rail and pass layout, waiting timers, notes, cancel confirmation, the ticker, and named undo.

**Phase C: Take order + Floor** (`feature/frontend-pos`).
- Table strip, category tabs, printing draft ticket, add-on tray, mobile bottom sheet.
- New Floor page with state lanes, waiter-only moves, and "Check out →".

**Phase D: Checkout** (`feature/frontend-checkout`). SERVED-order picker, live receipt, PAID stamp, approval code.

**Phase E: Menu + Sign in** (`feature/frontend-menu`). Paper menu with dotted leaders and the nested-category guide. Role cards on sign in.

**Phase F: polish.** Mobile pass at 375px, dark mode pass, a keyboard-only run through the whole demo story, and the optional pattern lens.

Each phase: `npm run build` plus a click-through of the demo story (sign in as waiter, place an order for table 4 with Extra Cheese, kitchen starts it in a second window, undo, mark ready, serve, check out with Happy hour, PAID) before opening the PR into `dev`.

## Open questions for the team

- Do we change who may make which moves (waiter no longer marks ready), or keep the current permissions and only restyle?
- Who builds each page: the owners, or one person after a heads-up?
- Is the quote endpoint acceptable for Template Method grading, given it runs the steps without the payment step? It could be a hook in the template.
