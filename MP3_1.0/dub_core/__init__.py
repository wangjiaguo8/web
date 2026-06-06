
"""
dub_core - 离线文本配音核心库

基于 pyttsx3 的离线语音合成引擎，支持多段落配音、
语速/音调调节、字幕时间轴生成和 WAV/MP3 导出。

快速开始:
    from dub_core import DubbingProject

    project = DubbingProject()
    project.add_paragraph("你好，欢迎使用配音软件。", speed=1.2)
    project.add_paragraph("这是第二段内容。", pitch=2)

    result = project.generate()
    result.export_mp3("output.mp3")
    result.export_srt("output.srt")
"""

from .models import VoiceInfo, ParagraphConfig, ParagraphResult, DubbingResult, SubtitleItem
from .engine import Pyttsx3Engine, BaseEngine
from .paragraph import Paragraph, ParagraphManager
from .pipeline import Pipeline
from .subtitle import SubtitleGenerator, export_srt
from .exporter import export_wav, export_mp3

__all__ = [
    "DubbingProject",
    "VoiceInfo", "ParagraphConfig", "ParagraphResult",
    "DubbingResult", "SubtitleItem",
    "Pyttsx3Engine", "BaseEngine",
    "Paragraph", "ParagraphManager",
    "Pipeline",
    "SubtitleGenerator", "export_srt",
    "export_wav", "export_mp3",
]


class DubbingProject:
    """配音项目 - 主要入口类"""

    def __init__(self, default_voice: str = None,
                 default_speed: float = 1.0,
                 default_pitch: int = 0):
        self._default_voice = default_voice
        self._default_speed = default_speed
        self._default_pitch = default_pitch
        self._engine = Pyttsx3Engine()
        self._paragraphs: list[Paragraph] = []

    def add_paragraph(self, text: str, voice_id: str = None,
                      speed: float = None, pitch: int = None) -> Paragraph:
        config = ParagraphConfig(
            text=text,
            voice_id=voice_id if voice_id is not None else self._default_voice,
            speed=speed if speed is not None else self._default_speed,
            pitch=pitch if pitch is not None else self._default_pitch,
        )
        para = Paragraph(config)
        self._paragraphs.append(para)
        return para

    def list_voices(self) -> list[VoiceInfo]:
        return self._engine.list_voices()

    def generate(self) -> DubbingResult:
        pipeline = Pipeline(self._engine)
        return pipeline.run(self._paragraphs)
