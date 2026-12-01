# -*- coding: utf-8 -*-
"""
Generator PDF CV satu halaman (ATS-friendly).
Jalankan dari akar repo:  python3 cv/build_cv.py
"""

import os
import sys

from reportlab.lib.colors import Color, HexColor
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, Flowable, Frame, KeepTogether,
                                PageTemplate, Paragraph, Spacer, Table, TableStyle)

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import content as C  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
FONT_DIR = os.path.join(HERE, "fonts")

# ---------------------------------------------------------------- palet warna
INK = HexColor("#17222C")        # teks utama
INK_SOFT = HexColor("#3A4753")   # teks isi
MUTED = HexColor("#6B7682")      # tanggal / meta
ACCENT = HexColor("#0E6E63")     # aksen hijau-teal
HAIR = HexColor("#DCE3E8")       # garis tipis
TINT = HexColor("#EAF3F1")

# ------------------------------------------------------------------- font
FONTS = {
    "PJS": "PlusJakartaSans-Regular.ttf",
    "PJS-Md": "PlusJakartaSans-Medium.ttf",
    "PJS-Sb": "PlusJakartaSans-SemiBold.ttf",
    "PJS-Bd": "PlusJakartaSans-Bold.ttf",
    "PJS-Xb": "PlusJakartaSans-ExtraBold.ttf",
}
for alias, filename in FONTS.items():
    pdfmetrics.registerFont(TTFont(alias, os.path.join(FONT_DIR, filename)))

PAGE_W, PAGE_H = A4
LM = RM = 46
TM, BM = 36, 30
CONTENT_W = PAGE_W - LM - RM

# ------------------------------------------------------------------- style
BODY = ParagraphStyle(
    "body", fontName="PJS", fontSize=8.8, leading=12.7, textColor=INK_SOFT,
    alignment=TA_LEFT, spaceAfter=0,
)
BULLET = ParagraphStyle(
    "bullet", parent=BODY, fontSize=8.7, leading=12.3,
    leftIndent=11, bulletIndent=0, bulletFontName="PJS-Sb", bulletFontSize=8.8,
    bulletColor=ACCENT, spaceAfter=1.1,
)
SKILL = ParagraphStyle(
    "skill", parent=BODY, fontSize=8.55, leading=12.3, spaceAfter=1.2,
)


