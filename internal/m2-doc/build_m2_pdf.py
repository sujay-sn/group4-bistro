"""Builds the Milestone 2 document for CSYE 6300 (a copy of the Milestone 1 build, extended)."""
import os
import re
import sys
from pathlib import Path
from xml.sax.saxutils import escape

from reportlab.lib.colors import HexColor, white
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import inch
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, CondPageBreak, Frame, KeepTogether, NextPageTemplate,
                                PageBreak, PageTemplate, Paragraph, Preformatted, Spacer, Table,
                                TableStyle)
from reportlab.platypus.tableofcontents import TableOfContents

sys.path.insert(0, str(Path(__file__).resolve().parent))
from uml import uml_part_a, uml_part_b  # noqa: E402
from er import er_diagram  # noqa: E402

FONT_CANDIDATES = {
    "Sans": ["C:/Windows/Fonts/calibri.ttf", "/usr/share/fonts/truetype/crosextra/Carlito-Regular.ttf"],
    "Sans-Bold": ["C:/Windows/Fonts/calibrib.ttf", "/usr/share/fonts/truetype/crosextra/Carlito-Bold.ttf"],
    "Sans-Italic": ["C:/Windows/Fonts/calibrii.ttf", "/usr/share/fonts/truetype/crosextra/Carlito-Italic.ttf"],
    "Sans-BoldItalic": ["C:/Windows/Fonts/calibriz.ttf", "/usr/share/fonts/truetype/crosextra/Carlito-BoldItalic.ttf"],
    "Mono": ["C:/Windows/Fonts/consola.ttf", "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf"],
}
for font_name, paths in FONT_CANDIDATES.items():
    path = next((p for p in paths if os.path.exists(p)), None)
    if path is None:
        sys.exit(f"Missing font for {font_name}; looked in {paths}")
    pdfmetrics.registerFont(TTFont(font_name, path))
pdfmetrics.registerFontFamily("Sans", normal="Sans", bold="Sans-Bold",
                              italic="Sans-Italic", boldItalic="Sans-BoldItalic")

NAVY = HexColor("#1F3A5F")
BLUE = HexColor("#1F4E8C")
SKY = HexColor("#9DB8DE")
INK = HexColor("#1A1F29")
QUIET = HexColor("#5A6372")
RULE = HexColor("#D6DCE5")
ZEBRA = HexColor("#F5F7FA")
CODE_BG = HexColor("#F4F6F9")
PENDING_BG = HexColor("#FFF6E0")
PENDING_LINE = HexColor("#D9A21B")

PAGE_W, PAGE_H = letter
MARGIN_X = 0.85 * inch
MARGIN_TOP = 0.95 * inch
MARGIN_BOTTOM = 0.85 * inch
CONTENT_W = PAGE_W - 2 * MARGIN_X

TITLE = "Group 4 Bistro"
SUBTITLE = "Restaurant Ordering System"
MEMBERS = ["Sujay Sanakka Nagarajappa", "Sakshi Deelip Sawant",
           "Ganesh Kishor Shetty", "Thejashvi Venugopal"]

# ---------------------------------------------------------------- styles
body = ParagraphStyle("Body", fontName="Sans", fontSize=10.5, leading=14.6,
                      textColor=INK, spaceAfter=7, alignment=TA_LEFT)
lead = ParagraphStyle("Lead", parent=body, fontSize=11, leading=15.4)
small = ParagraphStyle("Small", parent=body, fontSize=9, leading=12, textColor=QUIET, spaceAfter=0)
caption = ParagraphStyle("Caption", parent=body, fontName="Sans-Italic", fontSize=9,
                         leading=12, textColor=QUIET, spaceBefore=4, spaceAfter=10)
h1 = ParagraphStyle("H1", fontName="Sans-Bold", fontSize=17, leading=21, textColor=NAVY,
                    spaceBefore=6, spaceAfter=10)
h2 = ParagraphStyle("H2", fontName="Sans-Bold", fontSize=12.5, leading=16, textColor=INK,
                    spaceBefore=12, spaceAfter=4)
cell = ParagraphStyle("Cell", parent=body, fontSize=9.6, leading=12.6, spaceAfter=0)
cell_head = ParagraphStyle("CellHead", parent=cell, fontName="Sans-Bold", textColor=white)
code_style = ParagraphStyle("Code", fontName="Mono", fontSize=7.6, leading=9.8, textColor=INK)
pending_style = ParagraphStyle("Pending", parent=body, fontName="Sans-Italic", fontSize=9.8,
                               leading=13, textColor=HexColor("#6B4E00"), spaceAfter=0)
toc_style = ParagraphStyle("TOC", fontName="Sans", fontSize=11.5, leading=20, textColor=INK)


def md(text):
    """Escape text and turn `code` spans into the mono font."""
    out = escape(text)
    return re.sub(r"`([^`]+)`", r'<font name="Mono" size="8.8">\1</font>', out)


def para(text, style=body):
    return Paragraph(md(text), style)


section_no = [0]


def section(title):
    section_no[0] += 1
    p = Paragraph(f'<font color="#9DB8DE">{section_no[0]:02d}</font>&nbsp;&nbsp;{escape(title)}', h1)
    p.toc_text = f"{section_no[0]}.  {title}"
    p.bookmark = f"sec{section_no[0]}"
    return p


def table(rows, widths, header=True, label_col=False):
    data = []
    for r, row in enumerate(rows):
        style = cell_head if header and r == 0 else cell
        out = []
        for c, value in enumerate(row):
            text = md(value)
            if label_col and c == 0 and not (header and r == 0):
                text = f"<b>{text}</b>"
            out.append(Paragraph(text, style))
        data.append(out)
    t = Table(data, colWidths=widths, repeatRows=1 if header else 0)
    cmds = [
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 7),
        ("RIGHTPADDING", (0, 0), (-1, -1), 7),
        ("TOPPADDING", (0, 0), (-1, -1), 5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 6),
        ("LINEBELOW", (0, 0), (-1, -1), 0.5, RULE),
        ("BOX", (0, 0), (-1, -1), 0.6, RULE),
    ]
    if header:
        cmds += [("BACKGROUND", (0, 0), (-1, 0), NAVY), ("LINEBELOW", (0, 0), (-1, 0), 0, NAVY)]
    start = 1 if header else 0
    for r in range(start, len(rows)):
        if (r - start) % 2 == 1:
            cmds.append(("BACKGROUND", (0, r), (-1, r), ZEBRA))
    if label_col:
        cmds.append(("BACKGROUND", (0, start), (0, -1), HexColor("#EEF2F7")))
    t.setStyle(TableStyle(cmds))
    return t


