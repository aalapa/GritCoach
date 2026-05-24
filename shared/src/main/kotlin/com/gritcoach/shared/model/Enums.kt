package com.gritcoach.shared.model

enum class SessionType { TIMER, AUDIO, EXERCISE }

enum class SessionMode { COUNTDOWN, COUNTUP, WARMUP, BOOST, COOLDOWN }

enum class EventType {
    COUNT_TICK, CLIP_PLAYED, PAUSE, RESUME, COMPLETE, ABORT
}

enum class AudioCategory { WARMUP, BOOST, COOLDOWN, CLIP }

enum class CountDirection { UP, DOWN }
