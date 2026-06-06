"""音频导出模块"""

import wave
from .models import DubbingResult


def export_wav(result: DubbingResult, path: str):
    """导出为 WAV 格式（无需 ffmpeg）"""
    audio = result.audio
    with wave.open(path, "wb") as f:
        f.setnchannels(audio.channels)
        f.setsampwidth(audio.sample_width)
        f.setframerate(audio.frame_rate)
        f.writeframes(audio.raw_data)


def export_mp3(result: DubbingResult, path: str):
    """导出为 MP3 格式（需要系统中安装 ffmpeg）"""
    try:
        result.audio.export(path, format="mp3")
    except Exception as e:
        error_msg = str(e).lower()
        if "ffmpeg" in error_msg or "exited with non-zero" in error_msg or "winerror 2" in error_msg:
            raise RuntimeError(
                "MP3 导出需要 ffmpeg，请先安装:\n"
                "  winget install ffmpeg\n"
                "  或从 https://ffmpeg.org/download.html 下载"
            ) from e
        raise
