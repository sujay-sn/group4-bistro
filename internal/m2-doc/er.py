"""ER diagram for the Milestone 2 document, drawn with the same helpers as the UML diagram.

Coordinates use the same top-left-origin, 760-unit-wide system as uml.py.
"""
from uml import ACCENT, ACCENT_FILL, EDGE, INK, QUIET, WHITE, Canvas, _finish

ROW = 16
HEAD = 28


def _entity(c, x, y, w, name, fields):
    """Draws a table box: name band, then one row per column. fields: (key, column, type)."""
    h = HEAD + ROW * len(fields) + 12
    c.rect(x, y, w, h, fill=WHITE)
    c.rect(x, y, w, HEAD, stroke=ACCENT, fill=ACCENT_FILL, sw=1.1, rx=6)
    c.text(x + w / 2, y + 19, name, size=13, bold=True, anchor="middle")
    for i, (key, column, kind) in enumerate(fields):
        yy = y + HEAD + 18 + ROW * i
        if key:
            c.text(x + 12, yy, key, size=10.5, bold=True, color=ACCENT)
        c.text(x + 40, yy, column, bold=(key == "PK"))
        c.text(x + w - 12, yy, kind, anchor="end", color=QUIET)
    return h


def er_diagram(width_pt):
    c = Canvas(0, 470)
    c.text(24, 22, "H2 schema (dev profile), created from the JPA entities", size=15, bold=True)

    _entity(c, 24, 64, 310, "menu_category", [
        ("PK", "id", "string"),
        ("", "name", "string"),
        ("", "description", "string"),
        ("FK", "parent_id", "string, null for root"),
        ("", "position", "int"),
    ])
    item_h = _entity(c, 426, 64, 310, "menu_item", [
        ("PK", "id", "string"),
        ("FK", "category_id", "string"),
        ("", "position", "int"),
        ("", "name", "string"),
        ("", "description", "string"),
        ("", "price", "double"),
        ("", "vegetarian", "boolean"),
        ("", "item_type", "string"),
    ])
    _entity(c, 24, 300, 310, "orders", [
        ("PK", "id", "string, e.g. ORD-1001"),
        ("", "table_number", "int"),
        ("", "customer_name", "string"),
        ("", "notes", "string"),
        ("", "status", "string, e.g. PLACED"),
        ("", "placed_at", "timestamp"),
    ])
    _entity(c, 426, 300, 310, "order_line", [
        ("PK", "id", "bigint"),
        ("FK", "order_id", "string"),
        ("", "line_number", "int"),
        ("FK", "menu_item_id", "string"),
        ("", "add_on_codes", "string"),
    ])

    # menu_category parent of menu_category (self reference, drawn above the box)
    c.path([(110, 64), (110, 46), (250, 46), (250, 64)], arrow=True)
    c.text(180, 41, "parent of", anchor="middle", color=QUIET)
    c.text(102, 58, "1", anchor="end", color=INK)
    c.text(258, 58, "0..*", color=INK)

    # menu_category contains menu_item
    c.path([(334, 110), (426, 110)], arrow=True)
    c.text(380, 103, "contains", anchor="middle", color=QUIET)
    c.text(340, 124, "1", color=INK)
    c.text(420, 124, "0..*", anchor="end", color=INK)

    # orders has order_line
    c.path([(334, 346), (426, 346)], arrow=True)
    c.text(380, 339, "has", anchor="middle", color=QUIET)
    c.text(340, 360, "1", color=INK)
    c.text(420, 360, "1..*", anchor="end", color=INK)

    # menu_item ordered as order_line
    c.path([(581, 64 + item_h), (581, 300)], arrow=True)
    c.text(589, 64 + item_h + 30, "ordered as", color=QUIET)
    c.text(589, 64 + item_h + 14, "1", color=INK)
    c.text(589, 296, "0..*", color=INK)

    c.text(24, 466, "Arrows point from the \"one\" side to the \"many\" side.", size=10.5, color=QUIET)
    return _finish(c, width_pt)
