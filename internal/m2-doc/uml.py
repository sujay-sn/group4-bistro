"""UML class diagram for the Milestone 1 document, drawn as ReportLab vector graphics.

Coordinates are written in the same top-left-origin system as the diagram in the
team's Claude Doc (760 units wide) and flipped to ReportLab's bottom-left origin.
"""
import math

from reportlab.graphics.shapes import Drawing, Group, Line, PolyLine, Polygon, Rect, String
from reportlab.lib.colors import HexColor

EDGE = HexColor("#6B7280")
GRID = HexColor("#CBD2DC")
TINT = HexColor("#F3F5F8")
ACCENT = HexColor("#1F4E8C")
ACCENT_FILL = HexColor("#E7EEF8")
INK = HexColor("#111827")
QUIET = HexColor("#4B5563")
WHITE = HexColor("#FFFFFF")

SANS = "Sans"
SANS_BOLD = "Sans-Bold"

M, O = 200, 612
O_H = 348
K = O + O_H + 24
K_H = 396
P = K + K_H + 24
P_H = 440
DASH = [4, 3]


class Canvas:
    def __init__(self, y0, y1):
        self.y0, self.y1 = y0, y1
        self.g = Group()

    def Y(self, y):
        return self.y1 - y

    def rect(self, x, y, w, h, stroke=EDGE, fill=None, sw=1.1, rx=6, dash=None):
        self.g.add(Rect(x, self.Y(y + h), w, h, rx=rx, ry=rx, strokeColor=stroke,
                        fillColor=fill, strokeWidth=sw, strokeDashArray=dash))

    def line(self, x1, y1, x2, y2, dash=None, color=EDGE, sw=1.1):
        self.g.add(Line(x1, self.Y(y1), x2, self.Y(y2), strokeColor=color,
                        strokeWidth=sw, strokeDashArray=dash))

    def path(self, pts, dash=None, arrow=False):
        flat = []
        for x, y in pts:
            flat += [x, self.Y(y)]
        self.g.add(PolyLine(flat, strokeColor=EDGE, strokeWidth=1.1, strokeDashArray=dash))
        if arrow:
            (xa, ya), (xb, yb) = pts[-2], pts[-1]
            ang = math.atan2(yb - ya, xb - xa)
            for side in (-1, 1):
                a = ang + math.pi - side * math.radians(28)
                self.line(xb, yb, xb + 7 * math.cos(a), yb + 7 * math.sin(a), sw=1.2)

    def poly(self, pts, fill=None):
        flat = []
        for x, y in pts:
            flat += [x, self.Y(y)]
        self.g.add(Polygon(flat, strokeColor=EDGE, strokeWidth=1.1,
                           fillColor=fill if fill is not None else WHITE))

    def text(self, x, y, s, size=11.5, bold=False, anchor="start", color=INK):
        self.g.add(String(x, self.Y(y), s, fontName=SANS_BOLD if bold else SANS,
                          fontSize=size, fillColor=color, textAnchor=anchor))

    # UML helpers
    def cls(self, x, y, w, h, name, lines, planned=False):
        """A class box; planned=True draws it dashed (arrives in Milestone 2)."""
        self.rect(x, y, w, h, fill=WHITE, dash=DASH if planned else None)
        self.line(x, y + 28, x + w, y + 28, sw=0.9, dash=DASH if planned else None)
        self.text(x + w / 2, y + 19, name, size=13, bold=True, anchor="middle")
        for i, s in enumerate(lines):
            self.text(x + 12, y + 44 + 16 * i, s)

    def pkg(self, y, h, label):
        self.rect(24, y, 680, h, stroke=GRID, fill=TINT, sw=0.9, rx=10)
        self.text(40, y + 21, label, size=13, bold=True, color=ACCENT)

    def tri_up(self, x, y):
        self.poly([(x, y), (x - 6, y + 12), (x + 6, y + 12)])

    def tri_left(self, x, y):
        self.poly([(x, y), (x + 12, y - 6), (x + 12, y + 6)])

    def tri_right(self, x, y):
        self.poly([(x, y), (x - 12, y - 6), (x - 12, y + 6)])

    def dia_v(self, x, y, d, solid):
        self.poly([(x, y), (x + 6, y + 6 * d), (x, y + 12 * d), (x - 6, y + 6 * d)],
                  fill=EDGE if solid else WHITE)

    def dia_h(self, x, y, solid):
        self.poly([(x, y), (x + 6, y - 6), (x + 12, y), (x + 6, y + 6)],
                  fill=EDGE if solid else WHITE)


