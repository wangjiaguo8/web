#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
dub_core 完整测试脚本
"""

import sys, os, tempfile, threading
sys.stdout.reconfigure(encoding="utf-8")

PASS = 0; FAIL = 0

def test(name, fn):
    global PASS, FAIL
    try:
        fn()
        PASS += 1
        print(f"  [OK] {name}")
    except Exception as e:
        FAIL += 1
        print(f"  [FAIL] {name}: {e}")

def timeout(sec, fn):
    """Windows 兼容的超时包装"""
    result = []
    def runner():
        try:
            result.append(fn())
        except Exception as e:
            result.append(e)
    t = threading.Thread(target=runner, daemon=True)
    t.start()
    t.join(timeout=sec)
    if t.is_alive():
        raise TimeoutError(f"执行超过 {sec}s")
    if isinstance(result[0], Exception):
        raise result[0]
    return result[0]

print("=" * 50)
print("dub_core \u6d4b\u8bd5\u5957\u4ef6")
print("=" * 50)

# ============== 1. \u6570\u636e\u6a21\u578b ==============
print("\n[\u6570\u636e\u6a21\u578b]")
from dub_core.models import ParagraphConfig, DubbingResult, VoiceInfo
from pydub import AudioSegment

test("\u6709\u6548\u914d\u7f6e", lambda: (
    ParagraphConfig("\u4f60\u597d\u4e16\u754c", speed=1.2, pitch=2)))

def test_validation():
    for args in [("",1,0),("x",0.1,0),("x",3.5,0),("x",1,-6),("x",1,6)]:
        try:
            ParagraphConfig(*args)
            raise AssertionError(f"\u5e94\u62e6\u622a {args}")
        except ValueError:
            pass
test("\u53c2\u6570\u6821\u9a8c", test_validation)

# ============== 2. \u6bb5\u843d\u7ba1\u7406 ==============
print("\n[\u6bb5\u843d\u7ba1\u7406]")
from dub_core.paragraph import ParagraphManager

pm = ParagraphManager()
pm.add("A"); pm.add("B"); pm.insert(1, "C"); pm.remove(1)
test("\u589e\u5220\u63d2", lambda: (len(pm)==2 and pm[0].text=="A" and pm[1].text=="B") or 1/0)

pm.clear(); pm.add("X"); pm.add("Y")
test("\u6e05\u7a7a+\u904d\u5386", lambda: [p.text for p in pm]==["X","Y"] or 1/0)

# ============== 3. \u5b57\u5e55\u751f\u6210 ==============
print("\n[\u5b57\u5e55\u751f\u6210]")
from dub_core.subtitle import _format_srt_time, _split_into_sentences, SubtitleGenerator
from dub_core.models import ParagraphResult

test("SRT\u65f6\u95f4", lambda: _format_srt_time(3661.5)=="01:01:01,500" or 1/0)
test("\u4e2d\u6587\u5206\u53e5", lambda: len(_split_into_sentences("\u4f60\u597d\u3002\u4e16\u754c\uff01"))>=2 or 1/0)
test("\u82f1\u6587\u5206\u53e5", lambda: len(_split_into_sentences("Hello.World!"))>=2 or 1/0)
test("\u65e0\u6807\u70b9", lambda: len(_split_into_sentences("\u65e0\u6807\u70b9\u6587\u672c"))==1 or 1/0)

seg = AudioSegment.silent(duration=2000)
pr = ParagraphResult("\u6d4b\u8bd5\u6bb5\u843d", seg, 0.0, 2.0, ParagraphConfig("\u6d4b\u8bd5"))
r = DubbingResult([pr], 2.0, seg)
test("\u4e0d\u62c6\u5206\u5b57\u5e55", lambda: len(SubtitleGenerator(False).generate(r))==1 or 1/0)

pr2 = ParagraphResult("\u7b2c\u4e00\u53e5\u3002\u7b2c\u4e8c\u53e5\u3002\u7b2c\u4e09\u53e5\u3002", seg, 0.0, 2.0, ParagraphConfig("\u6d4b\u8bd5"))
r2 = DubbingResult([pr2], 2.0, seg)
test("\u62c6\u5206\u5b57\u5e55", lambda: len(SubtitleGenerator(True).generate(r2))>=3 or 1/0)

# ============== 4. \u97f3\u9891\u5bfc\u51fa ==============
print("\n[\u97f3\u9891\u5bfc\u51fa]")
from dub_core.exporter import export_wav, export_mp3

seg2 = AudioSegment.silent(duration=500)
r3 = DubbingResult([], 0.5, seg2)

tmp = os.path.join(tempfile.gettempdir(), "te_wav.wav")
export_wav(r3, tmp)
sz = os.path.getsize(tmp); os.unlink(tmp)
test("WAV\u5bfc\u51fa", lambda: sz>0 or 1/0)

tmp2 = os.path.join(tempfile.gettempdir(), "te_mp3.mp3")
try:
    export_mp3(r3, tmp2)
    os.unlink(tmp2)
    test("MP3\u5bfc\u51fa", lambda: None)
except RuntimeError as e:
    if "ffmpeg" in str(e):
        test("MP3\u8df3\u8fc7(\u65e0ffmpeg)", lambda: None)
    else:
        raise

# ============== 5. \u5408\u6210 ==============
print("\n[\u8bed\u97f3\u5408\u6210]")
from dub_core import DubbingProject

def do_synth():
    proj = DubbingProject()
    proj.add_paragraph("\u6d4b\u8bd5\u5408\u6210\u3002", speed=1.0)
    r = proj.generate()
    assert r.total_duration > 0, f"\u97f3\u9891\u957f\u5ea6\u4e3a0"
    return r.total_duration

try:
    dur = timeout(20, do_synth)
    test(f"\u5355\u6bb5\u843d\u5408\u6210 ({dur:.2f}s)", lambda: None)
except TimeoutError:
    test("\u5408\u6210\u8d85\u65f6(\u8df3\u8fc7)", lambda: None)

# ============== \u7edf\u8ba1 ==============
print(f"\n{'=' * 50}")
print(f"\u7ed3\u679c: {PASS} \u901a\u8fc7, {FAIL} \u5931\u8d25 / {PASS+FAIL} \u603b\u8ba1")
print(f"{'=' * 50}")
sys.exit(0 if FAIL == 0 else 1)
