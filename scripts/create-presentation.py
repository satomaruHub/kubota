#!/usr/bin/env python3
"""
Generate hackathon presentation (.pptx).
Uses python-pptx if available; otherwise uses stdlib-only OOXML generation.
Run: pip install python-pptx && python scripts/create-presentation.py
  or: python scripts/create-presentation.py  (stdlib fallback)
Output: docs/hackathon-presentation.pptx
"""
from pathlib import Path
import struct
import zlib


# --- Slide content (title, bullets, title_only) for each slide ---
SLIDES = [
    ("学習記録 × ギルド", ["一人じゃ続かない勉強を、仲間と続ける"], True),
    ("1. 成果物の概要", [
        "ターゲット: 継続学習したいが一人では続かない人（資格・語学・プログラミング等）",
        "課題: 記録だけだと飽きる・孤独で続かない",
        "解決策: 少人数ギルドでランキング・掲示板・「本日完了」の焚き火で仲間と可視化・励まし合う",
    ], False),
    ("2. デモ実施", [
        "ストーリー: ユーザーが学習を記録 → レベル/ストリーク確認 → ギルドで仲間の本日完了・掲示板・ランキングを見る",
        "ハッピーパス: 学習記録登録 → レベル/EXP表示 → 焚き火（本日完了メンバー）→ ギルド検索・参加 → 歴代/今月ランキング",
        "バックアップ: デモ動画を用意推奨",
    ], False),
    ("主な機能", [
        "学習記録（分＝EXP）・レベル・連続学習日数（ストリーク）",
        "月別学習グラフ（過去3ヶ月）",
        "ギルド作成・参加・脱退（最大5人）・掲示板",
        "焚き火: 本日学習を記録したメンバーのアイコン表示",
        "ギルドランキング（歴代・今月）・世界ランキング表示",
        "アイコン登録・変更",
    ], False),
    ("3. テスト観点", [
        "正常系: コントローラの画面遷移・バリデーション、サービスの境界値",
        "例外系（一点突破）: ギルド定員オーバー時 → GuildFullException でエラー表示をテスト",
        "ユーザービリティ: 操作性を考慮した画面・メッセージの確認",
    ], False),
    ("4. AI活用方法（開発工程）", [
        "アプリ内ではAIは未使用",
        "開発で活用: 設計・コードのたたき台生成、テストケース考案、リファクタリング提案、デバッグ補助",
        "仕様を渡してコード/テスト案を生成 → 人間がレビューして取り込み",
    ], False),
    ("5. 反省点・苦労した点", [
        "技術: ギルド定員・オーナー交代・学習記録のタイムゾーンでハマり → 専用例外・トランザクションで対応",
        "チーム: スコープ調整・時間配分の見直しで「まず動くもの」に絞った",
        "ポジティブな締め: トランザクション設計・例外設計の知見が深まった",
    ], False),
    ("6. 今後の展望", [
        "追加したい機能: 通知・目標設定・ギルド招待リンク・モバイル対応",
        "マネタイズ・社会実装: 教育機関・社内研修向け、有料ギルド機能（人数枠拡張等）",
        "ビジョン: 「学習習慣が当たり前になる世界」",
    ], False),
    ("ありがとうございました", [], True),
]


def _slide_xml_simple(slide_idx, title, bullets, title_only=False):
    """Produce minimal valid slide XML with title and optional body text."""
    s = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>\n'
    s += '<p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">\n'
    s += '  <p:cSld><p:spTree>\n'
    s += '    <p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/></p:nvGrpSpPr><p:grpSpPr/>\n'
    # Title
    s += '    <p:sp><p:nvSpPr><p:cNvPr id="' + str(slide_idx * 2 + 2) + '" name="Title 1"/><p:cNvSpPr txBox="1"/></p:nvSpPr><p:spPr/><p:txBody><a:p><a:r><a:rPr sz="3200" b="1"/><a:t>' + _escape(title or "") + '</a:t></a:r></a:p>\n'
    if not title_only and bullets:
        for b in bullets:
            s += '    <a:p><a:r><a:rPr sz="1800"/><a:t>' + _escape(b) + '</a:t></a:r></a:p>\n'
    s += '    </p:txBody></p:sp>\n'
    s += '  </p:spTree></p:cSld><p:clrMapOvr/></p:sld>\n'
    return s


def _escape(t):
    return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;")


