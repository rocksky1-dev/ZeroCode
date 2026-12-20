---
name: librosa-audio
description: Python audio and music signal processing guide using librosa (beat tracking, spectrograms, pitch, tempo, MFCCs, trimming, and effects).
---

# Librosa Audio Analysis & Processing

Upstream repository: `https://github.com/librosa/librosa`
Note: `librosa` is a **Python library**, not a standalone agent skill repo.

## Install
```sh
python3 -m pip install librosa
```
(Or run `bash ~/.zerocode/install_default_skills.sh` in ZeroTerm when online.)

## Quick Usage
```python
import librosa

y, sr = librosa.load("audio.wav", sr=None)
tempo, beat_frames = librosa.beat.beat_track(y=y, sr=sr)
S = librosa.feature.melspectrogram(y=y, sr=sr)
```
Use `librosa` for beat-synced video cuts, audio-reactive motion graphics, waveform visualization, silence trimming, pitch/tempo analysis, and MFCC feature extraction.
