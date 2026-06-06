import re

# Fix subtitle.py
with open(r'e:\demo\MP3_1.0\dub_core\subtitle.py', 'r', encoding='utf-8') as f:
    content = f.read()

# The regex pattern with literal newline is broken
# Fix line 18 - the split pattern
content = re.sub(
    r'parts = re\.split\(r"[^"]*"',
    r"parts = re.split(r'[\u3002\uff01\uff0c\u3001\uff1b\uff1a\\n.!?,;:]'",
    content,
    count=1,
)

# Fix line 22 - the match pattern
content = re.sub(
    r'if re\.match\(r"[^"]*"',
    r"if re.match(r'[\u3002\uff01\uff0c\u3001\uff1b\uff1a\\n.!?,;:]'",
    content,
    count=1,
)

with open(r'e:\demo\MP3_1.0\dub_core\subtitle.py', 'w', encoding='utf-8') as f:
    f.write(content)
print('Fixed subtitle.py')

# Fix exporter.py - the \n was interpreted as literal newline
with open(r'e:\demo\MP3_1.0\dub_core\exporter.py', 'r', encoding='utf-8') as f:
    content = f.read()

# Replace broken string with properly escaped version
old_block = '''\t\truntimeError(
                "MP3 导出需要 ffmpeg，请先安装:
                "  winget install ffmpeg
                "  或从 https://ffmpeg.org/download.html 下载"
            ) from e'''

new_block = '''\truntimeError(
                "MP3 导出需要 ffmpeg，请先安装:\n"
                "  winget install ffmpeg\n"
                "  或从 https://ffmpeg.org/download.html 下载"
            ) from e'''

if old_block in content:
    content = content.replace(old_block, new_block)
    print('Fixed exporter.py with old_block')
else:
    # Try alternative - the file might have the triple-quote pattern differently
    # Let's just rewrite the whole function
    print('Old block not found, trying regex...')
    lines = content.split('\n')
    for i, line in enumerate(lines):
        if 'MP3 导出' in line:
            print(f'Line {i}: {repr(line)}')

with open(r'e:\demo\MP3_1.0\dub_core\exporter.py', 'w', encoding='utf-8') as f:
    f.write(content)

print('Done')
