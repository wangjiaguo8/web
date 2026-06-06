"""字幕生成模块"""

import re
from typing import List
from .models import DubbingResult, SubtitleItem


def _format_srt_time(seconds: float) -> str:
    hours = int(seconds // 3600)
    minutes = int((seconds % 3600) // 60)
    secs = seconds % 60
    millis = int((secs - int(secs)) * 1000)
    return f"{hours:02d}:{minutes:02d}:{int(secs):02d},{millis:03d}"


_END_PUNCT = re.compile(r'[。！？，、；：\n.!?,;:]+')


def _split_into_sentences(text: str) -> List[str]:
    parts = _END_PUNCT.split(text)
    sentences = [p.strip() for p in parts if p.strip()]
    return sentences if sentences else [text]

class SubtitleGenerator:
    """字幕生成器"""

    def __init__(self, split_sentences: bool = True):
        self.split_sentences = split_sentences

    def generate(self, result: DubbingResult) -> List[SubtitleItem]:
        items: List[SubtitleItem] = []
        index = 1

        for para_result in result.paragraphs:
            text = para_result.text
            start = para_result.start_time
            end = para_result.end_time

            if self.split_sentences:
                sentences = _split_into_sentences(text)

                if len(sentences) > 1:
                    total_chars = sum(len(s) for s in sentences)
                    duration = end - start

                    if total_chars > 0 and duration > 0:
                        char_duration = duration / total_chars
                        sent_start = start

                        for sentence in sentences:
                            sent_duration = len(sentence) * char_duration
                            sent_end = sent_start + sent_duration
                            items.append(SubtitleItem(
                                index=index, start=sent_start, end=sent_end, text=sentence,
                            ))
                            index += 1
                            sent_start = sent_end
                    else:
                        items.append(SubtitleItem(index=index, start=start, end=end, text=text))
                        index += 1
                else:
                    items.append(SubtitleItem(index=index, start=start, end=end, text=text))
                    index += 1
            else:
                items.append(SubtitleItem(index=index, start=start, end=end, text=text))
                index += 1

        return items


def export_srt(result: DubbingResult, path: str, split_sentences: bool = True):
    generator = SubtitleGenerator(split_sentences=split_sentences)
    items = generator.generate(result)

    with open(path, 'w', encoding='utf-8') as f:
        for item in items:
            f.write(f"{item.index}" + chr(10))
            f.write(f"{_format_srt_time(item.start)} --> {_format_srt_time(item.end)}" + chr(10))
            f.write(f"{item.text}" + chr(10) + chr(10))
