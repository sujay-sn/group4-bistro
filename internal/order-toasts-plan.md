# Plan: order-move toasts, and fitting them to card payments

Built on `feature/order-toasts`. Planned on `dev` after PR #14 (the redesign) and the merge of `feature/payment-stripe`.
Branch for the work: `feature/order-toasts`, cut from the latest `origin/dev`.

## What's there today

**Card payments (merged).** The Adapter now has two adaptees: the POS terminal and Stripe in
test mode. Checkout shows a third segmented control, **Payment**, only when the server says cards
are on (`GET /api/checkout/payment-options`). Stripe's card field mounts inside the controls panel,
turns the card into a `pm_...` id in the browser, and the server charges that id. The merge kept the
redesign: Ticket, Segmented, the live quote, BillRows, and the PAID stamp. The receipt line reads
"Card (Stripe): ..." and the card field takes its colours from our tokens.

- Cards appear only when `STRIPE_SECRET_KEY` and `STRIPE_PUBLISHABLE_KEY` are set as environment
  variables. Without them the Payment control is hidden and checkout works as before. Stripe.js
  loads from js.stripe.com, so card payment also needs an internet connection.
- I have not run a card payment myself yet; that needs the test keys.

**Order moves the screens hear about.** Every move goes through the Kitchen subject. The Kitchen
tells its observers, and one of those observers, `KitchenEventStream`, pushes the event to browsers
over SSE: `SENT_TO_KITCHEN`, `CANCELLED`, `SEND_UNDONE`, `CANCEL_UNDONE`, and `STATUS_CHANGED`
(carrying the new status). There are three gaps:

- **Paying makes no event.** A served order has already left the kitchen, so `checkout()` tells
  nobody. The result is a real bug: a second device's Floor page keeps showing the paid order in
  the Served lane until some other event makes it refresh. Its Checkout "Ready to pay" list has the
  same problem.
- **Each page opens its own stream.** Floor, Kitchen, Take order and Checkout each call
  `watchKitchen`. A toast layer that lives above the pages would open a second connection.
- **The events don't say who made the move.** A screen can't tell its own click from someone
  else's.

## Backend: one new event (Observer)

Add `PAID` to `OrderEvent`. `RestaurantFacade.checkout()` announces it through
`kitchen.notifyObservers(order, OrderEvent.PAID)` after a **successful** payment only; a declined
card leaves the order SERVED and announces nothing. Adding a constant is allowed by the contracts
rule. Because the switches are exhaustive, the compiler makes `KitchenDisplay` and `WaiterNotifier`
handle it: "table 4 paid".

- Tests: a paid order is announced to observers, a declined card is not, and the waiter notifier
  says "paid".
- Docs: a `docs/CHANGELOG.md` line, plus `PAID` in `internal/contracts/interfaces.md` and in the
  README's event list.
- This change fixes the stale Floor and Checkout lists on its own, before any toast exists.

Optional, for cleaner echo handling: add `by` (the signed-in role) to `KitchenStreamEvent`. I'd
skip it and suppress the echo in the browser instead (see the "Your own moves" section), since the
role is a web-layer idea that the domain event doesn't carry.

## Frontend: one feed, many listeners

**`lib/kitchenFeed.jsx`** holds one `EventSource` for the whole app (`KitchenFeedProvider` and
`useKitchenFeed(listener)`), and opens it only while someone is signed in. The pages switch from
`watchKitchen` to `useKitchenFeed`, so there's one connection instead of one per page. The Observer
shape is easy to see: one subject in the browser, and pages and toasts each subscribe.

**`lib/toasts.jsx`** has `ToastProvider` and `useToast()`, which returns `{ show, dismiss }`, and
`<ToastStack>` is mounted once in `App.jsx`. The provider subscribes to the feed and turns events
into toasts, using the rules below.

### Who hears what

Each toast is aimed at the person whose next move it creates. That reuses the rule the
backend already enforces, so the `nextStepRoles` on each order decide it.

