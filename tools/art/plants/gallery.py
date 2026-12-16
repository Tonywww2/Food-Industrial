"""Build the offline plant review page from the same pixels that are checked or written."""
from base64 import b64encode
from html import escape
from io import BytesIO
from itertools import groupby

from PIL import Image


def label(key):
    for suffix, title in (('_leaves_flowering', '开花'), ('_leaves_fruiting', '结果'),
                          ('_sapling', '树苗'), ('_leaves', '树叶'), ('_log_top', '端面'), ('_log', '树皮')):
        if key.endswith(suffix):
            return title
    if '_stage' in key:
        return '阶段 ' + key[-1]
    return '水下'


def data_uri(image):
    buf = BytesIO()
    image.save(buf, format='PNG')
    return 'data:image/png;base64,' + b64encode(buf.getvalue()).decode('ascii')


def sprite(key, image, baseline):
    src = data_uri(image)
    filename = escape(key) + '.png'
    old = ''
    if baseline:
        path = baseline / (key + '.png')
        if path.is_file():
            with Image.open(path) as original:
                before = data_uri(original.convert('RGBA'))
            old = f'<i class="before"><img src="{before}" alt="旧版 {filename}"></i>'
        else:
            old = '<i class="before">新增</i>'
    kind = 'log' if key.endswith(('_log','_log_top')) else 'plant'
    return (f'<div class="tile {kind}">{old}<a download="{filename}" href="{src}" title="下载 {filename}">'
            f'<i><img src="{src}" alt="{filename}" width="16" height="16"></i>{label(key)}</a></div>')


def write(entries, target, baseline=None):
    options, sections = [], []
    for number, batch in groupby(entries, key=lambda entry: entry[0]):
        cards, names = [], []
        for _, row, images in batch:
            zh, name = escape(row['zh']), escape(row['id'])
            names.append(zh)
            tiles = ''.join(sprite(k, im, baseline) for k, im in images.items())
            cards.append(f'<article><h3>{zh} <code>{name}</code></h3><div class="tiles">{tiles}</div></article>')
        title = f'第 {number:02} 批'
        options.append(f'<option value="{number}">{title} · {"、".join(names)}</option>')
        sections.append(f'<section data-batch="{number}"><h2>{title}</h2><div class="cards">{"".join(cards)}</div></section>')
    target.parent.mkdir(parents=True, exist_ok=True)
    html = PAGE.replace('<!--batches-->', ''.join(options)).replace('<!--plants-->', '\n'.join(sections))
    if baseline:
        html = html.replace('<!--compare-->', '<label><input id="compare" type="checkbox" checked> 上旧下新</label>')
    target.write_text(html, encoding='utf-8')
    print(target)


PAGE = """<!doctype html>
<html lang="zh-CN">
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Food Industrial · 植物图鉴</title>
<style>
*{box-sizing:border-box}
body{--size:64px;--bg:#f2f1e8;margin:0;background:#f7f7f2;color:#1b372c;
 font:15px/1.5 system-ui,"Microsoft YaHei",sans-serif}
header{background:#163b30;color:#f7f7e9;padding:26px 5vw}
header b{font-size:12px;color:#c0e39d;letter-spacing:.2em}
h1{font-size:30px;margin:4px 0}p{margin:0;font-size:14px;color:#dce8d9}
nav{position:sticky;top:0;z-index:1;border-bottom:1px solid #d6dfd4;background:#f7f7f2f7;
 padding:12px 5vw;display:flex;flex-wrap:wrap;gap:8px;align-items:center}
input,select{border:1px solid #c9d5c8;border-radius:7px;font:inherit;max-width:100%;
 padding:7px;background:white;color:inherit}
#batch{width:14em}#query{width:15em}output{margin-left:auto;font-weight:bold;font-size:14px}
section{margin:24px 5vw 34px}h2{font-size:16px;letter-spacing:.06em;display:flex;align-items:center;gap:12px}
h2:after{content:"";height:1px;background:#d6dfd4;flex:1}
.cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,calc(5 * var(--size) + 110px)),1fr));gap:12px}
article{border:1px solid #dee3d9;border-radius:12px;background:white;padding:16px}
h3{margin:0 0 14px;font-size:17px}code{font-size:13px;font-weight:400;color:#597165;margin-left:6px;overflow-wrap:anywhere}
.tiles{display:flex;gap:6px;flex-wrap:wrap}.tile{min-width:44px}
.before{min-height:calc(var(--size) + 8px);font-size:12px;color:#718778}
body.single .before,body.logs .plant{display:none}
label{cursor:pointer;font-size:14px;white-space:nowrap}input[type=checkbox]{accent-color:#296749}
a{text-decoration:none;font-size:12px;color:#4a6458;text-align:center;min-width:44px}
i{display:grid;place-items:center;background:var(--bg);border-radius:6px;padding:4px;margin-bottom:6px}
a:hover i,a:focus i{outline:2px solid #458653}img{image-rendering:pixelated;width:var(--size);height:var(--size)}
[hidden]{display:none}
@media(max-width:680px){nav{position:static}#batch,#query{width:100%}output{width:100%}}
</style>
<header><b>FOOD INDUSTRIAL</b><h1>植物图鉴</h1><p>16 × 16 像素　·　按阶段或方块表面排列　·　点击新版贴图下载原始尺寸 PNG</p></header>
<nav>
<select id="batch" aria-label="选择批次"><option value="">全部批次</option><!--batches--></select>
<input id="query" type="search" placeholder="搜索中文名或物种 ID" aria-label="搜索中文名或物种 ID">
<select id="scale" aria-label="像素倍率"><option value="1">原尺寸</option><option value="2">2 倍</option>
<option value="4" selected>4 倍</option><option value="6">6 倍</option><option value="8">8 倍</option></select>
<select id="tone" aria-label="预览背景"><option value="#f2f1e8">浅底</option><option value="#858787">灰底</option>
<option value="#202929">深底</option></select>
<!--compare-->
<label><input id="logs" type="checkbox"> 只看原木</label>
<output aria-live="polite"></output>
</nav>
<main><!--plants--></main>
<script>
const byId = id => document.getElementById(id);
function refresh() {
  const q = byId('query').value.trim().toLowerCase(), batch = byId('batch').value;
  const logs = byId('logs').checked;
  document.body.classList.toggle('single', !byId('compare')?.checked);
  document.body.classList.toggle('logs', logs);
  let count = 0, total = 0;
  for (const section of document.querySelectorAll('section')) {
    const before = count;
    for (const card of section.querySelectorAll('article')) {
      const tiles = card.querySelectorAll(logs ? '.log' : '.tile').length;
      card.hidden = !tiles || (batch && section.dataset.batch !== batch) ||
                    !card.querySelector('h3').textContent.toLowerCase().includes(q);
      if (!card.hidden) {
        count++;
        total += tiles;
      }
    }
    section.hidden = before === count;
  }
  document.querySelector('output').textContent = count ? count + ' 种 · ' + total + ' 张' : '当前批次没有匹配的植物';
  document.body.style.setProperty('--size', 16 * Number(byId('scale').value) + 'px');
  document.body.style.setProperty('--bg', byId('tone').value);
}
document.querySelector('nav').addEventListener('input', refresh);
refresh();
</script>
</html>
"""