def _header(c):
    c.text(24, 30, "RestaurantFacade fronts four pattern-based packages", size=15, bold=True)
    c.rect(24, 44, 340, 132, stroke=ACCENT, fill=ACCENT_FILL, sw=1.8)
    c.line(24, 72, 364, 72, color=ACCENT, sw=0.9)
    c.text(194, 63, "RestaurantFacade  \u00abFacade\u00bb", size=13, bold=True, anchor="middle")
    c.text(36, 88, "- menuRepository, orderRepository")
    c.text(36, 104, "- kitchen = Kitchen.getInstance(), observers")
    c.text(36, 120, "- pricingStrategies, paymentProcessor, checkouts")
    c.text(36, 136, "+ getMenu(), placeOrder(), getOpenOrders(), advanceOrder()")
    c.text(36, 152, "+ sendToKitchen(), cancelOrder(), undoLastCommand()")
    c.text(36, 168, "+ checkout(orderId, orderType, pricingStrategy)")
    # notation key
    c.rect(388, 44, 316, 132, stroke=GRID, fill=WHITE, sw=0.9)
    c.line(388, 72, 704, 72, color=GRID, sw=0.9)
    c.text(546, 63, "Notation", size=13, bold=True, anchor="middle")
    c.line(404, 84, 432, 84)
    c.tri_right(444, 84)
    c.text(456, 88, "extends a class")
    c.line(404, 100, 432, 100, dash=DASH)
    c.tri_right(444, 100)
    c.text(456, 104, "implements an interface")
    c.dia_h(404, 116, True)
    c.path([(416, 116), (444, 116)], arrow=True)
    c.text(456, 120, "owns its parts (composition)")
    c.dia_h(404, 132, False)
    c.path([(416, 132), (444, 132)], arrow=True)
    c.text(456, 136, "holds references (aggregation)")
    c.path([(404, 148), (444, 148)], dash=DASH, arrow=True)
    c.text(456, 152, "uses or creates")


def _menu(c):
    c.pkg(M, 388, "menu: Composite, Factory Method")
    c.cls(40, M + 32, 256, 84, "MenuComponent \u00ababstract\u00bb",
          ["- id, name, description", "+ add(), remove(), getChildren()",
           "+ render(), findItem(), countItems()"])
    c.cls(416, M + 32, 272, 52, "MenuItemFactory \u00abinterface\u00bb",
          ["+ createItem(id, name, desc, price, veg)"])
    c.cls(40, M + 172, 216, 68, "MenuCategory",
          ["- children: List<MenuComponent>", "+ add(child), countItems()"])
    c.cls(272, M + 172, 200, 68, "MenuItem \u00ababstract\u00bb",
          ["- price, vegetarian", "+ getType(), getStation()"])
    c.cls(488, M + 172, 200, 100, "Concrete factories",
          ["StarterFactory", "MainCourseFactory", "DessertFactory", "BeverageFactory"])
    c.cls(242, M + 320, 260, 52, "Concrete menu items",
          ["Starter, MainCourse, Dessert, Beverage"])
    c.tri_up(168, M + 116)
    c.path([(168, M + 128), (168, M + 144)])
    c.path([(148, M + 144), (372, M + 144)])
    c.path([(148, M + 144), (148, M + 172)])
    c.path([(372, M + 144), (372, M + 172)])
    c.dia_v(72, M + 172, -1, True)
    c.path([(72, M + 160), (72, M + 116)], arrow=True)
    c.text(80, M + 140, "0..*", color=QUIET)
    c.tri_up(372, M + 240)
    c.path([(372, M + 252), (372, M + 320)])
    c.tri_up(588, M + 84)
    c.path([(588, M + 96), (588, M + 172)], dash=DASH)
    c.path([(520, M + 272), (520, M + 346), (502, M + 346)], dash=DASH, arrow=True)
    c.text(528, M + 314, "creates", color=QUIET)


