# -*- coding: utf-8 -*-
"""
Generator versi Word (.docx) dari isi yang sama dengan PDF.
Jalankan dari akar repo:  python3 cv/build_docx.py
"""

import os
import sys

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_TAB_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import content as C  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))

INK = RGBColor(0x17, 0x22, 0x2C)
SOFT = RGBColor(0x3A, 0x47, 0x53)
MUTED = RGBColor(0x6B, 0x76, 0x82)
ACCENT = RGBColor(0x0E, 0x6E, 0x63)
ACCENT_HEX = "0E6E63"
HAIR_HEX = "DCE3E8"

FONT = "Calibri"  # aman di Word/Windows; ganti ke "Arial" kalau lebih suka


def set_bottom_border(paragraph, color=HAIR_HEX, size="6", space="2"):
    p_pr = paragraph._p.get_or_add_pPr()
    borders = OxmlElement("w:pBdr")
    bottom = OxmlElement("w:bottom")
    bottom.set(qn("w:val"), "single")
    bottom.set(qn("w:sz"), size)
    bottom.set(qn("w:space"), space)
    bottom.set(qn("w:color"), color)
    borders.append(bottom)
    p_pr.append(borders)


def set_paragraph_shading(paragraph, fill_hex):
    p_pr = paragraph._p.get_or_add_pPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), fill_hex)
    p_pr.append(shd)


def no_space(paragraph, before=0, after=0):
    pf = paragraph.paragraph_format
    pf.space_before = Pt(before)
    pf.space_after = Pt(after)
    return paragraph


def run(paragraph, text, size=9, bold=False, color=SOFT, font=FONT, caps=False):
    r = paragraph.add_run(text)
    r.font.name = font
    r.font.size = Pt(size)
    r.font.bold = bold
    r.font.color.rgb = color
    r.font.all_caps = caps
    rpr = r._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    for attr in ("w:ascii", "w:hAnsi", "w:cs"):
        rfonts.set(qn(attr), font)
    return r


def section(doc, title, space_before=9):
    p = doc.add_paragraph()
    no_space(p, before=space_before, after=5)
    run(p, "▍", size=9.5, bold=True, color=ACCENT)
    run(p, title.upper(), size=8.8, bold=True, color=ACCENT)
    set_bottom_border(p, HAIR_HEX, size="6", space="3")
    return p


def entry_head(doc, role, period, space_before=5):
    p = doc.add_paragraph()
    no_space(p, before=space_before, after=1)
    p.paragraph_format.tab_stops.add_tab_stop(Cm(17.8), WD_TAB_ALIGNMENT.RIGHT)
    run(p, role, size=10, bold=True, color=INK)
    run(p, "\t" + period, size=8.3, bold=False, color=MUTED)
    return p


def entry(doc, role, sub, period, points, space_before=5, gap_after=7):
    entry_head(doc, role, period, space_before=space_before)
    if sub:
        p = doc.add_paragraph()
        no_space(p, before=0, after=2)
        run(p, sub, size=8.8, color=ACCENT)
    for point in points:
        bp = doc.add_paragraph(style="List Bullet")
        no_space(bp, before=0, after=1.2)
        bp.paragraph_format.left_indent = Cm(0.45)
        bp.paragraph_format.first_line_indent = Cm(-0.32)
        run(bp, point, size=8.8, color=SOFT)
    if not points:
        doc.paragraphs[-1].paragraph_format.space_after = Pt(gap_after)


def build(path):
    doc = Document()

    # ---- halaman & margin
    sec = doc.sections[0]
    sec.page_width = Cm(21.0)
    sec.page_height = Cm(29.7)
    sec.left_margin = Cm(1.6)
    sec.right_margin = Cm(1.6)
    sec.top_margin = Cm(1.2)
    sec.bottom_margin = Cm(1.0)

    # ---- gaya dasar
    normal = doc.styles["Normal"]
    normal.font.name = FONT
    normal.font.size = Pt(9)
    normal.font.color.rgb = SOFT
    normal.paragraph_format.space_after = Pt(0)
    normal.paragraph_format.line_spacing = 1.06

    # ---- kepala
    p = doc.add_paragraph()
    no_space(p, after=1)
    run(p, C.NAMA, size=22, bold=True, color=INK)

    p = doc.add_paragraph()
    no_space(p, after=5)
    run(p, C.TAGLINE, size=8.8, bold=True, color=ACCENT)

    p = doc.add_paragraph()
    no_space(p, after=0)
    run(p, C.KONTAK_1, size=8.2, color=MUTED)
    p = doc.add_paragraph()
    no_space(p, after=6)
    run(p, C.KONTAK_2, size=8.2, color=MUTED)
    set_bottom_border(p, ACCENT_HEX, size="12", space="4")

    # ---- ringkasan
    section(doc, "Ringkasan Profil", space_before=8)
    p = doc.add_paragraph()
    no_space(p, after=0)
    run(p, C.RINGKASAN, size=8.8, color=SOFT)

    # ---- pengalaman
    section(doc, "Pengalaman")
    for job in C.PENGALAMAN:
        entry(doc, job["judul"], job["sub"], job["waktu"], job["poin"])

    # ---- pendidikan
    section(doc, "Pendidikan")
    for edu in C.PENDIDIKAN:
        entry(doc, edu["judul"], edu["sub"], edu["waktu"], edu["poin"])

    # ---- proyek (opsional, hanya muncul kalau daftar PROYEK diisi)
    if getattr(C, "PROYEK", None):
        section(doc, "Proyek")
        for proj in C.PROYEK:
            entry(doc, proj["judul"], proj["sub"], proj["waktu"], proj["poin"])

    # ---- keterampilan
    section(doc, "Keterampilan")
    for label, value in C.KETERAMPILAN:
        p = doc.add_paragraph()
        no_space(p, after=1.5)
        run(p, label + ": ", size=8.8, bold=True, color=INK)
        run(p, value, size=8.8, color=SOFT)

    # ---- sertifikasi & penghargaan
    if C.SERTIFIKASI or C.PENGHARGAAN:
        section(doc, "Sertifikasi & Penghargaan")
        for item in list(C.SERTIFIKASI) + list(C.PENGHARGAAN):
            p = doc.add_paragraph()
            no_space(p, before=2, after=0)
            run(p, item["judul"], size=9.2, bold=True, color=INK)
            p2 = doc.add_paragraph()
            no_space(p2, after=0)
            run(p2, item["sub"], size=8.6, color=SOFT)
            p3 = doc.add_paragraph()
            no_space(p3, after=3)
            run(p3, item["waktu"], size=8.2, color=MUTED)

    doc.core_properties.title = f"CV {C.NAMA}"
    doc.core_properties.author = C.NAMA
    doc.save(path)
    return path


if __name__ == "__main__":
    out = os.path.join(os.path.dirname(HERE), "CV-ATS-Teknik-Informatika.docx")
    build(out)
    print("DOCX ditulis:", out)
