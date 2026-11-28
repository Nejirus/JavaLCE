"""Import the six original LCE UI cues; requires vgmstream-cli for the XMA/Bink banks.

Usage: python3 tools/import_lce_audio.py /path/to/MinecraftLCE-7thGen /path/to/vgmstream-cli
Original WAVs are copied where available. Focus comes from the active PS4 Miles
Minecraft/UI/focus event; Back/Scroll come from MenuSounds.xwb with XAP rates/lengths. No PCM samples are
resynthesized, normalized, or encoded to another lossy format.
"""
from pathlib import Path
import hashlib, json, shutil, subprocess, sys, tempfile, wave
from lce_miles import sound as miles_sound

project = Path(__file__).resolve().parents[1]
source, decoder = Path(sys.argv[1]), Path(sys.argv[2])
folder = 'Minecraft.Client/Common/Media/Sound/'
bank = folder + 'Xbox/MenuSounds.xwb'
target = project / 'src/main/resources/assets/legacyconsole/sounds/ui'
sha = lambda b: hashlib.sha256(b).hexdigest()
cues = [('press', 'wood click', 1, 44100, 6934, -1670, 0),
        ('focus', 'Minecraft/UI/focus', 369, 44100, 11822, 0, 0),
        ('craft', 'pop', 3, 44100, 7670, -1200, 0),
        ('fail', 'btn_Back', 2, 48000, 11842, -1200, 0),
        ('back', 'Back3', 5, 44100, 10818, -1200, 0),
        ('scroll', 'Scroll3', 6, 44100, 1457, -1200, 0)]
assets = []
for p in target.glob('*.ogg'): p.unlink()
for event, name, index, rate, frames, gain, pitch in cues:
    original = folder + name + '.wav'
    destination = target / (event + '.ogg')
    decoded = not (source / original).exists()
    extra = {}
    if event == 'focus':
        original = 'Minecraft.Client/PS4_GAME/Sound/Minecraft.msscmp'
        entry = miles_sound((source / original).read_bytes(), name)
        encoded = entry.pop('audio')
        assert (entry['frames'], entry['sample_rate'], entry['channels']) == (frames, rate, 1)
        assert entry['gain_range'] == [1,1] and entry['pitch_factor_range'] == [.943874,1.059463]
        with tempfile.TemporaryDirectory() as d:
            binka, wav = Path(d)/'focus.binka', Path(d)/'decoded.wav'
            binka.write_bytes(encoded)
            subprocess.run([str(decoder), '-i', '-o', str(wav), str(binka)], check=True, stdout=subprocess.DEVNULL)
            shutil.copyfile(wav, destination)
        extra = {k:v for k,v in entry.items() if k not in ('frames','sample_rate','channels')}
        extra['encoded_sha256'] = sha(encoded)
    elif not decoded:
        shutil.copyfile(source / original, destination)
    else:
        original = bank
        with tempfile.TemporaryDirectory() as d:
            wav = Path(d) / 'decoded.wav'
            subprocess.run([str(decoder), '-i', '-s', str(index), '-o', str(wav), str(source / bank)], check=True, stdout=subprocess.DEVNULL)
            with wave.open(str(wav)) as w:
                channels, bits = w.getnchannels(), w.getsampwidth()
                pcm = w.readframes(frames)
            assert len(pcm) == frames * channels * bits
            with wave.open(str(destination), 'wb') as w:
                w.setparams((channels, bits, rate, frames, 'NONE', 'not compressed'))
                w.writeframes(pcm)
    with wave.open(str(destination)) as w:
        assert w.getframerate() == rate and w.getnframes() == frames
        channels, pcm = w.getnchannels(), w.readframes(frames)
    assets.append(dict(source=original, destination=destination.relative_to(project).as_posix(),
        sha256=sha(destination.read_bytes()), source_sha256=sha((source / original).read_bytes()),
        kind='decoded_binka' if event == 'focus' else 'decoded_xma' if decoded else 'copied_wav', subsong=index, wave=name,
        sample_rate=rate, channels=channels, frames=frames, pcm_sha256=sha(pcm),
        cue_volume_hundredths_db=gain, cue_pitch_cents=pitch,
        pitch_variation_cents=[-100,100] if event == 'focus' else [0,0], **extra))
    if event == 'focus': assets[-1].pop('subsong')