def _order(c):
    c.pkg(O, O_H, "order: Builder, Decorator, State")
    c.cls(40, O + 32, 184, 84, "OrderBuilder",
          ["- table, customer, items", "+ forTable(), addItem()", "+ notes(), build(): Order"])
    c.cls(256, O + 32, 184, 84, "Order",
          ["- id, table, items, notes", "- state: OrderState", "+ advance(), cancel(), pay()"])
    c.cls(496, O + 32, 192, 68, "OrderItem \u00abinterface\u00bb",
          ["+ getDescription()", "+ getPrice()"])
    c.cls(280, O + 156, 176, 68, "BaseOrderItem", ["- menuItem: MenuItem", "+ getPrice()"])
    c.cls(472, O + 156, 216, 68, "AddOnDecorator \u00ababstract\u00bb",
          ["- wrapped: OrderItem", "+ getPrice() adds its extra"])
    c.cls(440, O + 264, 248, 52, "Concrete add-ons", ["ExtraCheese, MakeItCombo, ExtraSpicy"])
    c.path([(224, O + 74), (256, O + 74)], dash=DASH, arrow=True)
    c.dia_h(440, O + 74, True)
    c.path([(452, O + 74), (496, O + 74)], arrow=True)
    c.text(474, O + 66, "1..*", anchor="middle", color=QUIET)
    c.tri_up(580, O + 100)
    c.path([(580, O + 112), (580, O + 128)], dash=DASH)
    c.path([(368, O + 128), (580, O + 128)], dash=DASH)
    c.path([(368, O + 128), (368, O + 156)], dash=DASH)
    c.path([(580, O + 128), (580, O + 156)], dash=DASH)
    c.dia_v(664, O + 156, -1, False)
    c.path([(664, O + 144), (664, O + 100)], arrow=True)
    c.text(656, O + 124, "wraps", anchor="end", color=QUIET)
    c.tri_up(580, O + 224)
    c.path([(580, O + 236), (580, O + 264)])
    # AddOn maps API codes to decorators
    c.cls(272, O + 264, 152, 68, "AddOn \u00abenum\u00bb", ["+ fromCode(code)", "+ applyTo(item)"])
    c.path([(424, O + 290), (440, O + 290)], dash=DASH, arrow=True)
    # State
    c.cls(40, O + 156, 216, 68, "OrderState \u00abinterface\u00bb",
          ["+ getName()", "+ advance(), cancel(), pay()"])
    c.cls(40, O + 264, 216, 68, "Concrete states",
          ["Placed, Preparing, Ready,", "Served, Paid, Cancelled"])
    c.dia_v(272, O + 116, 1, False)
    c.path([(272, O + 128), (272, O + 140), (148, O + 140), (148, O + 156)], arrow=True)
    c.text(210, O + 134, "current state", anchor="middle", color=QUIET)
    c.tri_up(148, O + 224)
    c.path([(148, O + 236), (148, O + 264)], dash=DASH)


def _kitchen(c):
    c.pkg(K, K_H, "kitchen: Command, Observer, Singleton")
    c.cls(232, K + 32, 296, 132, "Kitchen \u00abSingleton\u00bb",
          ["- INSTANCE: Kitchen (static)", "- pending, history: OrderCommand",
           "- tickets, observers", "+ getInstance(), submit(), execute(), undoLast()",
           "+ attach(), detach(), notifyObservers()", "+ orderStatusChanged(order)"])
    c.cls(40, K + 204, 208, 68, "OrderCommand \u00abinterface\u00bb",
          ["+ execute(), undo()", "+ describe()"])
    c.cls(472, K + 204, 216, 52, "OrderObserver \u00abinterface\u00bb",
          ["+ update(order, OrderEvent)"])
    c.cls(40, K + 312, 208, 68, "Concrete commands",
          ["SendToKitchenCommand", "CancelOrderCommand"])
    c.cls(472, K + 312, 216, 68, "Concrete observers", ["KitchenDisplay, WaiterNotifier", "KitchenEventStream (live SSE)"])
    c.dia_v(300, K + 164, 1, False)
    c.path([(300, K + 176), (300, K + 188), (144, K + 188), (144, K + 204)], arrow=True)
    c.text(214, K + 182, "queues 0..*", anchor="middle", color=QUIET)
    c.dia_v(460, K + 164, 1, False)
    c.path([(460, K + 176), (460, K + 188), (580, K + 188), (580, K + 204)], arrow=True)
    c.text(548, K + 182, "notifies 0..*", anchor="middle", color=QUIET)
    c.tri_up(144, K + 272)
    c.path([(144, K + 284), (144, K + 312)], dash=DASH)
    # AuthorizedCommand: a decorator around any OrderCommand that checks the staff role first
    c.cls(264, K + 312, 192, 68, "AuthorizedCommand",
          ["- wrapped: OrderCommand", "- allowedRoles: StaffRole"])
    c.path([(360, K + 312), (360, K + 296), (144, K + 296)], dash=DASH)
    c.tri_up(580, K + 256)
    c.path([(580, K + 268), (580, K + 312)], dash=DASH)


