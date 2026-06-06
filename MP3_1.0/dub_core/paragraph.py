
"""段落管理模块"""

from typing import List, Optional, Iterator
from .models import ParagraphConfig


class Paragraph:
    """配音段落"""

    def __init__(self, config: ParagraphConfig):
        self.config = config

    @property
    def text(self) -> str:
        return self.config.text

    @text.setter
    def text(self, value: str):
        self.config.text = value

    def __repr__(self) -> str:
        preview = self.config.text[:30] + "..." if len(self.config.text) > 30 else self.config.text
        return f"Paragraph(text='{preview}', speed={self.config.speed}, pitch={self.config.pitch})"


class ParagraphManager:
    """段落管理器"""

    def __init__(self):
        self._paragraphs: List[Paragraph] = []

    def add(self, text: str, voice_id: Optional[str] = None,
            speed: float = 1.0, pitch: int = 0) -> Paragraph:
        config = ParagraphConfig(text=text, voice_id=voice_id, speed=speed, pitch=pitch)
        para = Paragraph(config)
        self._paragraphs.append(para)
        return para

    def insert(self, index: int, text: str, voice_id: Optional[str] = None,
               speed: float = 1.0, pitch: int = 0) -> Paragraph:
        config = ParagraphConfig(text=text, voice_id=voice_id, speed=speed, pitch=pitch)
        para = Paragraph(config)
        self._paragraphs.insert(index, para)
        return para

    def remove(self, index: int):
        if 0 <= index < len(self._paragraphs):
            del self._paragraphs[index]
        else:
            raise IndexError(f"段落索引越界: {index}")

    def clear(self):
        self._paragraphs.clear()

    def __getitem__(self, index: int) -> Paragraph:
        return self._paragraphs[index]

    def __len__(self) -> int:
        return len(self._paragraphs)

    def __iter__(self) -> Iterator[Paragraph]:
        return iter(self._paragraphs)

    @property
    def paragraphs(self) -> List[Paragraph]:
        return list(self._paragraphs)
