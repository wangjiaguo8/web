
"""编排流水线模块"""

from typing import List
from pydub import AudioSegment
from .models import ParagraphResult, DubbingResult
from .paragraph import Paragraph
from .engine import BaseEngine


class Pipeline:
    """配音流水线"""

    def __init__(self, engine: BaseEngine):
        self._engine = engine

    def run(self, paragraphs: List[Paragraph]) -> DubbingResult:
        results: List[ParagraphResult] = []
        current_time = 0.0

        for para in paragraphs:
            config = para.config

            if config.voice_id:
                try:
                    self._engine.set_voice(config.voice_id)
                except Exception as e:
                    raise RuntimeError(f"设置语音角色失败 '{config.voice_id}': {e}")

            try:
                audio = self._engine.synthesize(config.text, config.speed)
            except Exception as e:
                raise RuntimeError(f"合成失败 '{config.text[:20]}...': {e}")

            if config.pitch != 0:
                try:
                    audio = self._engine.shift_pitch(audio, config.pitch)
                except Exception as e:
                    raise RuntimeError(f"变调失败: {e}")

            duration = len(audio) / 1000.0

            para_result = ParagraphResult(
                text=config.text,
                audio_segment=audio,
                start_time=current_time,
                end_time=current_time + duration,
                config=config,
            )
            results.append(para_result)
            current_time += duration

        if results:
            combined = AudioSegment.silent(duration=0)
            for r in results:
                combined += r.audio_segment
        else:
            combined = AudioSegment.silent(duration=0)

        return DubbingResult(
            paragraphs=results,
            total_duration=current_time,
            audio=combined,
        )
