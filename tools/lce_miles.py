"""Read named BCF1 sound entries and event settings from LCE's Miles v8 bank.

No audio processing: return the original embedded .binka bytes for a decoder.
"""
import re
import struct


def _uint(data, offset):
    if offset < 0 or offset + 4 > len(data):
        raise ValueError('Truncated Miles bank field')
    return struct.unpack_from('<I', data, offset)[0]


def _string(data, offset):
    if offset < 0 or offset >= len(data):
        raise ValueError('Invalid Miles string offset')
    return data[offset:data.index(0, offset)].decode('utf-8')


def sound(data, name):
    if data[:4] != b'KNAB' or _uint(data, 4) != 8:
        raise ValueError('Expected the pinned LCE Miles v8 bank')
    table, count = _uint(data, 0x30), _uint(data, 0x4c)
    for index in range(count):
        row = table + index * 8
        if _string(data, _uint(data, row)) != name:
            continue
        entry = _uint(data, row + 4)
        offset, size = _uint(data, entry + 8), _uint(data, entry + 24)
        if offset + size > len(data):
            raise ValueError('Truncated embedded BCF1 recording')
        audio = data[offset:offset + size]
        if audio[:4] != b'1FCB' or len(audio) < 24 or _uint(audio, 16) != size:
            raise ValueError('Invalid embedded BCF1 recording')
        result = dict(bank_sound_index=index, bank_entry_offset=entry, data_offset=offset,
            encoded_bytes=size, channels=audio[5], sample_rate=struct.unpack_from('<H', audio, 6)[0],
            frames=_uint(audio, 8), audio=audio)
        # The separate event table names the active playback preset.
        for event in range(_uint(data, 0x40)):
            row = _uint(data, 0x18) + event * 8
            if _string(data, _uint(data, row)) != name:
                continue
            parameters = _string(data, _uint(data, row + 4))
            bounds = re.search(r';([\d.]+);([\d.]+);([\d.]+);([\d.]+);0\.000000;3;0;$', parameters)
            if not bounds:
                raise ValueError('Unrecognized pinned event gain/pitch settings')
            result.update(event_parameters=parameters, gain_range=[float(bounds[1]), float(bounds[2])],
                pitch_factor_range=[float(bounds[3]), float(bounds[4])])
            return result
        raise ValueError('Named wave has no event preset')
    raise ValueError('No such Miles bank sound: ' + name)
