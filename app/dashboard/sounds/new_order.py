"""Writes the sound of a new order. Run it from the root of the repository."""
import math
import struct
import wave

RATE = 44_100
SECONDS = 1.5
PEAK = 0.9
NOTES = [(0.00, 1046.5), (0.16, 1318.5), (0.32, 1568.0), (0.70, 1318.5), (0.86, 1568.0)]
PARTIALS = [(1, 1.0), (2, 0.45), (3, 0.25), (4.2, 0.12)]


def bell(time, frequency):
    if time < 0:
        return 0.0
    attack = min(time / 0.004, 1.0)
    return attack * sum(level * math.exp(-time * (5 + 2 * ratio)) * math.sin(2 * math.pi * frequency * ratio * time) for ratio, level in PARTIALS)


def sample(index):
    time = index / RATE
    fade = min((SECONDS - time) / 0.05, 1.0)
    return fade * sum(bell(time - start, frequency) for start, frequency in NOTES)


samples = [sample(index) for index in range(int(RATE * SECONDS))]
loudest = max(map(abs, samples))
with wave.open("app/dashboard/src/commonMain/composeResources/files/new_order.wav", "wb") as file:
    file.setnchannels(1)
    file.setsampwidth(2)
    file.setframerate(RATE)
    file.writeframes(b"".join(struct.pack("<h", round(value / loudest * PEAK * 32767)) for value in samples))
