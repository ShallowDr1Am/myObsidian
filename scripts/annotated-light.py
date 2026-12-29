# -*- coding: utf-8 -*-
"""白底亮色批注图模板。用法：python3 annotated-light.py out.html '<h1>' '<sub>' '<kp>' code_html notes_html [width]
code_html: 若干 <div class="ln">…</div>，徽章用 <span class="b" style="background:#xxx">N</span>，行内注 <span class="ic">// …</span>
notes_html: 若干 <div class="note cN"><h3><span class="num" style="background:#xxx">N</span>标题<span class="tag">Lxx</span></h3><p>正文</p></div>
"""
import sys, html
out, h1, sub, kp, code, notes = sys.argv[1:7]
width = sys.argv[7] if len(sys.argv) > 7 else '380px'
page = f'''<!DOCTYPE html><html lang="zh-CN"><head><meta charset="UTF-8"><title>{html.escape(h1)}</title><style>
:root{{--bg:#ffffff;--panel:#ffffff;--ink:#1e2430;--muted:#6b7280;--line:#e5e7eb;--codebg:#f8fafc;--codeink:#1e2430;--codemuted:#8a94a6;--mono:ui-monospace,Menlo,Consolas,monospace}}
*{{box-sizing:border-box;margin:0;padding:0}}body{{background:var(--bg);color:var(--ink);font:14px/1.6 -apple-system,"PingFang SC",sans-serif;padding:28px}}
h1{{font-size:20px;margin-bottom:4px}}.sub{{color:var(--muted);margin-bottom:10px}}
.kp{{background:#f1f5f9;border:1px solid var(--line);border-left:4px solid #0891b2;border-radius:10px;padding:10px 14px;margin-bottom:18px;font-size:13.5px}}.kp b{{color:#0e7490}}
.wrap{{display:grid;grid-template-columns:minmax(0,1fr) {width};gap:20px;align-items:start}}
.code{{background:var(--codebg);color:var(--codeink);border:1px solid var(--line);border-radius:12px;padding:14px;font-family:var(--mono);font-size:12.5px;line-height:1.6}}
.code h4{{color:#475569;font-size:11px;margin:8px 0 4px;letter-spacing:.02em}}.code h4:first-child{{margin-top:0}}
.ln{{display:flex;align-items:flex-start}}.n{{color:#94a3b8;width:2.6em;text-align:right;margin-right:1em;flex:none}}
.t{{flex:1;min-width:0;white-space:pre-wrap;overflow-wrap:break-word;tab-size:4}}
.hl{{border-radius:4px;padding:1px 3px;margin:-1px -3px}}.b{{display:inline-flex;align-items:center;justify-content:center;width:17px;height:17px;border-radius:50%;color:#fff;font-size:11px;font-weight:700;margin-left:8px;flex:none}}
.ic{{color:var(--codemuted);font-style:italic;margin-left:10px;font-size:12px;white-space:nowrap}}
.pc .pct{{color:#8b949e;font-style:italic}}.pc{{opacity:.9}}.pc .n{{color:#b0b8c4}}
.notes{{display:flex;flex-direction:column;gap:12px}}.note{{background:var(--panel);border:1px solid var(--line);border-left:4px solid;border-radius:10px;padding:10px 14px}}
.note h3{{font-size:14px;display:flex;align-items:center;gap:8px;margin-bottom:4px}}.note p{{color:var(--muted);font-size:13px}}.note p+p{{margin-top:4px}}
.note code{{font-family:var(--mono);background:#eef1f6;border-radius:4px;padding:0 4px;color:var(--ink)}}
.num{{display:inline-flex;align-items:center;justify-content:center;width:17px;height:17px;border-radius:50%;color:#fff;font-size:11px;font-weight:700;flex:none}}
.tag{{font-size:11px;color:var(--muted);border:1px solid var(--line);border-radius:999px;padding:1px 8px;margin-left:auto;white-space:nowrap}}
</style></head><body>
<h1>{h1}</h1><div class="sub">{sub}</div><div class="kp">{kp}</div>
<div class="wrap"><div class="code">{code}</div><div class="notes">{notes}</div></div>
<script>
window.addEventListener('load',function(){{
  var code=document.querySelector('.code'),notes=document.querySelector('.notes');
  if(!code||!notes)return;
  var ns=[].slice.call(notes.children),bs=[].slice.call(code.querySelectorAll('.ln .b'));
  var cr=code.getBoundingClientRect();
  notes.style.display='block';notes.style.position='relative';
  var cursor=0;
  ns.forEach(function(n,i){{
    var ln=bs[i]?bs[i].closest('.ln'):null;
    var y=ln?(ln.getBoundingClientRect().top-cr.top):cursor;
    y=Math.max(y,cursor);
    n.style.position='absolute';n.style.left='0';n.style.right='0';n.style.top=y+'px';
    cursor=y+n.offsetHeight+12;
  }});
  notes.style.height=Math.max(code.offsetHeight,cursor)+'px';
}});
</script></body></html>'''
open(out, 'w', encoding='utf-8').write(page)
print('wrote', out, len(page))
