import sys, os, argparse, numpy as np
from scipy.io import wavfile
import torch

p = argparse.ArgumentParser(description="XTTS-v2 语音合成")
p.add_argument("text", help="要生成的文本")
p.add_argument("-l", "--lang", default="zh-cn", help="语言代码 (默认: zh-cn)")
p.add_argument("-s", "--speaker", help="参考音频路径")
p.add_argument("-o", "--out", default=r"E:\demo\tts_tset\output.wav", help="输出路径")
p.add_argument("-t", "--temperature", type=float, default=0.75, help="温度 (默认: 0.75)")
p.add_argument("--top_k", type=int, default=50, help="top-k 采样 (默认: 50)")
p.add_argument("--top_p", type=float, default=0.85, help="top-p 采样 (默认: 0.85)")
p.add_argument("--rep", type=float, default=10.0, help="重复惩罚 (默认: 10.0)")
p.add_argument("--speed", type=float, default=1.0, help="语速 (默认: 1.0)")
p.add_argument("--cond_len", type=int, default=4, help="参考音频秒数 (默认: 4)")
p.add_argument("--cond_chunk", type=int, default=4, help="切片秒数 (默认: 4)")
p.add_argument("--split", action="store_true", help="长文本自动切句")
p.add_argument("--norm", action="store_true", help="参考音频响度归一化")
args = p.parse_args()

MODEL_DIR = r"E:\demo\tts_tset\XTTS-v2"
SAMPLES = os.path.join(MODEL_DIR, "samples")

# 语言 -> 样本文件映射
SAMPLE_MAP = {
    "zh-cn": "zh-cn-sample.wav", "ja": "ja-sample.wav",
    "en": "en_sample.wav", "de": "de_sample.wav", "es": "es_sample.wav",
    "fr": "fr_sample.wav", "pt": "pt_sample.wav", "tr": "tr_sample.wav",
}

from TTS.tts.configs.xtts_config import XttsConfig
from TTS.tts.models.xtts import Xtts
config = XttsConfig()
config.load_json(os.path.join(MODEL_DIR, "config.json"))
model = Xtts.init_from_config(config)
model.load_checkpoint(config, checkpoint_dir=MODEL_DIR, eval=True)

speaker = args.speaker
if not speaker:
    fname = SAMPLE_MAP.get(args.lang)
    if fname:
        speaker = os.path.join(SAMPLES, fname)
    if not speaker or not os.path.exists(speaker):
        speaker = os.path.join(SAMPLES, "en_sample.wav")
        print(f"?? 无 {args.lang} 样本, 使用 en")

print(f"文本: {args.text}")
print(f"语言: {args.lang} | T={args.temperature} | k={args.top_k} | p={args.top_p} | speed={args.speed}")
print("推理中...")

outputs = model.synthesize(
    args.text, config, speaker_wav=speaker, language=args.lang,
    temperature=args.temperature, top_k=args.top_k, top_p=args.top_p,
    repetition_penalty=args.rep, speed=args.speed,
    gpt_cond_len=args.cond_len, gpt_cond_chunk_len=args.cond_chunk,
    enable_text_splitting=args.split, sound_norm_refs=args.norm,
)
wav_int16 = (outputs["wav"] * 32767).clip(-32768, 32767).astype(np.int16)
wavfile.write(args.out, 24000, wav_int16)
print(f"完成: {args.out} ({len(wav_int16)/24000:.1f}秒)")
