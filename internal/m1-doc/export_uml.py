"""Exports the UML class diagram to code/docs/uml/ as a PDF and as PNG images.

Run from anywhere:  python internal/m1-doc/export_uml.py
Needs: pip install reportlab pymupdf
"""
import sys
from pathlib import Path

from reportlab.graphics import renderPDF
from reportlab.pdfgen.canvas import Canvas

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import build_m1_pdf  # noqa: E402,F401  (registers the fonts the diagram uses)
from uml import uml_part_a, uml_part_b  # noqa: E402

OUT = HERE.parents[1] / "code" / "docs" / "uml"
MARGIN = 24


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    parts = [("class-diagram-1-facade-menu-order", uml_part_a(760)),
             ("class-diagram-2-kitchen-pricing-payment", uml_part_b(760))]

    pdf_path = OUT / "class-diagram.pdf"
    c = Canvas(str(pdf_path))
    c.setTitle("Group 4 Bistro: UML class diagram")
    for _, drawing in parts:
        c.setPageSize((drawing.width + 2 * MARGIN, drawing.height + 2 * MARGIN))
        renderPDF.draw(drawing, c, MARGIN, MARGIN)
        c.showPage()
    c.save()
    print(f"Wrote {pdf_path}")

    try:
        import pymupdf as fitz
    except ImportError:
        print("PyMuPDF not installed, skipping PNG export (pip install pymupdf)")
        return
    doc = fitz.open(str(pdf_path))
    for page, (name, _) in zip(doc, parts):
        png = OUT / f"{name}.png"
        page.get_pixmap(dpi=180).save(str(png))
        print(f"Wrote {png}")


if __name__ == "__main__":
    main()
