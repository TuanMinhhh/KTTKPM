# -*- coding: utf-8 -*-
"""Các hàm tạo đoạn văn, bảng, hình theo đúng định dạng của báo cáo 04/12 (style Normal + định dạng trực tiếp)."""
import copy
import re
from xml.sax.saxutils import escape

from docx.oxml import parse_xml
from docx.shared import Cm
from docx.text.paragraph import Paragraph
from PIL import Image

W = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
NS = f'xmlns:w="{W}"'
TEXT_WIDTH_CM = 16.0


def _run(text, b=False, i=False, mono=False, sz=None):
    rpr = ""
    if mono:
        rpr += '<w:rFonts w:ascii="Consolas" w:eastAsia="Consolas" w:hAnsi="Consolas" w:cs="Consolas"/>'
    if b:
        rpr += "<w:b/><w:bCs/>"
    if i:
        rpr += "<w:i/><w:iCs/>"
    if sz:
        rpr += f'<w:sz w:val="{sz}"/><w:szCs w:val="{sz}"/>'
    rpr = f"<w:rPr>{rpr}</w:rPr>" if rpr else ""
    return f'<w:r>{rpr}<w:t xml:space="preserve">{escape(text)}</w:t></w:r>'


def _rich(text, sz=None, base_bold=False):
    """Chuỗi có **đậm** → danh sách run."""
    out = []
    text = text.replace("/**", "/\x01\x01")          # "/api/**" là đường dẫn, không phải ký hiệu in đậm
    for k, part in enumerate(re.split(r"\*\*", text)):
        if part:
            out.append(_run(part.replace("\x01", "*"), b=(k % 2 == 1) or base_bold, sz=sz))
    return "".join(out)


def _p(ppr, runs):
    ppr = f"<w:pPr>{ppr}</w:pPr>" if ppr else ""
    return parse_xml(f"<w:p {NS}>{ppr}{runs}</w:p>")


def chapter(text):
    return _p("<w:keepNext/><w:pageBreakBefore/><w:rPr><w:b/><w:bCs/></w:rPr>", _run(text, b=True))


def heading(text):
    return _p("<w:keepNext/><w:rPr><w:b/><w:bCs/></w:rPr>", _run(text, b=True))


def para(text):
    return _p("", _rich(text))


def bullet(text):
    return _p('<w:numPr><w:ilvl w:val="0"/><w:numId w:val="6"/></w:numPr>', _rich(text))


def cap_table(text):
    return _p('<w:keepNext/><w:spacing w:before="160" w:after="80"/><w:jc w:val="center"/>', _run(text, i=True))


def cap_fig(text):
    return _p('<w:spacing w:after="80"/><w:jc w:val="center"/>', _run(text, i=True))


def code(lines):
    ppr = ('<w:keepNext/><w:shd w:val="clear" w:color="auto" w:fill="F2F2F2"/>'
           '<w:spacing w:after="0" w:line="240" w:lineRule="auto"/><w:ind w:left="120" w:right="120"/>')
    return [_p(ppr, _run(line if line else " ", mono=True, sz=17)) for line in lines] + [para("")]


def image(doc, path, width_cm=TEXT_WIDTH_CM, max_height_cm=21.0):
    """Đoạn chứa ảnh, căn giữa, tự co để không vượt khổ trang."""
    with Image.open(path) as im:
        w, h = im.size
    width = min(width_cm, TEXT_WIDTH_CM)
    if width * h / w > max_height_cm:
        width = max_height_cm * w / h
    p_el = _p('<w:keepNext/><w:spacing w:after="60"/><w:jc w:val="center"/>', "")
    Paragraph(p_el, doc._body).add_run().add_picture(str(path), width=Cm(width))
    return p_el


def table(headers, rows, widths):
    """Bảng viền xám, hàng tiêu đề nền xanh nhạt, chữ 10pt – giống báo cáo 04/12."""
    assert len(headers) == len(widths)
    total = sum(widths)
    grid = "".join(f'<w:gridCol w:w="{w}"/>' for w in widths)
    border = 'w:val="single" w:sz="4" w:space="0" w:color="8C8C8C"'
    tblpr = (f'<w:tblPr><w:tblW w:w="{total}" w:type="dxa"/><w:tblBorders><w:top {border}/><w:left {border}/>'
             f'<w:bottom {border}/><w:right {border}/><w:insideH {border}/><w:insideV {border}/></w:tblBorders>'
             '<w:tblLayout w:type="fixed"/><w:tblCellMar><w:top w:w="40" w:type="dxa"/><w:left w:w="80" w:type="dxa"/>'
             '<w:bottom w:w="40" w:type="dxa"/><w:right w:w="80" w:type="dxa"/></w:tblCellMar>'
             '<w:tblLook w:val="04A0" w:firstRow="1" w:lastRow="0" w:firstColumn="1" w:lastColumn="0" w:noHBand="0" w:noVBand="1"/></w:tblPr>')

    def cell(text, w, header):
        shd = '<w:shd w:val="clear" w:color="auto" w:fill="D9E2F3"/>' if header else ""
        paras = "".join(
            f'<w:p><w:pPr><w:spacing w:after="0" w:line="240" w:lineRule="auto"/></w:pPr>{_rich(line, sz=20, base_bold=header)}</w:p>'
            for line in str(text).split("\n"))
        return f'<w:tc><w:tcPr><w:tcW w:w="{w}" w:type="dxa"/>{shd}<w:vAlign w:val="center"/></w:tcPr>{paras}</w:tc>'

    head = '<w:tr><w:trPr><w:cantSplit/><w:tblHeader/></w:trPr>' + "".join(cell(h, w, True) for h, w in zip(headers, widths)) + "</w:tr>"
    body = "".join('<w:tr><w:trPr><w:cantSplit/></w:trPr>' + "".join(cell(c, w, False) for c, w in zip(r, widths)) + "</w:tr>" for r in rows)
    return parse_xml(f"<w:tbl {NS}>{tblpr}<w:tblGrid>{grid}</w:tblGrid>{head}{body}</w:tbl>")


# ---------- sửa nội dung có sẵn ----------
def set_rich(p_el, text):
    """Thay toàn bộ run của một đoạn có sẵn (giữ nguyên pPr: gạch đầu dòng, căn lề...)."""
    for r in list(p_el):
        if r.tag != f"{{{W}}}pPr":
            p_el.remove(r)
    for r in parse_xml(f"<w:p {NS}>{_rich(text)}</w:p>"):
        p_el.append(r)


def set_cell(cell, text):
    p = cell.paragraphs[0]
    runs = p.runs
    if runs:
        runs[0].text = text
        for r in runs[1:]:
            r._r.getparent().remove(r._r)
    else:
        p.add_run(text)
    for extra in cell.paragraphs[1:]:
        extra._p.getparent().remove(extra._p)


def add_row_like_last(tbl, values):
    last = tbl.rows[-1]._tr
    new = copy.deepcopy(last)
    last.addnext(new)
    from docx.table import _Row
    row = _Row(new, tbl)
    for c, v in zip(row.cells, values):
        set_cell(c, v)


def insert_before(anchor, elements):
    for el in elements:
        anchor.addprevious(el)


def flatten(items):
    out = []
    for it in items:
        if isinstance(it, list):
            out.extend(flatten(it))
        else:
            out.append(it)
    return out