manifest=dict(repository='https://github.com/chrisGrando/MinecraftLCE-7thGen',
    revision='acff48c2c7e18406fd6000b56945746ca9a6eb69', assets=assets,
    sources=[dict(path=p,sha256=sha((source/p).read_bytes())) for p in
        [folder+'MenuSounds.xap',folder+'Xbox/MenuSounds.xwb',folder+'Xbox/MenuSounds.xsb',
         'Minecraft.Client/PS4_GAME/Sound/Minecraft.msscmp',
         'Minecraft.Client/Common/Audio/SoundEngine.cpp', 'Minecraft.Client/Common/Audio/SoundNames.cpp',
         'Minecraft.Client/Common/UI/UIScene.cpp', 'Minecraft.Client/Orbis/Miles/include/mss.h']],
    decoder='vgmstream r2168 (XMA2 and Bink Audio to PCM16)',
    adaptations=['PCM WAV data retains .ogg resource names because Minecraft 1.11.2 appends .ogg; UiSoundCodec detects RIFF and reads PCM directly.',
        'For bank-only waves, original XAP sample rates replace the packed XMA header rates, and encoder padding is trimmed to XAP source frame counts.',
        'Focus is extracted by event name from the active PS4 Miles bank, with its original BCF1 sample count and native 0.943874..1.059463 pitch range. No resampling, trimming or extra gain/pitch processing is applied to this recording.',
        'Playback averages stereo inputs to mono, then duplicates the mono signal into two output channels to prevent OpenAL positional panning.',
        'Focus playback applies a 32-source-sample stop ramp to reach zero smoothly, adapting Miles DEFAULT_DLRS=32 and SAMPLE.fade_to_stop. Only the final 32 playback frames are affected; the decoded asset, attack/body, rate, length, gain and pitch remain unchanged. This Java adaptation is not a port of the complete closed Miles mixer.'])
(project/'LCE-AUDIO.json').write_text(json.dumps(manifest,indent=2)+'\n')
events = {'ui.'+name: {'sounds': ['legacyconsole:ui/'+wave]} for name,wave in
    [('focus','focus'),('confirm','press'),('back','back'),('tab','scroll'),
     ('craft','craft'),('fail','fail'),('open','press')]}
tracks = ([f'calm{i}' for i in range(1,4)] + [f'hal{i}' for i in range(1,5)]
    + [f'nuance{i}' for i in range(1,3)] + [f'creative{i}' for i in range(1,7)]
    + [f'menu{i}' for i in range(1,5)] + [f'piano{i}' for i in range(1,4)]
    + [f'nether{i}' for i in range(1,5)] + ['the_end_dragon_alive'])
for track in tracks:
    path = ('music/game/creative/' if track.startswith('creative') else
        'music/menu/' if track.startswith('menu') else
        'music/game/nether/' if track.startswith('nether') else 'music/game/') + track
    if track == 'the_end_dragon_alive': path = 'music/game/end/boss'
    events['music.'+track] = {'sounds': [{'name':'minecraft:'+path, 'stream':True}]}
(project/'src/main/resources/assets/legacyconsole/sounds.json').write_text(json.dumps(events,indent=2)+'\n')
# Retire the Legacy4J recordings from the live asset manifest as well as the JAR.
path=project/'REFERENCE-ASSETS.json'; previous=json.loads(path.read_text())
retired=[f for f in previous['files'] if '/sounds/' in f['destination']]
if retired: previous['retired_sound_files']=retired
previous['files']=[f for f in previous['files'] if '/sounds/' not in f['destination']]
path.write_text(json.dumps(previous,indent=2)+'\n')
print('Imported six LCE cues; removed all seven Legacy4J UI recordings.')
