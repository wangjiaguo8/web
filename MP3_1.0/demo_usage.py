"""
dub_core 使用示例
演示：多段落配音 + 语速/音调调节 + 语音角色选择 + 字幕导出
"""

from dub_core import DubbingProject

# 1. 创建配音项目
print("=" * 50)
print("dub_core 配音示例")
print("=" * 50)

# 2. 查看可用语音
proj = DubbingProject()
voices = proj.list_voices()
print(f"\n可用语音角色 ({len(voices)} 个):")
for v in voices:
    print(f"  {v.name}")

# 3. 添加段落
print("\n添加段落...")
proj.add_paragraph(
    "你好，欢迎使用配音软件。这是一个多段落配音的演示。",
    speed=1.0,
)
proj.add_paragraph(
    "第二段语速稍快，适合表达积极的情绪。",
    speed=1.4,
    pitch=1,
)
proj.add_paragraph(
    "第三段语速较慢，音调偏低，适合深沉的旁白。",
    speed=0.8,
    pitch=-2,
)
print(f"  共 {len(proj._paragraphs)} 个段落")

# 4. 合成配音
print("\n正在合成语音...")
result = proj.generate()
print(f"  合成完成！总时长: {result.total_duration:.2f} 秒")
print(f"  段落数: {len(result.paragraphs)}")

# 5. 导出 WAV
wav_path = "e:/demo/MP3_1.0/demo_output.wav"
result.export_wav(wav_path)
import os
wav_size = os.path.getsize(wav_path)
print(f"\n导出 WAV: {wav_path} ({wav_size/1024:.1f} KB)")

# 6. 导出 SRT 字幕
srt_path = "e:/demo/MP3_1.0/demo_output.srt"
result.export_srt(srt_path)
with open(srt_path, encoding="utf-8") as f:
    srt_content = f.read()
print(f"导出 SRT: {srt_path}")
print(f"\n字幕内容:")
print("-" * 40)
print(srt_content.rstrip())
print("-" * 40)

# 7. 尝试导出 MP3
try:
    mp3_path = "e:/demo/MP3_1.0/demo_output.mp3"
    result.export_mp3(mp3_path)
    mp3_size = os.path.getsize(mp3_path)
    print(f"导出 MP3: {mp3_path} ({mp3_size/1024:.1f} KB)")
except RuntimeError as e:
    print(f"\nMP3 导出跳过: {e}")

print(f"\n{'=' * 50}")
print("示例运行完毕！")
print(f"{'=' * 50}")
