
"""语音合成引擎模块"""

import os
import tempfile
from typing import List
from pydub import AudioSegment
from .models import VoiceInfo


class BaseEngine:
    """TTS 引擎基类"""

    def list_voices(self) -> List[VoiceInfo]:
        raise NotImplementedError

    def synthesize(self, text: str, speed: float = 1.0) -> AudioSegment:
        raise NotImplementedError

    def shift_pitch(self, audio: AudioSegment, semitones: int) -> AudioSegment:
        raise NotImplementedError


class Pyttsx3Engine(BaseEngine):
    """基于 pyttsx3 的离线 TTS 引擎"""

    def __init__(self):
        try:
            import pyttsx3
        except ImportError:
            raise ImportError("请先安装 pyttsx3: pip install pyttsx3")
        self._engine = pyttsx3.init()
        self._pyttsx3 = pyttsx3

    def list_voices(self) -> List[VoiceInfo]:
        voices = self._engine.getProperty('voices')
        result = []
        for v in voices:
            langs = []
            if hasattr(v, 'languages') and v.languages:
                for lang in v.languages:
                    if isinstance(lang, bytes):
                        langs.append(lang.decode('utf-8', errors='ignore'))
                    else:
                        langs.append(str(lang))
            else:
                langs = ["未知"]
            result.append(VoiceInfo(id=v.id, name=v.name, languages=langs))
        return result

    def set_voice(self, voice_id: str):
        self._engine.setProperty('voice', voice_id)

    def synthesize(self, text: str, speed: float = 1.0) -> AudioSegment:
        base_rate = 200
        target_rate = int(base_rate * speed)
        target_rate = max(50, min(500, target_rate))
        self._engine.setProperty('rate', target_rate)

        fd, tmp_path = tempfile.mkstemp(suffix='.wav')
        os.close(fd)
        try:
            self._engine.save_to_file(text, tmp_path)
            self._engine.runAndWait()
            audio = AudioSegment.from_wav(tmp_path)
            return audio
        finally:
            try:
                if os.path.exists(tmp_path):
                    os.unlink(tmp_path)
            except PermissionError:
                pass

    def shift_pitch(self, audio: AudioSegment, semitones: int) -> AudioSegment:
        if semitones == 0:
            return audio
        ratio = 2.0 ** (semitones / 12.0)
        new_frame_rate = int(audio.frame_rate * ratio)

        try:
            import numpy as np
            import librosa
            samples = np.array(audio.get_array_of_samples(), dtype=np.float32)
            if audio.channels == 2:
                samples = samples.reshape((-1, 2))
                shifted_channels = []
                for ch in range(2):
                    shifted = librosa.effects.pitch_shift(
                        samples[:, ch], sr=audio.frame_rate, n_steps=semitones
                    )
                    shifted_channels.append(shifted)
                shifted = np.column_stack(shifted_channels).ravel().astype(np.int16)
            else:
                shifted = librosa.effects.pitch_shift(
                    samples, sr=audio.frame_rate, n_steps=semitones
                )
                shifted = np.int16(np.clip(shifted, -32768, 32767))
            return audio._spawn(shifted.tobytes())
        except ImportError:
            pass

        pitched = audio._spawn(
            audio.raw_data,
            overrides={'frame_rate': new_frame_rate}
        )
        pitched = pitched.set_frame_rate(audio.frame_rate)
        return pitched