def _payment(c):
    c.pkg(P, P_H, "pricing, payment, checkout: Strategy, Adapter, Template Method")
    c.cls(200, P + 32, 272, 84, "CheckoutProcess \u00ababstract\u00bb",
          ["- payment: PaymentProcessor", "+ checkout(order, pricing): Receipt",
           "+ orderTypeCharge(amount): double"])
    c.cls(528, P + 32, 160, 68, "Concrete checkouts", ["DineInCheckout", "TakeoutCheckout"])
    c.path([(528, P + 66), (484, P + 66)])
    c.tri_left(472, P + 66)
    c.cls(40, P + 156, 240, 68, "PricingStrategy \u00abinterface\u00bb",
          ["+ getName()", "+ apply(subtotal): double"])
    c.cls(40, P + 264, 240, 84, "Concrete strategies",
          ["RegularPricing", "HappyHourPricing", "StudentDiscountPricing"])
    c.cls(448, P + 156, 240, 52, "PaymentProcessor \u00abinterface\u00bb",
          ["+ pay(orderId, amount): PaymentResult"])
    c.cls(448, P + 248, 240, 68, "PosTerminalAdapter",
          ["- terminal: LegacyPosTerminal", "+ pay(): converts cents and status"])
    c.cls(448, P + 356, 240, 68, "LegacyPosTerminal",
          ["+ processTransaction(ref, cents): int", "+ getLastAuthCode()"])
    c.path([(240, P + 116), (240, P + 136), (160, P + 136), (160, P + 156)], dash=DASH, arrow=True)
    c.text(200, P + 131, "applies", anchor="middle", color=QUIET)
    c.dia_v(432, P + 116, 1, False)
    c.path([(432, P + 128), (432, P + 136), (568, P + 136), (568, P + 156)], arrow=True)
    c.text(500, P + 131, "pays through", anchor="middle", color=QUIET)
    c.tri_up(160, P + 224)
    c.path([(160, P + 236), (160, P + 264)], dash=DASH)
    c.tri_up(568, P + 208)
    c.path([(568, P + 220), (568, P + 248)], dash=DASH)
    c.dia_v(568, P + 316, 1, False)
    c.path([(568, P + 328), (568, P + 356)], arrow=True)
    c.text(578, P + 344, "adapts", color=QUIET)


def _finish(c, width_pt):
    s = width_pt / 760.0
    h = (c.y1 - c.y0) * s
    c.g.transform = (s, 0, 0, s, 0, 0)
    d = Drawing(width_pt, h)
    d.add(c.g)
    return d


def uml_part_a(width_pt):
    """Facade, notation, menu and order packages."""
    y1 = O + O_H + 8
    c = Canvas(0, y1)
    _header(c)
    c.path([(194, 176), (194, 188), (728, 188), (728, y1)])
    c.path([(728, M + 16), (704, M + 16)], arrow=True)
    c.path([(728, O + 16), (704, O + 16)], arrow=True)
    _menu(c)
    _order(c)
    return _finish(c, width_pt)


def uml_part_b(width_pt):
    """Kitchen and pricing, payment, checkout packages (the facade link continues from part A)."""
    y0 = K - 32
    c = Canvas(y0, P + P_H + 16)
    c.text(716, K - 14, "continued from RestaurantFacade", anchor="end", color=QUIET)
    c.path([(728, y0), (728, P + 16)])
    c.path([(728, K + 16), (704, K + 16)], arrow=True)
    c.path([(728, P + 16), (704, P + 16)], arrow=True)
    _kitchen(c)
    _payment(c)
    return _finish(c, width_pt)