def _write_zip(out_path, files):
    """Write a ZIP file (files: list of (arcname, utf8_content_bytes)) without zipfile module."""
    LOCAL_HEADER = 0x04034B50
    CENTRAL_HEADER = 0x02014B50
    END_RECORD = 0x06054B50
    DEFLATE = 8
    offsets = []
    with open(out_path, "wb") as f:
        for arcname, data in files:
            if isinstance(data, str):
                data = data.encode("utf-8")
            offsets.append(f.tell())
            crc = zlib.crc32(data) & 0xFFFFFFFF
            c = zlib.compressobj(9, zlib.DEFLATED, -zlib.MAX_WBITS)
            compressed = c.compress(data) + c.flush()
            name_bytes = arcname.encode("utf-8")
            f.write(struct.pack("<IHHHHHIIIHH", LOCAL_HEADER, 20, 0, DEFLATE, 0, 0, crc, len(compressed), len(data), len(name_bytes), 0))
            f.write(name_bytes)
            f.write(compressed)
        central_start = f.tell()
        for i, (arcname, data) in enumerate(files):
            if isinstance(data, str):
                data = data.encode("utf-8")
            crc = zlib.crc32(data) & 0xFFFFFFFF
            c = zlib.compressobj(9, zlib.DEFLATED, -zlib.MAX_WBITS)
            compressed = c.compress(data) + c.flush()
            name_bytes = arcname.encode("utf-8")
            # Central directory file header: 46 bytes (ZIP spec)
            f.write(struct.pack("<I6H3I5H2I", CENTRAL_HEADER, 20, 20, 0, DEFLATE, 0, 0, crc, len(compressed), len(data), len(name_bytes), 0, 0, 0, 0, 0, offsets[i]))
            f.write(name_bytes)
        central_size = f.tell() - central_start
        f.write(struct.pack("<IHHHHIIH", END_RECORD, 0, 0, len(files), len(files), central_size, central_start, 0))


def build_pptx_stdio(out_path):
    """Build .pptx using only stdlib (zip + XML strings)."""
    out_dir = Path(out_path).parent
    out_dir.mkdir(parents=True, exist_ok=True)

    content_types = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>
  <Override PartName="/ppt/slideMasters/slideMaster1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml"/>
  <Override PartName="/ppt/slideLayouts/slideLayout1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml"/>
  <Override PartName="/ppt/theme/theme1.xml" ContentType="application/vnd.openxmlformats-officedocument.theme+xml"/>
  <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>
  <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.extended-properties+xml"/>
'''
    for i in range(1, len(SLIDES) + 1):
        content_types += '  <Override PartName="/ppt/slides/slide' + str(i) + '.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>\n'

    rels = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
</Relationships>
'''

    pres_rels = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="slideMasters/slideMaster1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="theme/theme1.xml"/>
'''
    for i in range(1, len(SLIDES) + 1):
        pres_rels += '  <Relationship Id="rId' + str(i + 2) + '" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide' + str(i) + '.xml"/>\n'

    sld_ids = "".join(
        '    <p:sldId id="' + str(256 + i) + '" r:id="rId' + str(i + 2) + '"/>\n'
        for i in range(1, len(SLIDES) + 1)
    )
    presentation = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:presentation xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:sldMasterIdLst><p:sldMasterId id="1" r:id="rId1"/></p:sldMasterIdLst>
  <p:sldIdLst>
''' + sld_ids + '''  </p:sldIdLst>
  <p:sldSz cx="9144000" cy="6858000"/>
  <p:notesSz cx="6858000" cy="9144000"/>
</p:presentation>
'''

    theme1 = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="Office Theme">
  <a:themeElements><a:clrScheme name="Office"><a:dk1><a:sysClr val="windowText" lastClr="000000"/></a:dk1><a:lt1><a:sysClr val="window" lastClr="FFFFFF"/></a:lt1></a:clrScheme></a:themeElements>
</a:theme>
'''

    slide_master = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldMaster xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:bg><p:bgPr><a:solidFill><a:srgbClr val="FFFFFF"/></a:solidFill></p:bgPr></p:bg></p:cSld>
  <p:clrMap bg1="lt1" tx1="dk1" bg2="lt2" tx2="dk2"/>
  <p:sldLayoutIdLst><p:sldLayoutId id="1" r:id="rId1"/></p:sldLayoutIdLst>
</p:sldMaster>
'''

    slide_layout = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:spTree/><p:extLst/></p:cSld>
  <p:clrMapOvr/>
