"""Builds Group4_Milestone1.pdf for CSYE 6300 Final Project Milestone 1."""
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
    canvas.drawString(x, PAGE_H - 1.3 * inch, "Final Project  \u00b7  Milestone 1")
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
                      "Milestone 1: project specification, design, and a working subset of the code")
    canvas.restoreState()


def draw_body(canvas, doc):
    canvas.saveState()
    top = PAGE_H - 0.55 * inch
    canvas.setFont("Sans", 8.8)
    canvas.setFillColor(QUIET)
    canvas.drawString(MARGIN_X, top, "CSYE 6300  \u00b7  Final Project Milestone 1")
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
        super().__init__(path, pagesize=letter, title="Group 4 Milestone 1: Restaurant Ordering System",
                         author="Group 4: " + ", ".join(MEMBERS),
                         subject="CSYE 6300 Final Project Milestone 1")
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
        "Every request enters through `RestaurantFacade`, which delegates to four packages. Two links "
        "cross packages: `BaseOrderItem` wraps a `MenuItem` from the menu, and kitchen commands and "
        "checkout both act on an `Order`. `CancelOrderCommand` calls `order.cancel()`, so the order's "
        "current state decides whether a cancel is allowed. A database ER diagram follows in Milestone 2, when storage moves "
        "off the in-memory repositories."))

    # 4. Patterns
    story.append(PageBreak())
    story.append(section("Design Patterns Implemented in Milestone 1"))
    story.append(para(
        "Milestone 1 implements twelve patterns, three per team member. Every pattern lives in plain Java "
        "under `domain/`, with no Spring code mixed in, so each one can be read on its own."))
    story.append(table([
        ["Pattern", "Type", "Location", "Owner"],
        ["Composite", "Structural", "`domain/menu`", "Sujay"],
        ["Factory Method", "Creational", "`domain/menu`", "Sujay"],
        ["Facade", "Structural", "`facade/RestaurantFacade`", "Sujay"],
        ["Builder", "Creational", "`domain/order`", "Sakshi"],
        ["Decorator", "Structural", "`domain/order` (add-ons)", "Sakshi"],
        ["State", "Behavioral", "`domain/order` (order lifecycle)", "Sakshi"],
        ["Command", "Behavioral", "`domain/kitchen`", "Ganesh"],
        ["Observer", "Behavioral", "`domain/kitchen`", "Ganesh"],
        ["Singleton", "Creational", "`domain/kitchen` (`Kitchen`)", "Ganesh"],
        ["Strategy", "Behavioral", "`domain/pricing`", "Thejashvi"],
        ["Adapter", "Structural", "`domain/payment`", "Thejashvi"],
        ["Template Method", "Behavioral", "`domain/checkout`", "Thejashvi"],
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
        "Facade: one entry point for the whole system", "`RestaurantFacade` in `facade/`",
        "`RestaurantFacade` is the only entry point into the system. Controllers and the console demo "
        "call it and never touch the domain packages directly. Storage sits behind the `MenuRepository` "
        "interface, so the Milestone 2 database replaces the in-memory version without changing the facade.",
        """
@Service
public class RestaurantFacade {
    private final MenuRepository menuRepository;

    public RestaurantFacade(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public MenuCategory getMenu() {
        return menuRepository.getMenu();
    }

    public Optional<MenuItem> findMenuItem(String itemId) {
        return menuRepository.findItemById(itemId);
    }
}

// MenuController only talks to the facade
@GetMapping
public MenuNodeResponse getMenu() {
    return MenuMapper.toResponse(facade.getMenu());
}
""")
    story += pattern(
        "Builder: assembling orders", "`OrderBuilder` and `Order` in `domain/order`",
        "`OrderBuilder` assembles an `Order` step by step (table, customer, items, notes) and validates "
        "it in `build()`, so an order can never exist without a table number or at least one item.",
        pending_note="Code snippet to be added by Sakshi: the core of `OrderBuilder`.")
    story += pattern(
        "Decorator: order add-ons", "`AddOnDecorator`, `ExtraCheese`, `MakeItCombo`, `ExtraSpicy` in `domain/order`",
        "Each add-on IS-A `OrderItem` and HAS-A wrapped `OrderItem`. Stacking add-ons extends the "
        "description and adds to the price without a subclass for every combination.",
        pending_note="Code snippet to be added by Sakshi: `AddOnDecorator` and one concrete add-on.")
    story += pattern(
        "State: the order lifecycle", "`OrderState` and the six state classes in `domain/order`",
        "Each status (Placed, Preparing, Ready, Served, Paid, Cancelled) is its own class implementing "
        "`OrderState`. `Order` holds its current state and delegates `advance()` and `cancel()` to it, so "
        "the rules live in the states instead of an if-else on a status field. An invalid move, such as "
        "cancelling an order that was already served, is rejected by the state itself.",
        pending_note="Code snippet to be added by Sakshi: `OrderState` and one concrete state.")
    story += pattern(
        "Command: kitchen requests", "`OrderCommand`, `SendToKitchenCommand`, `CancelOrderCommand`, `Kitchen` in `domain/kitchen`",
        "Kitchen requests are objects implementing `OrderCommand`. The `Kitchen` queues and executes "
        "them and keeps a history, so the last command can be undone.",
        pending_note="Code snippet to be added by Ganesh: one command plus the `Kitchen` execute and undo methods.")
    story += pattern(
        "Observer: order notifications", "`OrderObserver`, `KitchenDisplay`, `WaiterNotifier` in `domain/kitchen`",
        "The kitchen notifies every attached `OrderObserver` when an order is sent or cancelled. In "
        "Milestone 2 a live browser feed becomes one more observer.",
        pending_note="Code snippet to be added by Ganesh: the notify logic and one observer.")
    story += pattern(
        "Singleton: one kitchen", "`Kitchen` in `domain/kitchen`",
        "A restaurant has one kitchen, so every part of the app must see the same queue, history, and "
        "observers. `Kitchen` has a private constructor and a static `getInstance()`, which makes a second "
        "kitchen impossible.",
        pending_note="Code snippet to be added by Ganesh: the `Kitchen` instance field, constructor, and `getInstance()`.")
    story += pattern(
        "Strategy: pricing", "`PricingStrategy` and its three implementations in `domain/pricing`",
        "`RegularPricing`, `HappyHourPricing`, and `StudentDiscountPricing` implement "
        "`PricingStrategy`, and checkout swaps between them at runtime without any if-else on the "
        "discount type.",
        pending_note="Code snippet to be added by Thejashvi: the strategy interface in use and one strategy.")
    story += pattern(
        "Adapter: legacy payment terminal", "`PaymentProcessor`, `PosTerminalAdapter`, `LegacyPosTerminal` in `domain/payment`",
        "The legacy POS terminal has an awkward API with its own amount and status formats. "
        "`PosTerminalAdapter` IS-A `PaymentProcessor` and HAS-A `LegacyPosTerminal`, translating the "
        "clean `pay(orderId, amount)` call into the terminal's format and back into a `PaymentResult`.",
        pending_note="Code snippet to be added by Thejashvi: `PosTerminalAdapter`.")
    story += pattern(
        "Template Method: the checkout flow", "`CheckoutProcess`, `DineInCheckout`, `TakeoutCheckout` in `domain/checkout`",
        "`CheckoutProcess` defines one `final` `checkout()` method that always runs the same steps in the "
        "same order: take the subtotal, apply the pricing strategy, add the order-type charge, pay through "
        "the `PaymentProcessor`, and build the receipt. `DineInCheckout` and `TakeoutCheckout` override "
        "only the steps that differ, so the flow cannot be reordered or skipped. It ties the Strategy and "
        "Adapter patterns together.",
        pending_note="Code snippet to be added by Thejashvi: `CheckoutProcess.checkout()` and one subclass.")

    # 5. Tech stack
    story.append(CondPageBreak(3.2 * inch))
    story.append(section("Tech Stack"))
    story.append(table([
        ["Layer", "Technology", "Notes"],
        ["Language", "Java 21", "Builds and runs on JDK 21 or newer"],
        ["Backend", "Spring Boot 4.1 (Spring Web MVC)", "REST API; design patterns kept in plain Java under `domain/`"],
        ["Build", "Maven, via the bundled Maven wrapper", "No local Maven install needed"],
        ["Frontend", "React 19, Vite 8", "Vite proxies `/api` to the backend during development"],
        ["Storage", "In-memory repositories", "Milestone 2 moves to H2 with Spring Data JPA"],
        ["Testing", "JUnit 5 (Spring Boot test starter)", "Unit tests for the menu, plus a context-load test"],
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
        ["Move an order through Placed, Preparing, Ready, Served, and Paid, rejecting invalid moves",
         "`POST /api/orders/{orderId}/advance`, startup console demo"],
        ["Send an order to the kitchen, cancel it, and undo the last kitchen command, all through one shared kitchen",
         "Startup console demo, kitchen section"],
        ["Notify the kitchen display and the waiter whenever an order is sent or cancelled",
         "Startup console demo, kitchen section"],
        ["Price an order as regular, happy hour, or student discount, chosen at runtime",
         "Startup console demo, pricing section"],
        ["Pay through a legacy POS terminal via an adapter and get a clean payment result",
         "Startup console demo, payment section"],
        ["Check out as dine-in or takeout through the same fixed checkout steps, with a receipt",
         "Startup console demo, checkout section"],
        ["Walk through every pattern in the console each time the backend starts", "`mvnw spring-boot:run`"],
        ["Automated tests for the menu tree and factories", "`mvnw test`"],
    ], [CONTENT_W * 0.6, CONTENT_W * 0.4]))
    story.append(Spacer(1, 16))

    # 7. Planned
    story.append(CondPageBreak(5.6 * inch))
    story.append(section("Functionalities Planned for Milestone 2"))
    story.append(table([
        ["Functionality", "Pattern", "Owner"],
        ["Lunch and dinner menus that switch by time of day", "State", "Sujay"],
        ["Daily specials cloned from existing dishes with a new name or price", "Prototype", "Sujay"],
        ["Database storage with H2 and Spring Data JPA, replacing the in-memory repositories",
         "Repository interfaces (already in place)", "Sujay"],
        ["Order persistence, so orders survive a restart", "Repository interfaces", "Sakshi"],
        ["Waiter POS page for building orders in the browser", "Frontend page", "Sakshi"],
        ["Live kitchen display page that updates on its own through Server-Sent Events", "Observer", "Ganesh"],
        ["Staff login with Spring Security and role-based permissions on kitchen commands",
         "Decorator (`AuthorizedCommand`)", "Thejashvi"],
        ["Login and checkout pages", "Frontend page", "Thejashvi"],
        ["Full `RestaurantFacade` covering orders, kitchen, and checkout", "Facade", "Sujay, with each owner"],
    ], [CONTENT_W * 0.56, CONTENT_W * 0.26, CONTENT_W * 0.18]))
    story.append(Spacer(1, 6))
    story.append(para("If time allows after Milestone 2: table reservations and "
                      "inventory with low-stock alerts."))
    story.append(Spacer(1, 10))

    # 8. Contributions
    story.append(KeepTogether([section("Team Contributions"), table([
        ["Member", "Contribution"],
        ["Sujay Sanakka Nagarajappa",
         "Composite, Factory Method, and Facade. Project setup (Spring Boot backend, React and Vite "
         "frontend, repository layout); menu subsystem; `RestaurantFacade` and the menu REST API; shared "
         "interfaces for every subsystem; startup demo framework; React menu page; README; UML class "
         "diagram and tech stack sections; document build and final submission"],
        ["Sakshi Deelip Sawant",
         "Builder, Decorator, and State. Order subsystem with `OrderBuilder`, add-on decorators, and the "
         "order lifecycle states; order REST API; order demo; Builder, Decorator, and State sections"],
        ["Ganesh Kishor Shetty",
         "Command, Observer, and Singleton. Kitchen subsystem with send, cancel, and undo commands, the "
         "kitchen display and waiter notifier, and the single shared `Kitchen`; kitchen demo; problem "
         "statement and functionality sections; Command, Observer, and Singleton sections"],
        ["Thejashvi Venugopal",
         "Strategy, Adapter, and Template Method. Pricing strategies (regular, happy hour, student), the "
         "legacy POS terminal adapter, and the dine-in and takeout checkout flow; checkout demo; Strategy, "
         "Adapter, and Template Method sections; testing the submission on a fresh machine from the README"],
    ], [1.75 * inch, CONTENT_W - 1.75 * inch], label_col=True)]))

    doc = Doc(path)
    doc.multiBuild(story)


if __name__ == "__main__":
    default_out = Path(__file__).resolve().parents[2] / "milestones" / "m1" / "Group4_Milestone1_Document.pdf"
    out = Path(sys.argv[1]) if len(sys.argv) > 1 else default_out
    out.parent.mkdir(parents=True, exist_ok=True)
    build(str(out))
    print(f"Wrote {out}")
