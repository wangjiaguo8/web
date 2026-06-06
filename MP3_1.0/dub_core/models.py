
"""数据模型模块 - 定义配音核心库的所有数据类型"""

from dataclasses import dataclass, field
from typing import List, Optional
from pydub import AudioSegment


@dataclass
class VoiceInfo:
    """语音角色信息"""
    id: str
    name: str
    languages: List[str] = field(default_factory=list)


@dataclass
class ParagraphConfig:
    """段落配音配置"""
    text: str
    voice_id: Optional[str] = None
    speed: float = 1.0
    pitch: int = 0

    def __post_init__(self):
        if not self.text or not self.text.strip():
            raise ValueError("文本不能为空")
        if self.speed < 0.5 or self.speed > 3.0:
            raise ValueError(f"语速必须介于 0.5~3.0 之间，当前值: {self.speed}")
        if self.pitch < -5 or self.pitch > 5:
            raise ValueError(f"音调必须介于 -5~+5 之间，当前值: {self.pitch}")


@dataclass
class ParagraphResult:
    """单段落配音结果"""
    text: str
    audio_segment: AudioSegment
    start_time: float
    end_time: float
    config: ParagraphConfig


@dataclass
class DubbingResult:
    """完整配音结果"""
    paragraphs: List[ParagraphResult]
    total_duration: float
    audio: AudioSegment

    def export_wav(self, path: str):
        from .exporter import export_wav
        export_wav(self, path)

    def export_mp3(self, path: str):
        from .exporter import export_mp3
        export_mp3(self, path)

    def export_srt(self, path: str):
        from .subtitle import export_srt
        export_srt(self, path)


@dataclass
class SubtitleItem:
    """单条字幕项"""
    index: int
    start: float
    end: float
    text: str
