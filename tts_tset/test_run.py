import os, sys, numpy as np
from scipy.io import wavfile
from TTS.tts.configs.xtts_config import XttsConfig
from TTS.tts.models.xtts import Xtts

BASE = os.path.dirname(os.path.abspath(__file__))
TEST = os.path.join(BASE, "test")
MODEL = os.path.join(BASE, "XTTS-v2")

with open(os.path.join(TEST, "input.txt"), "r", encoding="utf-8") as f:
    text = f.read().strip()
if not text:
    print("错误: test/input.txt 为空"); exit(1)

speaker_wav = os.path.join(TEST, "input.wav")
out_wav = os.path.join(TEST, "output.wav")
speed = float(sys.argv[1]) if len(sys.argv) > 1 else 1.0
temperature = float(sys.argv[2]) if len(sys.argv) > 2 else 0.75

print(f"文本: {text[:50]}{'...' if len(text)>50 else ''} (共{len(text)}字)")
print(f"语速: {speed} | 温度: {temperature}")

config = XttsConfig()
config.load_json(os.path.join(MODEL, "config.json"))
model = Xtts.init_from_config(config)
model.load_checkpoint(config, checkpoint_dir=MODEL, eval=True)

outputs = model.synthesize(
    text, config,
    speaker_wav=speaker_wav,
    language="zh-cn",
    speed=speed,
    temperature=temperature,
    enable_text_splitting=True,   # 长文本自动切句
    gpt_cond_len=4,
    gpt_cond_chunk_len=4,
    max_ref_len=60,
)
wav = (outputs["wav"] * 32767).clip(-32768, 32767).astype(np.int16)
wavfile.write(out_wav, 24000, wav)

dur = len(wav) / 24000
print(f"完成: {out_wav} ({dur:.1f}秒)")