| Event | Toast | Shown to | Tap goes to |
|---|---|---|---|
| `SENT_TO_KITCHEN` | New ticket · T4 · 3 items | Chef, manager | Kitchen |
| `STATUS_CHANGED` → PREPARING | T4 is cooking | Waiter who has T4 on the floor, manager | Floor |
| `STATUS_CHANGED` → READY | **T4 is ready at the pass** | Waiter, manager | Floor |
| `STATUS_CHANGED` → SERVED | T4 served · ready to pay | Manager, and the checkout screen | Checkout/ORD-x |
| `PAID` | T4 paid · $18.48 · card | Manager | Nothing |
| `CANCELLED` | T4 cancelled by the kitchen | Waiter, manager | Floor |
| `SEND_UNDONE` / `CANCEL_UNDONE` | T4 pulled back / T4 cooking again | Chef and waiter, manager | Kitchen / Floor |

- READY is the one that matters most, since it means food is going cold. It stays up for 10
  seconds instead of 5, uses the lamp colour, and the stack keeps it above routine toasts.
- `PAID` needs the payment method. Either add it to the event, or fetch the order (one
  `getOrder` call). I'd start without the method: "T4 paid · $18.48".

### Your own moves

When you click "Start cooking", the ticket moves on your own screen, so a toast would only repeat
it. Before calling the API, the actions record `{orderId, event}` in a short-lived "mine" set
(cleared after 3 seconds), and the provider skips matching events. Take order needs no toast of its
own: it already confirms place-and-send inline ("ORD-1004 for table 4 is in the kitchen"). Built
that way.

Errors stay where they are, inline next to the thing that failed: the per-ticket errors and the
card decline under Charge. Toasts are for news from elsewhere, not for problems you need to fix.

### Look: a chit from the pass

A toast is a small printed slip in the same paper as the Ticket, and smaller than the tickets.

```
 ┌▌──────────────────────────────┐
 │▌ T4 · ORD-1004          12:41 │   Martian Mono header, time printed
 │▌ Ready at the pass            │   Atkinson body, one line
 │▌                  Go to floor │   only when you're not already there
 └▌─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ┘   torn bottom edge (same mask as Ticket)
  ▲ state colour bar: carbon / lamp / paid / void
```

- **Position.** Bottom-right on desktop, stacked up to three, newest on top, older ones tucked
  behind like slips on a spike. On mobile it's top-centre, so it doesn't cover the order sheet or
  the Charge button.
- **Motion.** It slides up out of a slot, as if printed, over 180ms. With `prefers-reduced-motion`
  it fades only.
- **Accessibility.**
  - An `aria-live="polite"` region (READY is assertive), so each toast is read once.
  - The timer pauses on hover and focus, and Esc dismisses the newest toast.
  - "Go to floor" is a real link, and every toast has a close button.
- **Colour.** Colour still means state only: the bar uses the state's colour, and the paper stays
  paper.
- **Pattern lens.** With P on, the stack gets a `PatternTag` reading "Observer · one more observer
  of the kitchen".

## Card payments: what's left to do

Thejashvi's step mostly fits already. What's left:

- **Run it end to end** with test keys: approved with `4242 4242 4242 4242`, declined with
  `4000 0000 0000 0002`, and in dark mode and on mobile.
- **Card field theme.** `cardFieldStyle()` reads the tokens once, at mount, so switching to dark
  mode while the field is open leaves it light. Fix: `card.update({ style })` on a
  `prefers-color-scheme` change.
- **Toasts for cards.** `PAID` covers the success case. A decline stays inline (see the "Your own
  moves" section), and no card data ever goes into a toast.
- **Floor's "Check out $x" link** opens checkout for that order. Nothing changes there, but after
  paying, other devices now update because of `PAID`.

## Order of work

- Backend `PAID` event, its tests, and the stale-list fix. This change is small and useful on its
  own.
- `kitchenFeed`, with the pages moved onto it and no change in behaviour.
- `toasts` with its routing table, the "mine" suppression, and the Take order confirmation.
- Chit styling, the mobile position and reduced motion.
- The card field theme fix, then card checks with test keys.
- `mvnw test`, `npm run build`, a two-window check (waiter in one, chef in the other), CHANGELOG
  and README, then a PR into `dev`.

## Ownership

`OrderEvent` and `Kitchen` belong to the Observer pattern's owner, and checkout and payment to
the checkout owner. We're doing it on their behalf, as with the redesign, but the PR description
should say which pattern areas it touches so they can review.