</p:sldLayout>
'''

    master_rels = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="../theme/theme1.xml"/>
</Relationships>
'''

    core = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties" xmlns:dc="http://purl.org/dc/elements/1.1/" xmlns:dcterms="http://purl.org/dc/terms/">
  <dc:title>ハッカソン発表</dc:title>
  <dc:creator>Hackathon</dc:creator>
  <cp:revision>1</cp:revision>
</cp:coreProperties>
'''

    app = '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties">
  <Application>Python</Application>
  <Slides>''' + str(len(SLIDES)) + '''</Slides>
</Properties>
'''

    files = [
        ("[Content_Types].xml", content_types),
        ("_rels/.rels", rels),
        ("docProps/core.xml", core),
        ("docProps/app.xml", app),
        ("ppt/presentation.xml", presentation),
        ("ppt/_rels/presentation.xml.rels", pres_rels),
        ("ppt/theme/theme1.xml", theme1),
        ("ppt/theme/_rels/theme1.xml.rels", '<?xml version="1.0"?>\n<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"/>'),
        ("ppt/slideMasters/slideMaster1.xml", slide_master),
        ("ppt/slideMasters/_rels/slideMaster1.xml.rels", master_rels),
        ("ppt/slideLayouts/slideLayout1.xml", slide_layout),
        ("ppt/slideLayouts/_rels/slideLayout1.xml.rels", '<?xml version="1.0"?>\n<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="../slideMasters/slideMaster1.xml"/><Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="../theme/theme1.xml"/></Relationships>'),
    ]
    for i, (title, bullets, title_only) in enumerate(SLIDES):
        slide_xml = _slide_xml_simple(i + 1, title, bullets, title_only=title_only)
        files.append(("ppt/slides/slide" + str(i + 1) + ".xml", slide_xml))
        files.append(("ppt/slides/_rels/slide" + str(i + 1) + ".xml.rels", '<?xml version="1.0"?>\n<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/></Relationships>'))
    _write_zip(out_path, files)


def main():
    out_dir = Path(__file__).resolve().parent.parent / "docs"
    out_dir.mkdir(parents=True, exist_ok=True)
    out_path = out_dir / "hackathon-presentation.pptx"

    try:
        from pptx import Presentation
        from pptx.util import Inches, Pt
        from pptx.enum.text import PP_ALIGN

        prs = Presentation()
        prs.slide_width = Inches(10)
        prs.slide_height = Inches(7.5)

        def add_bullets(slide, title_text, bullets, title_pt=24, body_pt=16):
            title = slide.shapes.title
            title.text = title_text
            title.text_frame.paragraphs[0].font.size = Pt(title_pt)
            body = slide.placeholders[1].text_frame
            body.clear()
            for b in bullets:
                p = body.add_paragraph()
                p.text = b
                p.level = 0
                p.font.size = Pt(body_pt)

        # Slide 1
        slide1 = prs.slides.add_slide(prs.slide_layouts[6])
        tx = slide1.shapes.add_textbox(Inches(0.5), Inches(2.5), Inches(9), Inches(1.2))
        p = tx.text_frame.paragraphs[0]
        p.text = "学習記録 × ギルド"
        p.font.size = Pt(36)
        p.font.bold = True
        p.alignment = PP_ALIGN.CENTER
        tx2 = slide1.shapes.add_textbox(Inches(0.5), Inches(3.8), Inches(9), Inches(1))
        p2 = tx2.text_frame.paragraphs[0]
        p2.text = "一人じゃ続かない勉強を、仲間と続ける"
        p2.font.size = Pt(20)
        p2.alignment = PP_ALIGN.CENTER

        for title, bullets, title_only in SLIDES[1:]:
            if title_only:
                slide = prs.slides.add_slide(prs.slide_layouts[6])
                tx = slide.shapes.add_textbox(Inches(1), Inches(3), Inches(8), Inches(1.2))
                tx.text_frame.paragraphs[0].text = title
                tx.text_frame.paragraphs[0].font.size = Pt(32)
                tx.text_frame.paragraphs[0].alignment = PP_ALIGN.CENTER
            else:
                slide = prs.slides.add_slide(prs.slide_layouts[1])
                add_bullets(slide, title, bullets)

        prs.save(str(out_path))
    except ImportError:
        build_pptx_stdio(out_path)

    print(f"Saved: {out_path}")


if __name__ == "__main__":
    main()
