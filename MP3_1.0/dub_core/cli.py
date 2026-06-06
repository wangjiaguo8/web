import sys
import os

def main():
    import click

    @click.command(
        help='\u6587\u672c\u914d\u97f3\u5de5\u5177 - \u5c06\u6587\u672c\u6587\u4ef6\u5408\u6210\u4e3a\u8bed\u97f3',
    )
    @click.argument('input_file', required=False, type=click.Path(exists=True))
    @click.option('-o', '--output', default='output.mp3', help='\u8f93\u51fa\u97f3\u9891\u6587\u4ef6\u8def\u5f84')
    @click.option('--format', 'output_format', type=click.Choice(['wav', 'mp3']), default='mp3')
    @click.option('--speed', default=1.0, type=float, help='\u8bed\u901f (0.5~3.0)')
    @click.option('--pitch', default=0, type=int, help='\u97f3\u8c03 (-5~+5 \u534a\u97f3)')
    @click.option('--voice', default=None, help='\u8bed\u97f3\u89d2\u8272 ID')
    @click.option('--srt', default=None, help='\u5b57\u5e55 SRT \u6587\u4ef6\u8f93\u51fa\u8def\u5f84')
    @click.option('--list-voices', is_flag=True, help='\u5217\u51fa\u6240\u6709\u53ef\u7528\u8bed\u97f3\u89d2\u8272')
    def cli(input_file, output, output_format, speed, pitch, voice, srt, list_voices):
        from dub_core import DubbingProject
        project = DubbingProject(default_speed=speed, default_pitch=pitch, default_voice=voice)
        if list_voices:
            for v in project.list_voices():
                click.echo(f'{v.id} - {v.name}')
            return
        with open(input_file, 'r', encoding='utf-8') as f:
            text = f.read()
        for p in [x.strip() for x in text.split('\n\n') if x.strip()]:
            project.add_paragraph(p)
        result = project.generate()
        (result.export_wav if output_format == 'wav' else result.export_mp3)(output)
        click.echo(f'\u2713 \u914d\u97f3\u5df2\u751f\u6210: {output}')
        if srt:
            result.export_srt(srt)
            click.echo(f'\u2713 \u5b57\u5e55\u5df2\u751f\u6210: {srt}')
    cli()

if __name__ == '__main__':
    main()
