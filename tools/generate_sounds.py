#!/usr/bin/env python3
"""Generates the procedural sound effects used by CatTennis."""
import math
import os
import random
import struct
import wave

SR = 44100
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "app", "src", "main", "res", "raw")


def write_wav(name, samples):
    peak = max(1e-6, max(abs(s) for s in samples))
    scale = 0.88 / peak
    path = os.path.join(OUT, f"{name}.wav")
    with wave.open(path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        frames = b"".join(
            struct.pack("<h", int(max(-1.0, min(1.0, s * scale)) * 32767))
            for s in samples
        )
        w.writeframes(frames)
    print("generated", os.path.relpath(path, ROOT), f"{len(samples) / SR:.2f}s")


def tone(freq_start, freq_end, dur, decay=6.0, attack=0.002, harmonics=((1, 1.0),)):
    n = int(SR * dur)
    out = []
    phase = 0.0
    for i in range(n):
        t = i / SR
        k = t / dur
        f = freq_start + (freq_end - freq_start) * k
        phase += 2 * math.pi * f / SR
        env = min(1.0, t / attack) * math.exp(-decay * t)
        s = sum(amp * math.sin(phase * h) for h, amp in harmonics)
        out.append(s * env)
    return out


def mix(*tracks):
    n = max(len(t) for t in tracks)
    return [sum(t[i] if i < len(t) else 0.0 for t in tracks) for i in range(n)]


def silence(dur):
    return [0.0] * int(SR * dur)


def click():
    return tone(1000, 1500, 0.055, decay=55)


def racket_hit():
    rng = random.Random(7)
    n = int(SR * 0.16)
    body = tone(190, 140, 0.16, decay=26, harmonics=((1, 1.0), (2, 0.45), (3, 0.2)))
    noise = []
    for i in range(n):
        t = i / SR
        noise.append(rng.uniform(-1, 1) * math.exp(-95 * t))
    return mix(body, [x * 0.8 for x in noise])


def bounce():
    return tone(135, 90, 0.1, decay=42, harmonics=((1, 1.0), (2, 0.35)))


def cat_hit():
    rng = random.Random(11)
    pop = tone(360, 170, 0.14, decay=28, harmonics=((1, 1.0), (2, 0.3)))
    n = int(SR * 0.05)
    nz = [rng.uniform(-1, 1) * math.exp(-110 * (i / SR)) for i in range(n)]
    return mix(pop, [x * 0.45 for x in nz])


def meow():
    dur = 0.55
    n = int(SR * dur)
    out = []
    phase = 0.0
    for i in range(n):
        t = i / SR
        k = t / dur
        if k < 0.35:
            f = 480 + 300 * (k / 0.35)
        else:
            f = 780 - 330 * ((k - 0.35) / 0.65)
        f += 18 * math.sin(2 * math.pi * 26 * t)
        phase += 2 * math.pi * f / SR
        attack = min(1.0, t / 0.045)
        release = min(1.0, (dur - t) / 0.16)
        env = attack * release
        env *= 0.72 + 0.28 * math.sin(math.pi * k)
        s = (
            math.sin(phase)
            + 0.55 * math.sin(2 * phase + 0.4)
            + 0.24 * math.sin(3 * phase + 0.9)
            + 0.1 * math.sin(4 * phase)
        )
        out.append(s * env * 0.55)
    return out


def score():
    a = tone(660, 660, 0.1, decay=14, harmonics=((1, 1.0), (2, 0.2)))
    b = tone(990, 990, 0.18, decay=13, harmonics=((1, 1.0), (2, 0.2)))
    return mix(a, silence(0.075) + b)


def point():
    return tone(520, 820, 0.18, decay=16, harmonics=((1, 1.0), (2, 0.25)))


def arpeggio(freqs, note_dur=0.13):
    tracks = []
    for i, f in enumerate(freqs):
        note = tone(f, f, note_dur * 1.7, decay=9, harmonics=((1, 1.0), (2, 0.35), (3, 0.12)))
        tracks.append(silence(note_dur * i) + note)
    return mix(*tracks)


def win():
    return arpeggio([523.25, 659.25, 783.99, 1046.5])


def lose():
    return arpeggio([392.0, 329.63, 261.63, 196.0], note_dur=0.15)


def main():
    os.makedirs(OUT, exist_ok=True)
    sounds = {
        "click": click(),
        "racket_hit": racket_hit(),
        "cat_hit": cat_hit(),
        "bounce": bounce(),
        "meow": meow(),
        "score": score(),
        "point": point(),
        "win": win(),
        "lose": lose(),
    }
    for name, samples in sounds.items():
        write_wav(name, samples)


if __name__ == "__main__":
    main()