def code(src):
    pre = Preformatted(src.strip("\n"), code_style)
    t = Table([[pre]], colWidths=[CONTENT_W])
    t.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, -1), CODE_BG),
        ("LINEBEFORE", (0, 0), (0, -1), 2.2, BLUE),
        ("LEFTPADDING", (0, 0), (-1, -1), 10),
        ("RIGHTPADDING", (0, 0), (-1, -1), 8),
        ("TOPPADDING", (0, 0), (-1, -1), 7),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 7),
    ]))
    return [t, Spacer(1, 8)]


def pending(text):
    t = Table([[Paragraph(md(text), pending_style)]], colWidths=[CONTENT_W])
    t.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, -1), PENDING_BG),
        ("LINEBEFORE", (0, 0), (0, -1), 2.2, PENDING_LINE),
        ("LEFTPADDING", (0, 0), (-1, -1), 10),
        ("TOPPADDING", (0, 0), (-1, -1), 7),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 8),
    ]))
    return [t, Spacer(1, 8)]


def pattern(title, where, intro, snippet=None, pending_note=None):
    parts = [Paragraph(escape(title), h2),
             Paragraph(f'<font color="#5A6372">Where:</font> {md(where)}', small),
             Spacer(1, 4), para(intro)]
    if snippet:
        parts += code(snippet)
    else:
        parts += pending(pending_note)
    return [KeepTogether(parts)]


# ---------------------------------------------------------------- page decoration
def draw_cover(canvas, doc):
    canvas.saveState()
    band_h = 3.55 * inch
    canvas.setFillColor(NAVY)
    canvas.rect(0, PAGE_H - band_h, PAGE_W, band_h, stroke=0, fill=1)
    x = MARGIN_X
    canvas.setFillColor(SKY)
    canvas.setFont("Sans-Bold", 9.5)
    canvas.drawString(x, PAGE_H - 0.95 * inch, "CSYE 6300  \u00b7  SOFTWARE DESIGN PATTERNS  \u00b7  FALL 2026")
    canvas.setFillColor(white)
    canvas.setFont("Sans", 13)
    canvas.drawString(x, PAGE_H - 1.3 * inch, "Final Project  \u00b7  Milestone 2")
    canvas.setFont("Sans-Bold", 38)
    canvas.drawString(x, PAGE_H - 2.25 * inch, TITLE)
    canvas.setFont("Sans", 20)
    canvas.drawString(x, PAGE_H - 2.65 * inch, SUBTITLE)
    canvas.setStrokeColor(SKY)
    canvas.setLineWidth(2)
    canvas.line(x, PAGE_H - 2.95 * inch, x + 1.1 * inch, PAGE_H - 2.95 * inch)

    y = PAGE_H - band_h - 0.75 * inch

    def label(text, yy):
        canvas.setFillColor(QUIET)
        canvas.setFont("Sans-Bold", 9.5)
        canvas.drawString(x, yy, text.upper())

    label("Group", y)
    canvas.setFillColor(INK)
    canvas.setFont("Sans-Bold", 16)
    canvas.drawString(x, y - 22, "Group 4")
    y -= 0.85 * inch
    label("Team members", y)
    canvas.setFont("Sans", 13.5)
    for i, name in enumerate(MEMBERS):
        canvas.setFillColor(INK)
        canvas.drawString(x, y - 22 - 20 * i, name)
    y -= 0.55 * inch + 20 * len(MEMBERS)
    col2 = x + 3.3 * inch
    label("Instructor", y)
    canvas.setFillColor(INK)
    canvas.setFont("Sans", 13)
    canvas.drawString(x, y - 20, "Prof. Daniel Peters")
    canvas.setFillColor(QUIET)
    canvas.setFont("Sans-Bold", 9.5)
    canvas.drawString(col2, y, "SUBMITTED")
    canvas.setFillColor(INK)
    canvas.setFont("Sans", 13)
    canvas.drawString(col2, y - 20, "December 2026")
    y -= 0.8 * inch
    label("University", y)
    canvas.setFillColor(INK)
    canvas.setFont("Sans", 13)
    canvas.drawString(x, y - 20, "Northeastern University")

    canvas.setStrokeColor(RULE)
    canvas.setLineWidth(0.6)
    canvas.line(x, 0.95 * inch, PAGE_W - MARGIN_X, 0.95 * inch)
    canvas.setFillColor(QUIET)
    canvas.setFont("Sans", 9)
    canvas.drawString(x, 0.72 * inch,
                      "Milestone 2: the bulk of the implementation, plus the changes made since Milestone 1")
    canvas.restoreState()


def draw_body(canvas, doc):
    canvas.saveState()
    top = PAGE_H - 0.55 * inch
    canvas.setFont("Sans", 8.8)
    canvas.setFillColor(QUIET)
    canvas.drawString(MARGIN_X, top, "CSYE 6300  \u00b7  Final Project Milestone 2")
    canvas.drawRightString(PAGE_W - MARGIN_X, top, "Group 4")
    canvas.setStrokeColor(RULE)
    canvas.setLineWidth(0.6)
    canvas.line(MARGIN_X, top - 6, PAGE_W - MARGIN_X, top - 6)
    bottom = 0.5 * inch
    canvas.drawString(MARGIN_X, bottom, f"{TITLE}: {SUBTITLE}")
    canvas.drawRightString(PAGE_W - MARGIN_X, bottom, f"Page {doc.page - 1}")
    canvas.restoreState()