def esc(text):
    return (text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"))


def safe(text):
    """Teks kecil bertanda kurung siku boleh tetap, tapi escape ampersand."""
    return esc(text)


class Rule(Flowable):
    def __init__(self, width, thickness=0.7, color=HAIR, space_before=0, space_after=0):
        Flowable.__init__(self)
        self.width = width
        self.thickness = thickness
        self.color = color
        self.sb = space_before
        self.sa = space_after
        self.height = thickness + space_before + space_after

    def draw(self):
        self.canv.setStrokeColor(self.color)
        self.canv.setLineWidth(self.thickness)
        y = self.sa + self.thickness / 2.0
        self.canv.line(0, y, self.width, y)


class SectionHeading(Flowable):
    """Judul bagian: blok aksen kecil + huruf kapital + garis tipis di bawah."""

    def __init__(self, text, width, space_before=11.0, space_after=5.4):
        Flowable.__init__(self)
        self.text = text.upper()
        self.width = width
        self.space_before = space_before
        self.space_after = space_after
        self.height = space_before + 12 + space_after

    def draw(self):
        c = self.canv
        base = self.space_after + 1.5
        # blok aksen
        c.setFillColor(ACCENT)
        c.rect(0, base + 0.6, 3.0, 8.2, stroke=0, fill=1)
        # teks judul
        c.setFillColor(ACCENT)
        c.setFont("PJS-Sb", 8.6)
        c.setFillColor(ACCENT)
        c.setFont("PJS-Sb", 8.6)
        c.drawString(9.0, base + 1.2, self.text)
        # garis
        c.setStrokeColor(HAIR)
        c.setLineWidth(0.7)
        c.line(0, 0, self.width, 0)


class EntryHead(Flowable):
    """Baris judul entri: peran (kiri) + waktu (kanan)."""

    def __init__(self, left_markup, right_text, width,
                 left_font="PJS-Bd", left_size=9.8, right_size=8.2):
        Flowable.__init__(self)
        self.width = width
        self.left = Paragraph(
            left_markup,
            ParagraphStyle("eh", fontName=left_font, fontSize=left_size,
                           leading=left_size + 3.4, textColor=INK),
        )
        self.right_text = right_text
        self.right_w = pdfmetrics.stringWidth(right_text, "PJS-Md", right_size)
        self.h = max(self.left.wrap(width - self.right_w - 12, 999)[1],
                     right_size + 3)
        self.height = self.h

    def wrap(self, availWidth, availHeight):
        self.left.wrap(self.width - self.right_w - 12, availHeight)
        return self.width, self.h

    def draw(self):
        c = self.canv
        c.setFillColor(MUTED)
        c.setFont("PJS-Md", 8.2)
        c.drawRightString(self.width, 1.5, self.right_text)
        self.left.drawOn(c, 0, self.height - self.left.height)


class MetaLine(Paragraph):
    pass


def entry(role, org, period, width=CONTENT_W):
    """Bangun blok satu entri pengalaman/pendidikan (header + organisasi)."""
    out = [EntryHead(safe(role), safe(period), width), Spacer(1, 1.2)]
    if org:
        out.append(Paragraph(
            safe(org),
            ParagraphStyle("org", fontName="PJS-Md", fontSize=8.7, leading=11.6,
                           textColor=ACCENT),
        ))
    out.append(Spacer(1, 2.6))
    return out


def bullets(items):
    return [Paragraph(safe(i), BULLET, bulletText="•") for i in items]


def build(path):
    story = []

    # ---------------------------------------------------------- kepala CV
    story.append(Paragraph(
        safe(C.NAMA),
        ParagraphStyle("name", fontName="PJS-Xb", fontSize=23, leading=26.5,
                       textColor=INK),
    ))
    story.append(Spacer(1, 2.6))
    story.append(Paragraph(
        safe(C.TAGLINE),
        ParagraphStyle("tag", fontName="PJS-Sb", fontSize=8.5, leading=11.2,
                       textColor=ACCENT),
    ))
    story.append(Spacer(1, 5.6))
    contact = ParagraphStyle("contact", fontName="PJS", fontSize=8.0, leading=11.2,
                             textColor=MUTED)
    story.append(Paragraph(safe(C.KONTAK_1), contact))
    story.append(Paragraph(safe(C.KONTAK_2), contact))
    story.append(Rule(CONTENT_W, 1.0, ACCENT, space_before=5.6, space_after=0))

    # ---------------------------------------------------------- ringkasan
    story.append(SectionHeading("Ringkasan Profil", CONTENT_W, space_before=8.5))
    story.append(Paragraph(safe(C.RINGKASAN), BODY))

    # ---------------------------------------------------------- pengalaman
    story.append(SectionHeading("Pengalaman", CONTENT_W))
    for i, job in enumerate(C.PENGALAMAN):
        block = entry(job["judul"], job["sub"], job["waktu"])
        block += bullets(job["poin"])
        if i < len(C.PENGALAMAN) - 1:
            block.append(Spacer(1, 9.0))
        story.append(KeepTogether(block))

    # ---------------------------------------------------------- pendidikan
    story.append(SectionHeading("Pendidikan", CONTENT_W))
    for i, edu in enumerate(C.PENDIDIKAN):
        block = entry(edu["judul"], edu["sub"], edu["waktu"])
        if edu["poin"]:
            block += bullets(edu["poin"])
        if i < len(C.PENDIDIKAN) - 1:
            block.append(Spacer(1, 7.8))
        story.append(KeepTogether(block))

    # ---- proyek (opsional, hanya muncul kalau daftar PROYEK diisi)
    if getattr(C, "PROYEK", None):
        story.append(SectionHeading("Proyek", CONTENT_W))
        for i, proj in enumerate(C.PROYEK):
            block = entry(proj["judul"], proj["sub"], proj["waktu"])
            block += bullets(proj["poin"])
            if i < len(C.PROYEK) - 1:
                block.append(Spacer(1, 9.0))
            story.append(KeepTogether(block))

    # ------------------------------------------- dua kolom: keterampilan | sertifikasi
    gap = 22
    col_w = (CONTENT_W - gap) / 2.0

    left = [SectionHeading("Keterampilan", col_w)]
    for label, value in C.KETERAMPILAN:
        left.append(Paragraph(
            f"<font name='PJS-Bd' color='#17222C'>{esc(label)}</font><br/>"
            f"<font color='#3A4753'>{esc(value)}</font>",
            ParagraphStyle("sk2", parent=SKILL, fontSize=8.5, leading=12.0,
                           spaceAfter=5.8),
        ))

    right = [SectionHeading("Sertifikasi & Penghargaan", col_w)]

    def cert_block(title, sub, when):
        return Paragraph(
            f"<font name='PJS-Bd' color='#17222C'>{esc(title)}</font>"
            f"<br/><font color='#3A4753'>{esc(sub)}</font>"
            f"<br/><font name='PJS-Md' size='7.7' color='#6B7682'>{esc(when)}</font>",
            ParagraphStyle("cert", parent=SKILL, fontSize=8.5, leading=12.0,
                           spaceAfter=6.8),
        )

    for item in C.SERTIFIKASI:
        right.append(cert_block(item["judul"], item["sub"], item["waktu"]))
    for item in C.PENGHARGAAN:
        right.append(cert_block(item["judul"], item["sub"], item["waktu"]))

    tbl = Table([[left, "", right]], colWidths=[col_w, gap, col_w])
    tbl.setStyle(TableStyle([
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("LEFTPADDING", (0, 0), (-1, -1), 0),
        ("RIGHTPADDING", (0, 0), (-1, -1), 0),
        ("TOPPADDING", (0, 0), (-1, -1), 0),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 0),
        ("LINEBEFORE", (2, 0), (2, 0), 0.7, HAIR),
        ("LEFTPADDING", (2, 0), (2, 0), 11),
    ]))
    story.append(Spacer(1, 3.5))
    story.append(tbl)

    doc = BaseDocTemplate(
        path, pagesize=A4, leftMargin=LM, rightMargin=RM,
        topMargin=TM, bottomMargin=BM,
        title=f"CV {C.NAMA}", author=C.NAMA, subject="Curriculum Vitae",
    )
    frame = Frame(LM, BM, CONTENT_W, PAGE_H - TM - BM, id="body",
                  leftPadding=0, rightPadding=0, topPadding=0, bottomPadding=0)
    doc.addPageTemplates([PageTemplate(id="one", frames=[frame])])
    doc.build(story)
    return path


if __name__ == "__main__":
    out = os.path.join(os.path.dirname(HERE), "CV-ATS-Teknik-Informatika.pdf")
    build(out)
    print("PDF ditulis:", out)
