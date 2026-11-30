#!/usr/bin/env python3
"""Pembuat nada alarm yang menusuk. Jalankan: python3 make_alarm.py"""
import array, math, random, struct, wave

SR, DUR = 44100, 8.0
buf = array.array('h')

def sq(ph):
    return 1.0 if (ph % 1.0) < 0.5 else -1.0

def beep(dur, freqs, amp=0.95, fade=0.004):
    n = int(SR * dur)
    for i in range(n):
        t = i / SR
        env = min(1.0, i / (fade * SR), max(0.0, (n - i) / (fade * SR)))
        s = sum(sq(t * f) for f in freqs) / len(freqs)
        buf.append(int(max(-1.0, min(1.0, s * amp * env)) * 32767))

def silence(dur):
    buf.extend([0] * int(SR * dur))

# pola: 4 x beep cepat (dual-tone, tajam) + 1 nada panjang bertumpuk
while len(buf) < SR * DUR:
    for _ in range(4):
        beep(0.12, [2000.0, 1230.0])
        silence(0.055)
    beep(0.55, [1000.0, 1500.0, 2500.0])
    silence(0.17)

buf = buf[:int(SR * DUR)]
peak = max(abs(x) for x in buf) or 1            # normalisasi ke ~0.97 skala penuh
buf = array.array('h', [int(x * 0.97 * 32767 / peak) for x in buf])

with wave.open('/home/user/LoudAlarm/app/src/main/res/raw/alarm_loud.wav', 'wb') as w:
    w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
    w.writeframes(buf.tobytes())
print("OK: alarm_loud.wav", len(buf) / SR, "detik")