class Doc(BaseDocTemplate):
    def __init__(self, path):
        super().__init__(path, pagesize=letter, title="Group 4 Milestone 2: Restaurant Ordering System",
                         author="Group 4: " + ", ".join(MEMBERS),
                         subject="CSYE 6300 Final Project Milestone 2")
        cover = Frame(MARGIN_X, MARGIN_BOTTOM, CONTENT_W, PAGE_H - MARGIN_TOP - MARGIN_BOTTOM, id="cover")
        frame = Frame(MARGIN_X, MARGIN_BOTTOM, CONTENT_W, PAGE_H - MARGIN_TOP - MARGIN_BOTTOM,
                      id="body", leftPadding=0, rightPadding=0, topPadding=0, bottomPadding=0)
        self.addPageTemplates([PageTemplate("cover", [cover], onPage=draw_cover),
                               PageTemplate("body", [frame], onPage=draw_body)])

    def afterFlowable(self, flowable):
        if hasattr(flowable, "toc_text"):
            self.canv.bookmarkPage(flowable.bookmark)
            self.canv.addOutlineEntry(flowable.toc_text, flowable.bookmark, level=0)
            self.notify("TOCEntry", (0, flowable.toc_text, self.page - 1, flowable.bookmark))


# ---------------------------------------------------------------- content
def build(path):
    story = [NextPageTemplate("body"), PageBreak()]

    story.append(Paragraph("Contents", h1))
    toc = TableOfContents(dotsMinLevel=0)
    toc.levelStyles = [toc_style]
    story += [toc, PageBreak()]

    # 1. Project overview
    story.append(section("Project Group and Topic"))
    story.append(table([
        ["Project group", "Group 4"],
        ["Team members", ", ".join(MEMBERS)],
        ["Project name", TITLE],
        ["Project topic", "A restaurant ordering system built on object-oriented design patterns"],
        ["Course", "CSYE 6300 Software Design Patterns, Fall 2026, Prof. Daniel Peters"],
    ], [1.55 * inch, CONTENT_W - 1.55 * inch], header=False, label_col=True))
    story.append(Spacer(1, 18))

    # 2. Problem statement
    story.append(section("Problem Statement"))
    story.append(para(
        "A restaurant runs on many parts that change constantly: a menu with nested categories, custom "
        "orders with extras, a kitchen working through a queue of tickets, prices that shift for happy "
        "hour or student discounts, and payment terminals with their own legacy interfaces. When these "
        "parts are tightly coupled, adding a new dish type, add-on, or discount means editing code across "
        "the whole system and risking bugs in features that already work. Group 4 Bistro is a web-based "
        "restaurant ordering system that lets staff browse the menu, build orders with add-ons, send them "
        "to the kitchen, and check out with the right price and payment method. Each of these "
        "responsibilities is designed around proven design patterns: Composite and Factory Method for the "
        "menu; Builder, Decorator, and State for orders; Command, Observer, and Singleton for the kitchen; "
        "and Strategy, Adapter, and Template Method for pricing, payment, and checkout. A single Facade ties the subsystems together, so the React "
        "frontend and the REST API never depend on internal classes. The result is a system where new menu "
        "items, add-ons, discounts, or payment providers are added by writing new classes rather than "
        "rewriting existing ones.", lead))

    # 3. UML
    story.append(PageBreak())
    story.append(section("UML Class Diagram"))
    story.append(KeepTogether([uml_part_a(CONTENT_W * 0.94),
                               Paragraph("Figure 1a. Facade, menu package, and order package.", caption)]))
    story.append(PageBreak())
    story.append(KeepTogether([uml_part_b(CONTENT_W * 0.94),
                               Paragraph("Figure 1b. Kitchen package and the pricing, payment, and checkout package.", caption)]))
    story.append(Spacer(1, 6))
    story.append(para(
        "Every request enters through `RestaurantFacade`, which delegates to four packages and takes order "
        "ids rather than order objects. Two links cross packages: `BaseOrderItem` wraps a `MenuItem` from "
        "the menu, and kitchen commands and checkout both act on an `Order`. All twelve patterns are now in "
        "place, so every box is solid. `AuthorizedCommand` wraps any kitchen command and checks the signed-in "
        "staff role before running it."))

    # Database (new in Milestone 2)
    story.append(PageBreak())
    story.append(section("Database (ER Diagram)"))
    story.append(para(
        "Milestone 2 replaces the in-memory storage with an H2 database, used through Spring Data JPA. Under "
        "the default `dev` profile it runs in memory, so the tables are created and the menu is seeded on "
        "every start and the app still needs no setup. The tables come from separate entity classes in "
        "`persistence/jpa`; the pattern classes carry no database annotations."))
    story.append(KeepTogether([er_diagram(CONTENT_W * 0.97),
                               Paragraph("Figure 2. Database tables and their relationships.", caption)]))
    story.append(para(
        "The tables keep the patterns intact. The menu tree (Composite) is stored as a parent id plus a "
        "position, and `MenuEntityMapper` rebuilds it, creating each dish through the factory for its "
        "`item_type` (Factory Method). Each order line stores the dish id and its add-on codes, innermost "
        "first, and `OrderEntityMapper` wraps the dish in the same decorators again (Decorator), so "
        "descriptions and prices come back identical. `order_line.order_id` is a real foreign key; the "
        "other references are ids that the mappers resolve."))

    # 4. Patterns
    story.append(PageBreak())
    story.append(section("Design Patterns Implemented in Milestone 1"))
    story.append(para(
        "Milestone 1 implements eight patterns, two per team member. Each member adds a third pattern in "
        "Milestone 2 (see the next section), for twelve in total. Every pattern lives in plain Java under "
        "`domain/`, with no Spring code mixed in, so each one can be read on its own."))
    story.append(table([
        ["Pattern", "Type", "Location", "Owner"],
        ["Composite", "Structural", "`domain/menu`", "Sujay"],
        ["Factory Method", "Creational", "`domain/menu`", "Sujay"],
        ["Builder", "Creational", "`domain/order`", "Sakshi"],
        ["Decorator", "Structural", "`domain/order` (add-ons)", "Sakshi"],
        ["Command", "Behavioral", "`domain/kitchen`", "Ganesh"],
        ["Observer", "Behavioral", "`domain/kitchen`", "Ganesh"],
        ["Strategy", "Behavioral", "`domain/pricing`", "Thejashvi"],
        ["Adapter", "Structural", "`domain/payment`", "Thejashvi"],
    ], [1.45 * inch, 1.15 * inch, CONTENT_W - 3.6 * inch, 1.0 * inch]))
    story.append(Spacer(1, 6))

    story += pattern(
        "Composite: the menu tree", "`MenuComponent`, `MenuCategory`, `MenuItem` in `domain/menu`",
        "The menu is a tree. `MenuCategory` (the composite) holds any mix of sub-categories and "
        "`MenuItem` objects (the leaves), and both extend `MenuComponent`. Rendering, searching, and "
        "counting the whole menu is one call on the root, which recurses through every level. Mains, for "
        "example, holds Pasta and From the Grill, which hold the dishes.",
        """
public class MenuCategory extends MenuComponent {
    private final List<MenuComponent> children = new ArrayList<>();

    @Override
    public Optional<MenuItem> findItem(String itemId) {
        for (MenuComponent child : children) {
            Optional<MenuItem> found = child.findItem(itemId);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    @Override
    public int countItems() {
        int total = 0;
        for (MenuComponent child : children) {
            total += child.countItems();
        }
        return total;
    }
}
""")
    story += pattern(
        "Factory Method: creating menu items",
        "`MenuItemFactory` and its four concrete factories in `domain/menu`",
        "No code outside the factories calls `new` on a dish class. `MenuItemFactory` is the creator "
        "interface, and each item type has its own concrete factory and product (`Starter`, "
        "`MainCourse`, `Dessert`, `Beverage`). Each product knows which kitchen station prepares it, and "
        "a new kind of dish is added with a new product and factory, without editing existing ones.",
        """
public interface MenuItemFactory {
    MenuItem createItem(String id, String name, String description,
                        double price, boolean vegetarian);
}

public class StarterFactory implements MenuItemFactory {
    @Override
    public MenuItem createItem(String id, String name, String description,
                               double price, boolean vegetarian) {
        return new Starter(id, name, description, price, vegetarian);
    }
}

// MenuSeeder builds the menu through the factories
MenuItemFactory starters = new StarterFactory();
starterCategory.add(starters.createItem("S101", "Garlic Bread",
        "Toasted ciabatta with garlic herb butter", 6.50, true));
""")
    story += pattern(
        "Builder: assembling orders", "`OrderBuilder` and `Order` in `domain/order`",
        "`OrderBuilder` assembles an `Order` step by step (table, customer, items, notes) and validates "
        "it in `build()`, so an order can never exist without a table number or at least one item.",
        """
public class OrderBuilder {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1001);

    private int tableNumber;
    private String customerName = "";
    private final List<OrderItem> items = new ArrayList<>();
    private String notes = "";

    public OrderBuilder forTable(int tableNumber) {
        this.tableNumber = tableNumber;
        return this;
    }

    // customer(...), addItem(...) and notes(...) follow the same fluent pattern

    public Order build() {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException(
                    "Table number must be greater than 0, got " + tableNumber);
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("An order needs at least one item");
        }
        String id = "ORD-" + NEXT_ID.getAndIncrement();
        return new Order(id, tableNumber, customerName, items, notes);
    }
}

// RestaurantFacade.placeOrder assembles the order step by step
OrderBuilder builder = new OrderBuilder()
        .forTable(tableNumber)
        .customer(customerName)
        .notes(notes);
""")
    story += pattern(
        "Decorator: order add-ons", "`AddOnDecorator`, `ExtraCheese`, `MakeItCombo`, `ExtraSpicy` in `domain/order`",
        "Each add-on IS-A `OrderItem` and HAS-A wrapped `OrderItem`. Stacking add-ons extends the "
        "description and adds to the price without a subclass for every combination.",
        """
public abstract class AddOnDecorator implements OrderItem {
    private final OrderItem wrapped;

    public AddOnDecorator(OrderItem wrapped) {
        if (wrapped == null) {
            throw new IllegalArgumentException("An add-on needs an item to wrap");
        }
        this.wrapped = wrapped;
    }

    public OrderItem getWrapped() {
        return wrapped;
    }
}

public class ExtraCheese extends AddOnDecorator {
    public static final String LABEL = "Extra Cheese";
    public static final double PRICE = 1.50;

    public ExtraCheese(OrderItem wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return getWrapped().getDescription() + " + " + LABEL;
    }

    @Override
    public double getPrice() {
        return getWrapped().getPrice() + PRICE;
    }
}

// RestaurantFacade wraps each dish in the add-ons the customer picked
OrderItem item = new BaseOrderItem(menuItem);
for (String code : line.addOns()) {
    item = AddOn.fromCode(code).applyTo(item);
}
""")
    story += pattern(
        "Command: kitchen requests", "`OrderCommand`, `SendToKitchenCommand`, `CancelOrderCommand`, `Kitchen` in `domain/kitchen`",
        "Kitchen requests are objects implementing `OrderCommand`. The `Kitchen` is the invoker: it queues "
        "commands, runs them in order, and pushes each one onto a history stack, so the most recent one can "
        "be undone without the kitchen knowing what any command does. In Milestone 2 the commands work with "
        "the order's State: a cancel asks the order to cancel itself, so a SERVED order refuses, and undoing "
        "it puts back the earlier state and the order's place in the queue.",
        """
public class CancelOrderCommand implements OrderCommand {
    private final Kitchen kitchen;
    private final Order order;
    private OrderState previousState;
    private int previousPosition = -1;

    @Override
    public void execute() {
        if (!kitchen.hasTicket(order.getId())) {
            throw new IllegalStateException("Order " + order.getId() + " is not in the kitchen");
        }
        previousState = order.getState();
        order.cancel();
        previousPosition = kitchen.removeTicket(order);
        kitchen.notifyObservers(order, OrderEvent.CANCELLED);
    }

    @Override
    public void undo() {
        if (previousPosition < 0) {
            throw new IllegalStateException("Cannot undo a cancel that never ran");
        }
        order.restoreState(previousState);
        kitchen.addTicket(order, previousPosition);
        kitchen.notifyObservers(order, OrderEvent.CANCEL_UNDONE);
    }
}

// Kitchen, the invoker: runs queued commands and records them for undo
public synchronized void runPending() {
    while (!pending.isEmpty()) {
        OrderCommand command = pending.removeFirst();
        command.execute();
        history.push(command);
    }
}
""")
    story += pattern(
        "Observer: order notifications", "`OrderObserver` in `domain/kitchen`; `KitchenEventStream` in `api/`",
        "The `Kitchen` is the subject: every command, and every status change, is announced to each attached "
        "`OrderObserver` without the kitchen knowing who they are. `KitchenDisplay` and `WaiterNotifier` "
        "were the first observers. In Milestone 2 the live kitchen page is simply one more: "
        "`KitchenEventStream` pushes each event, with the queue after it, to every open browser over "
        "Server-Sent Events (`GET /api/kitchen/stream`), and the page redraws without asking.",
        """
// Kitchen, the subject
public synchronized void notifyObservers(Order order, OrderEvent event) {
    for (OrderObserver observer : List.copyOf(observers)) {
        observer.update(order, event);
    }
}

// One more observer: pushes every kitchen event to the open kitchen pages
@Component
public class KitchenEventStream implements OrderObserver {
    private final RestaurantFacade facade;
    private final List<SseEmitter> connections = new CopyOnWriteArrayList<>();

    public KitchenEventStream(RestaurantFacade facade) {
        this.facade = facade;
        facade.attachKitchenObserver(this);
    }

    @Override
    public void update(Order order, OrderEvent event) {
        KitchenStreamEvent update = new KitchenStreamEvent(event.name(), order.getId(),
                order.getTableNumber(), order.getState().getName(), currentQueue());
        for (SseEmitter connection : connections) {
            send(connection, update);   // a closed connection is dropped
        }
    }
}
""")
    story += pattern(
        "Strategy: pricing", "`PricingStrategy` and its three implementations in `domain/pricing`",
        "`RegularPricing`, `HappyHourPricing`, and `StudentDiscountPricing` implement "
        "`PricingStrategy`, and checkout swaps between them at runtime without any if-else on the "
        "discount type.",
        """
public class HappyHourPricing implements PricingStrategy {
    private static final double DISCOUNT = 0.20;

    @Override
    public String getName() {
        return "Happy hour (20% off)";
    }

    @Override
    public double apply(double subtotal) {
        return roundToCents(subtotal * (1 - DISCOUNT));
    }
}

// RestaurantFacade picks the strategy by key at runtime, with no if-else on the type
pricingStrategies.put("REGULAR", new RegularPricing());
pricingStrategies.put("HAPPY_HOUR", new HappyHourPricing());
pricingStrategies.put("STUDENT", new StudentDiscountPricing());

PricingStrategy strategy = lookUp(pricingStrategies, pricingStrategyKey, "pricing strategy");

// The checkout template method then applies whichever strategy was picked
double afterPricing = roundToCents(pricing.apply(subtotal));
""")
    story += pattern(
        "Adapter: legacy payment terminal", "`PaymentProcessor`, `PosTerminalAdapter`, `LegacyPosTerminal` in `domain/payment`",
        "The legacy POS terminal has an awkward API with its own amount and status formats. "
        "`PosTerminalAdapter` IS-A `PaymentProcessor` and HAS-A `LegacyPosTerminal`, translating the "
        "clean `pay(orderId, amount)` call into the terminal's format and back into a `PaymentResult`.",
        """
public class PosTerminalAdapter implements PaymentProcessor {
    private final LegacyPosTerminal terminal;

    public PosTerminalAdapter(LegacyPosTerminal terminal) {
        this.terminal = terminal;
    }

    @Override
    public PaymentResult pay(String orderId, double amount) {
        long amountInCents = Math.round(amount * 100);
        int status = terminal.processTransaction(orderId, amountInCents);
        if (status == LegacyPosTerminal.STATUS_APPROVED) {
            return new PaymentResult(true, terminal.getLastAuthCode(), "Approved");
        }
        return new PaymentResult(false, null, describe(status));
    }
}

// The adaptee's API we cannot change: cents in, a numeric status code out
public int processTransaction(String reference, long amountInCents)
public String getLastAuthCode()
""")
    # Milestone 2 patterns (new)
    story.append(PageBreak())
    story.append(section("Design Patterns Implemented in Milestone 2"))
    story.append(para(
        "Each member adds a third pattern in Milestone 2, bringing the project to twelve."))
    story.append(table([
        ["Pattern", "Type", "Location", "Owner"],
        ["Facade", "Structural", "`facade/RestaurantFacade`", "Sujay"],
        ["State", "Behavioral", "`domain/order` (order lifecycle)", "Sakshi"],
        ["Singleton", "Creational", "`domain/kitchen` (`Kitchen`)", "Ganesh"],
        ["Template Method", "Behavioral", "`domain/checkout`", "Thejashvi"],
    ], [1.45 * inch, 1.15 * inch, CONTENT_W - 3.6 * inch, 1.0 * inch]))
    story.append(Spacer(1, 6))
    story += pattern(
        "Facade: one entry point for every subsystem", "`RestaurantFacade` in `facade/`",
        "`RestaurantFacade` is the only way into the system. It creates and wires every subsystem itself: "
        "the repositories, the one shared kitchen and its observers, the pricing strategies, the POS adapter, "
        "and the two checkout processes. The REST controllers, the live kitchen stream, and the startup demo "
        "call only the facade, and always with an order id. Each facade method then coordinates the "
        "subsystems a request needs: checkout, for example, looks the order up, picks the checkout process "
        "and pricing strategy, runs the Template Method (which pays through the adapter and marks the order "
        "Paid), and saves the order.",
        """
@Service
public class RestaurantFacade {

    public RestaurantFacade(MenuRepository menuRepository, OrderRepository orderRepository,
            CurrentStaff currentStaff) {
        this.menuRepository = menuRepository;
        this.orderRepository = orderRepository;
        this.currentStaff = currentStaff;
        this.kitchen = Kitchen.getInstance();
        kitchen.attach(kitchenDisplay);
        kitchen.attach(waiterNotifier);
        pricingStrategies.put("REGULAR", new RegularPricing());
        // ... HAPPY_HOUR and STUDENT
        this.paymentProcessor = new PosTerminalAdapter(new LegacyPosTerminal());
        checkoutProcesses.put("DINE_IN", new DineInCheckout(paymentProcessor));
        checkoutProcesses.put("TAKEOUT", new TakeoutCheckout(paymentProcessor));
    }

    /** One call from the controller; the facade coordinates storage, Strategy, Template Method and Adapter. */
    public Optional<Receipt> checkout(String orderId, String orderType, String pricingStrategyKey) {
        CheckoutProcess process = lookUp(checkoutProcesses, orderType, "order type");
        PricingStrategy strategy = lookUp(pricingStrategies, pricingStrategyKey, "pricing strategy");
        Optional<Order> found = findOrder(orderId);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Order order = found.get();
        Receipt receipt = process.checkout(order, strategy);
        orderRepository.save(order);
        return Optional.of(receipt);
    }
}
""")
    story += pattern(
        "State: the order lifecycle", "`OrderState` and its state classes in `domain/order`",
        "Each order status is a class implementing `OrderState`: Placed, Preparing, Ready, Served, Paid, and "
        "Cancelled. `Order` holds its current state and hands `advance()`, `cancel()`, and `pay()` to it, so "
        "the lifecycle rules live in the state classes instead of if-else blocks on a status field. A state "
        "refuses a move that makes no sense: a served order can no longer be cancelled, and it becomes Paid "
        "only through checkout's `pay()`, never by a plain advance. The status is stored with the order and "
        "restored as the right state class when the order is read back.",
        """
public interface OrderState {
    String getName();
    void advance(Order order);
    void cancel(Order order);
    void pay(Order order);    // only a SERVED order allows it
}

public class ServedState implements OrderState {
    @Override
    public void advance(Order order) {
        throw new IllegalStateException("A SERVED order becomes PAID only through checkout");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Cannot cancel an order that has already been SERVED");
    }

    @Override
    public void pay(Order order) {
        order.transitionTo(new PaidState());
    }
}

// Order has no if-else on its status: it hands every move to its current state
public void advance() {
    state.advance(this);
}

public void pay() {
    state.pay(this);
}
""")
    story += pattern(
        "Singleton: one kitchen", "`Kitchen` in `domain/kitchen`",
        "A restaurant has one kitchen, so every part of the app must share the same queue, history, and "
        "observers. The constructor is private, so no other class can create a kitchen, and everyone, starting "
        "with the facade, reaches the one instance through `Kitchen.getInstance()`. The instance is created "
        "once when the class loads, which the JVM guarantees happens only once even with many threads. Web "
        "requests do run on many threads at once, so every method that touches the kitchen's state is "
        "`synchronized`, and `getActiveTickets()` hands out a snapshot rather than the live list. Tests call "
        "`reset()` to start each test with an empty kitchen.",
        """
public class Kitchen {
    private static final Kitchen INSTANCE = new Kitchen();

    private final Deque<OrderCommand> pending = new ArrayDeque<>();
    private final Deque<OrderCommand> history = new ArrayDeque<>();
    private final List<Order> activeTickets = new ArrayList<>();
    private final List<OrderObserver> observers = new ArrayList<>();

    private Kitchen() {
    }

    /** The one kitchen shared by the whole application. */
    public static Kitchen getInstance() {
        return INSTANCE;
    }

    /** A snapshot of the orders being prepared, in the order they reached the kitchen. */
    public synchronized List<Order> getActiveTickets() {
        return List.copyOf(activeTickets);
    }
}

// RestaurantFacade
this.kitchen = Kitchen.getInstance();
""")
    story += pattern(
        "Template Method: the checkout flow", "`CheckoutProcess`, `DineInCheckout`, `TakeoutCheckout` in `domain/checkout`",
        "`CheckoutProcess.checkout(...)` is the template method. It is `final`, so dine-in and takeout always "
        "run the same steps in the same order: check that the order was served, take the subtotal, apply the "
        "pricing strategy, add the order-type charge, pay, mark the order paid, and build the receipt. The "
        "subclasses fill in only the three steps that differ: the order type's name, what its charge is for, "
        "and how much it is (a 10% service charge for dine-in, a flat $1.00 packaging fee for takeout). The "
        "template ties four patterns together: it applies a `PricingStrategy` (Strategy), pays through the "
        "`PaymentProcessor` (Adapter), and moves the order from SERVED to PAID (State), all reached through "
        "the facade's `checkout(orderId, orderType, pricingStrategyKey)`.",
        """
public abstract class CheckoutProcess {
    private final PaymentProcessor paymentProcessor;

    /** The template method: final, so every checkout runs the same steps in the same order. */
    public final Receipt checkout(Order order, PricingStrategy pricing) {
        requireServed(order);
        double subtotal = roundToCents(order.getSubtotal());
        double afterPricing = roundToCents(pricing.apply(subtotal));
        double charge = roundToCents(orderTypeCharge(afterPricing));
        double amountDue = roundToCents(afterPricing + charge);
        PaymentResult payment = paymentProcessor.pay(order.getId(), amountDue);
        if (payment.success()) {
            order.pay();                            // SERVED to PAID
        }
        return new Receipt(order.getId(), getOrderTypeName(), subtotal, pricing.getName(),
                afterPricing, getChargeDescription(), charge, amountDue, payment,
                order.getState().getName());
    }

    public abstract String getOrderTypeName();
    public abstract String getChargeDescription();
    public abstract double orderTypeCharge(double amountAfterPricing);
}

public class TakeoutCheckout extends CheckoutProcess {
    @Override
    public double orderTypeCharge(double amountAfterPricing) {
        return PACKAGING_FEE;                       // 1.00; DineInCheckout returns 10% instead
    }
    // getOrderTypeName() returns "Takeout", getChargeDescription() "Packaging fee"
}
""")

    # 5. Tech stack
    story.append(CondPageBreak(3.2 * inch))
    story.append(section("Tech Stack"))
    story.append(table([
        ["Layer", "Technology", "Notes"],
        ["Language", "Java 21", "Builds and runs on JDK 21 or newer"],
        ["Backend", "Spring Boot 4.1 (Spring Web MVC)", "REST API; design patterns kept in plain Java under `domain/`"],
        ["Security", "Spring Security", "Session sign-in with staff roles (waiter, chef, manager)"],
        ["Build", "Maven, via the bundled Maven wrapper", "No local Maven install needed"],
        ["Frontend", "React 19, Vite 8", "Vite proxies `/api` to the backend during development"],
        ["Database", "H2 with Spring Data JPA", "In memory under the default `dev` profile; tables created and the menu seeded on every start"],
        ["Testing", "JUnit 5 (Spring Boot test starter)", "Unit tests for the menu, orders, kitchen, pricing, payment, checkout, and role checks; database round-trip tests on H2; a context-load test"],
        ["Collaboration", "Git and GitHub", "Feature branches, reviewed pull requests into `main`"],
    ], [1.15 * inch, 2.1 * inch, CONTENT_W - 3.25 * inch]))
    story.append(Spacer(1, 16))

    # 6. Implemented
    story.append(CondPageBreak(3.2 * inch))
    story.append(section("Functionalities Implemented in Milestone 1"))
    story.append(table([
        ["Functionality", "How to see it"],
        ["Browse the full menu as a tree of categories and dishes (13 dishes, nested up to three levels)",
         "React menu page at `localhost:5173`, or `GET /api/menu`"],
        ["Look up a single dish by id, with a 404 for unknown ids", "`GET /api/menu/items/M204`"],
        ["Build every dish through its type's factory, tagged with the kitchen station that prepares it",
         "Startup console demo, menu section"],
        ["Place an order for a table, with add-ons such as extra cheese or a combo, and get a correct total",
         "`POST /api/orders`, `GET /api/orders/{orderId}`"],
        ["Send an order to the kitchen, cancel it, and undo the last kitchen command",
         "Startup console demo, kitchen section; `GET /api/kitchen/queue`, "
         "`POST /api/kitchen/orders/{orderId}/cancel`, `POST /api/kitchen/undo`"],
        ["Notify the kitchen display and the waiter whenever an order is sent or cancelled",
         "Startup console demo, kitchen section"],
        ["Price an order as regular, happy hour, or student discount, chosen at runtime",
         "Startup console demo, pricing section; `GET /api/pricing/strategies`"],
        ["Pay through a legacy POS terminal via an adapter and get a clean payment result",
         "Startup console demo, payment section"],
        ["Walk through every pattern in the console each time the backend starts", "`mvnw spring-boot:run`"],
        ["Automated tests for the menu, orders (builder, decorators, facade), and kitchen (commands, observers)", "`mvnw test`"],
    ], [CONTENT_W * 0.6, CONTENT_W * 0.4]))
    story.append(Spacer(1, 16))

    # Implemented in Milestone 2 (new)
    story.append(CondPageBreak(3.2 * inch))
    story.append(section("Functionalities Implemented in Milestone 2"))
    story.append(table([
        ["Functionality", "How to see it"],
        ["Orders and the menu are stored in an H2 database and read back with identical decorated items and totals",
         "`POST /api/orders`, then `GET /api/orders/{orderId}`; `mvnw test` (database tests)"],
        ["Orders move through Placed, Preparing, Ready, Served, and Paid (or Cancelled); each status decides "
         "which moves are allowed, and a served order becomes Paid only through checkout",
         "React waiter and kitchen pages; `POST /api/orders/{orderId}/advance` (409 with a reason for a move "
         "that isn't allowed); startup console demo, orders section"],
        ["Waiter POS page: pick a table, add dishes with add-ons and a running total, place the order, send it "
         "to the kitchen, and follow its status. Every open order stays listed, also after leaving the page or "
         "reloading, and updates live when the kitchen changes it",
         "React waiter page; `GET /api/orders` (open orders), `GET /api/orders/add-ons`"],
        ["Order status is stored in the database and restored as the right state",
         "`mvnw test` (order state database tests)"],
        ["Send a placed order to the kitchen by its order id",
         "`POST /api/kitchen/orders/{orderId}/send` (404 for an unknown order, 409 with a reason if it is "
         "already in the kitchen or no longer PLACED)"],
        ["One shared kitchen: every screen and request sees the same queue, history, and observers",
         "`mvnw test` (`KitchenSingletonTests`); startup console demo, kitchen section"],
        ["The kitchen follows the order's state: a SERVED order cannot be cancelled, undoing a cancel restores "
         "the earlier status, a send cannot be undone once the kitchen accepted the order, and a SERVED order "
         "leaves the kitchen",
         "`POST /api/kitchen/orders/{orderId}/cancel`, `POST /api/kitchen/undo` (409 with a reason when "
         "refused); startup console demo, kitchen section"],
        ["Live kitchen page: orders appear and change status on the chef's screen as they happen, without "
         "reloading; the chef starts cooking, marks orders ready, cancels, and undoes from there",
         "React kitchen page; `GET /api/kitchen/stream` (Server-Sent Events)"],
        ["Check out a served order as dine-in or takeout with a chosen pricing option; an approved payment marks "
         "the order PAID, and an order that is not served yet is refused before anything is charged",
         "React checkout page; `POST /api/checkout`, `GET /api/checkout/order-types`; startup console demo, "
         "pricing and checkout section"],
        ["Staff sign in as waiter, chef, or manager; the menu stays public and everything else needs a sign-in",
         "React sign-in page; `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout`"],
        ["Kitchen commands are checked by role: waiters send orders, chefs cancel them, managers do both; a "
         "refused command changes nothing",
         "`POST /api/kitchen/orders/{orderId}/cancel` signed in as a waiter returns 403; startup console demo"],
    ], [CONTENT_W * 0.55, CONTENT_W * 0.45]))
    story.append(Spacer(1, 10))

    # Changes since Milestone 1 (new)
    story.append(CondPageBreak(3.2 * inch))
    story.append(section("Changes Made Since Milestone 1"))
    story.append(table([
        ["Change", "Reason"],
        ["Storage moved from in-memory repositories to an H2 database: JPA entities, mappers, and database "
         "repositories behind the same `MenuRepository` and `OrderRepository` interfaces",
         "Orders need to be stored; because storage sits behind interfaces, nothing above `persistence/` changed"],
        ["Orders read from storage are now fresh objects on every read",
         "A consequence of the database: any change to an order is saved again through the repository"],
        ["New facade method `sendToKitchen(orderId)` and endpoint `POST /api/kitchen/orders/{orderId}/send`",
         "Orders placed through the API can now reach the kitchen by id"],
        ["ER diagram added (section 4)", "Documents the new database"],
        ["`RestaurantFacade.checkout(Order, key)` replaced by `checkout(orderId, orderType, pricingStrategyKey)`; "
         "`CheckoutResult` replaced by the `Receipt` record",
         "Checkout now runs through the Template Method, takes an order id like the other facade calls, and "
         "records the order type and its charge"],
        ["Spring Security added: session sign-in, staff roles, and an `AuthorizedCommand` decorator around kitchen "
         "commands; the facade gains a constructor that takes the signed-in role",
         "Only the right staff may check out or change the kitchen queue, while the role checks stay in plain "
         "Java under `domain/auth`"],
        ["`Kitchen` constructor made private; the facade uses `Kitchen.getInstance()`, and the kitchen's "
         "methods are synchronized",
         "Singleton: the app must have exactly one kitchen, shared safely across request threads"],
        ["`CancelOrderCommand` calls `order.cancel()` and its undo calls `restoreState`; `SendToKitchenCommand` "
         "accepts only PLACED orders; new `OrderEvent.STATUS_CHANGED`; `OrderCommand` gains `getOrder()`",
         "The kitchen now respects the order's State, observers hear every status change, and the facade can "
         "save the order a command changed"],
        ["Kitchen tickets in the API gain `status`; send, cancel, and undo return 409 with a reason when refused",
         "The kitchen page shows each order's status and explains a refusal"],
        ["New `KitchenEventStream` observer and `GET /api/kitchen/stream`; the placeholder kitchen page became "
         "the live kitchen page",
         "Live kitchen updates, delivered through the existing Observer pattern"],
        ["The kitchen demo places real orders through the facade instead of building them by hand",
         "Hand-built order items cannot be stored in the database"],
        ["`Order` holds an `OrderState`; `advance()`, `cancel()`, and `pay()` delegate to it; every order "
         "response includes `status`",
         "State pattern: each status decides which moves are allowed"],
        ["New endpoints `POST /api/orders/{orderId}/advance` and `GET /api/orders/add-ons`",
         "The waiter and kitchen pages move orders along, and the waiter page lists add-ons with their prices"],
        ["Order status stored in a new `orders.status` column and restored as the matching state class",
         "Orders keep their status across reads from the database"],
        ["The placeholder waiter tab became the waiter POS page", "Staff build and track orders in the browser"],
        ["A served order no longer advances to Paid; checkout moves it with the new `pay()` step, and the "
         "waiter page's \"Mark paid\" button became a \"Ready for checkout\" note",
         "Found in review: an order could be marked Paid without any payment being taken"],
        ["New `GET /api/orders` lists the open orders; the waiter page loads them when it opens and refreshes "
         "them on every live kitchen event",
         "Found in testing: the waiter page only remembered orders placed in that visit, so a ready order could "
         "not be served after switching pages or signing in again"],
        ["`GET /api/kitchen/queue` restored next to the live stream",
         "Found in review: the waiter page reads the queue from it, and its refresh failed without it"],
    ], [CONTENT_W * 0.58, CONTENT_W * 0.42]))
    story.append(Spacer(1, 6))
    story.append(Spacer(1, 10))

    # Planned for the Final Submission (replaces "planned for Milestone 2")
    story.append(CondPageBreak(4.0 * inch))
    story.append(section("Functionalities Planned for the Final Submission"))
    story.append(table([
        ["Functionality", "Owner"],
        ["PostgreSQL on Supabase as a second database profile, with H2 kept as the default", "Sujay"],
        ["Final UML and ER diagrams matching the finished code", "Team"],
        ["Presentation slides and a live demo walking through all twelve patterns", "Team"],
    ], [CONTENT_W * 0.78, CONTENT_W * 0.22]))
    story.append(Spacer(1, 6))
    story.append(para("If time allows: lunch and dinner menus that switch by time of day (State), daily "
                      "specials cloned from existing dishes (Prototype), and table reservations."))
    story.append(Spacer(1, 10))

    # 8. Contributions
    story.append(KeepTogether([section("Team Contributions"), table([
        ["Member", "Milestone 1", "Milestone 2"],
        ["Sujay Sanakka Nagarajappa",
         "Composite and Factory Method (menu subsystem); `RestaurantFacade` foundation and the menu REST "
         "API; shared interfaces for every subsystem.",
         "Facade: `RestaurantFacade` completed as the single entry point that coordinates every subsystem; "
         "H2 database layer: JPA entities, mappers that rebuild the Composite menu and the decorated order "
         "items, and database repositories behind the existing interfaces; database tests."],
        ["Sakshi Deelip Sawant",
         "Builder and Decorator (order subsystem with `OrderBuilder` and add-on decorators); order REST API; "
         "order demo; Builder and Decorator sections.",
         "State: a class per order status with `Order` delegating to its current state, the advance endpoint, "
         "status in every order response, and order status stored in the database; the waiter POS page and "
         "the add-ons endpoint; tests for every transition and for the stored status."],
        ["Ganesh Kishor Shetty",
         "Command and Observer (send, cancel, and undo commands; kitchen display and waiter notifier); "
         "kitchen demo; problem statement and functionality sections; Command and Observer sections.",
         "Singleton `Kitchen`; kitchen commands working with order states (cancel, undo, status changes); "
         "live kitchen updates over Server-Sent Events as a new observer; the React kitchen page; send to "
         "kitchen by order id; kitchen demo with real orders; tests for the Singleton, the state rules, the "
         "live stream, and every demo; Singleton, Command, and Observer sections."],
        ["Thejashvi Venugopal",
         "Strategy and Adapter (regular, happy hour, and student pricing; legacy POS terminal adapter); "
         "pricing and payment demo; Strategy and Adapter sections.",
         "Template Method checkout (`CheckoutProcess` with dine-in and takeout) and checkout by order id with "
         "its endpoints; Spring Security sign-in with staff roles and the `AuthorizedCommand` decorator around "
         "kitchen commands; sign-in and checkout pages; tests for pricing, payment, both checkout flows, and "
         "role checks; Template Method section."],
    ], [1.55 * inch, (CONTENT_W - 1.55 * inch) / 2, (CONTENT_W - 1.55 * inch) / 2], label_col=True)]))

    doc = Doc(path)
    doc.multiBuild(story)


if __name__ == "__main__":
    default_out = Path(__file__).resolve().parents[2] / "milestones" / "m2" / "Group4_Milestone2_Document.pdf"
    out = Path(sys.argv[1]) if len(sys.argv) > 1 else default_out
    out.parent.mkdir(parents=True, exist_ok=True)
    build(str(out))
    print(f"Wrote {out}")
