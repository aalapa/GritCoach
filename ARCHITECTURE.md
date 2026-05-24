# GritCoach — Architecture Document

## Vision
A personal audio coaching app for Wear OS + Android. Standalone watch operation for workouts,
phone as config hub and audio recorder. Claude AI integration in V4, social accountability in V5.

---

## Product Phases

### Phase 1 — Core Timer + Audio
**Watch**
- Count up / count down timer
- Configurable counting interval (every 1 / 5 / 10 / 30 / 60 seconds)
- TTS counting (built-in on-device voice)
- 3–5 built-in motivational TTS messages (no recording needed yet)
- Start / Pause / Reset / Mode picker UI
- Works fully standalone without phone

**Phone**
- Set timer duration, direction, interval
- Set milestone triggers (25% / 50% / 75% / last 10s)
- Sync settings to watch

---

### Phase 2 — Custom Audio
**Phone**
- Record short motivational clips (5–30s)
- Record long audio sessions: Warmup / Boost / Cooldown (4–5 min)
- Manage / delete recordings
- Play long sessions directly on phone (no watch needed)
- Sync audio to watch (user-initiated)

**Watch**
- Short clips interleaved at milestones
- Long session playback (if synced from phone)

---

### Phase 3 — Exercise Tracking + Reports
**Watch + Phone**
- Log exercise type + duration per set (dead hang, plank, wall sit etc.)
- Session history view
- Basic reports — weekly totals, streaks, personal bests

---

### Phase 4 — Claude AI Coach
**Phone**
- Ask Claude about your progress (text input)
- Claude recommends next session strategy based on history
- Voice Q&A on watch (mic → phone → Claude → TTS back to watch)

---

### Phase 5 — Social / Accountability
**Phone + Cloud**
- User accounts, invite friends/family via link or QR
- Friend dashboard — see each other's sessions
- React / cheer on sessions
- Group challenges ("everyone do 3 dead hangs this week")

---

## App Modules

### 1. Wear OS Watch App (`app-wear`)
- Standalone — works without phone present
- Timer engine (count up / count down)
- TTS counting at configurable intervals (every 1/5/10/30/60s)
- Short clip playback interleaved at milestones
- Long audio session playback (warmup, boost, cooldown)
- Simple Compose for Wear UI: Start / Pause / Reset / Mode picker
- Rotary input for timer adjustment
- Stores last synced settings + audio locally

### 2. Android Phone App (`app-phone`)
- Timer configuration (duration, direction, interval, milestones)
- Audio recorder — short motivational clips (5–30s)
- Audio recorder — long sessions (4–5 min): warmup / boost / cooldown
- Sync settings and audio files to watch
- Long audio playback directly on phone (no watch needed)
- Session history and reports (V2)

### 3. Shared Module (`shared`)
- Room database schema
- Data models / entities
- Repository interfaces
- Constants (event types, categories, etc.)

---

## Tech Stack

| Layer | Technology | Reason |
|---|---|---|
| Watch UI | Jetpack Compose for Wear OS | Only mature Wear OS UI framework |
| Phone UI | Jetpack Compose | Same language, shared patterns |
| Language | Kotlin | Single language across both apps |
| Architecture | MVVM + ViewModel + StateFlow | Standard Android, works on watch and phone |
| Local DB | Room | Structured session/event storage, easy migrations |
| Audio playback | Media3 / ExoPlayer | Handles short clips and long sessions reliably |
| Audio recording | MediaRecorder | Built-in Android, no dependencies |
| TTS (counting) | Android TextToSpeech | On-device, offline, works on watch |
| Phone↔Watch settings | Wearable DataClient | Low-latency key-value sync |
| Phone↔Watch audio files | Wearable ChannelClient | File transfer for audio assets |
| DI | Hilt | Standard Android DI |
| Async | Kotlin Coroutines + Flow | Consistent across both apps |
| Cloud (V3) | Firebase or Supabase | Real-time, auth, easy mobile SDKs |
| Claude API (V2) | Anthropic SDK (Kotlin) | Session history → coaching recommendations |

---

## Data Architecture

Designed local-first. Every field that V2/V3 needs exists from day one — no breaking migrations later.

```
User
  id              UUID  (local for V1, synced in V3)
  display_name    String
  avatar_url      String?
  created_at      Long

Session
  id              UUID
  user_id         UUID          (V3 ready)
  type            Enum(TIMER, AUDIO, EXERCISE)
  mode            Enum(COUNTDOWN, COUNTUP, WARMUP, BOOST, COOLDOWN)
  started_at      Long
  ended_at        Long?
  notes           String?

SessionEvent
  id              UUID
  session_id      UUID
  timestamp       Long
  event_type      Enum(COUNT_TICK, CLIP_PLAYED, PAUSE, RESUME, COMPLETE, ABORT)
  value           String?       (e.g. count number, clip name, exercise value)

ExerciseSet                     (V2 — table exists, empty in V1)
  id              UUID
  session_id      UUID
  exercise_type   String        (e.g. "dead_hang", "plank")
  target_duration Long          (ms)
  actual_duration Long          (ms)
  reps            Int?
  sequence_order  Int

AudioTrack
  id              UUID
  name            String
  category        Enum(WARMUP, BOOST, COOLDOWN, CLIP)
  file_path       String
  duration_ms     Long
  created_at      Long
  synced_to_watch Boolean

Settings
  count_direction Enum(UP, DOWN)
  interval_seconds Int
  milestone_percents String     (JSON array e.g. [25,50,75,90])
  tts_rate        Float
  tts_pitch       Float
  volume          Int
```

---

## Communication Architecture (Phone ↔ Watch)

```
Phone                              Watch
  │                                  │
  ├─ DataClient.putDataItem() ──────► Settings sync (instant, small)
  │                                  │
  ├─ ChannelClient.openChannel() ──► Audio file transfer (large files)
  │                                  │
  ├─ MessageClient.sendMessage() ──► Control commands (start/stop from phone)
  │                                  │
  ◄─ MessageClient.sendMessage() ───┤ Session results back to phone
```

**Sync flow:**
1. User records/configures on phone
2. Phone writes settings to DataClient (watch wakes, applies immediately)
3. User explicitly taps "Sync audio to watch" — ChannelClient transfers files
4. Watch stores files in local app storage
5. After session, watch sends event log back to phone via MessageClient
6. Phone persists to Room DB

---

## Audio Architecture

### Short clips (5–30s)
- Stored in phone app storage + optionally synced to watch
- Interleaved at milestones (configurable: 25%, 50%, 75%, last 10s)
- Played via ExoPlayer with a simple queue: [count tick] → [clip] → [count tick]

### Long sessions (4–5 min)
- Can play on **phone** directly — no watch needed
- Can play on **watch** if synced (optional, user-initiated sync)
- Single ExoPlayer instance, audio focus requested before play

### TTS counting
- `TextToSpeech` engine on watch (on-device, no network)
- Queued between ExoPlayer clips — mute ExoPlayer briefly, speak, resume
- Configurable interval — only speaks at N-second marks

---

## Potential Issues & Mitigations

### 1. Watch storage limits
**Problem:** Pixel Watch has limited storage. Many long audio files (4–5 min @ 128kbps ≈ 4MB each) will fill it fast.
**Mitigation:**
- Show storage usage in phone app before sync
- Limit synced tracks to user-selected favourites
- Encode at lower bitrate (64kbps for voice is fine — 2MB per track)
- Auto-delete oldest synced tracks when storage is low

### 2. ChannelClient reliability
**Problem:** Large file transfers via ChannelClient fail silently if watch goes to sleep or Bluetooth drops mid-transfer.
**Mitigation:**
- Checksum (MD5) verification after transfer
- Resume/retry logic — track transfer state in Room
- Show transfer progress in phone app, let user retry

### 3. TTS + ExoPlayer audio conflict
**Problem:** TTS and ExoPlayer both want audio output simultaneously — results in overlap or one cutting the other.
**Mitigation:**
- Use `AudioFocusRequest` — ExoPlayer ducks/pauses when TTS speaks
- Sequence strictly: finish TTS utterance → resume ExoPlayer
- Test on real watch hardware (emulator audio is unreliable)

### 4. Watch background process limits
**Problem:** Wear OS aggressively kills background apps to save battery. Long timer sessions may be interrupted.
**Mitigation:**
- Run timer in a `ForegroundService` with an ongoing notification
- Use `WakeLock` during active session only
- Test battery impact — release WakeLock on pause

### 5. Room schema migrations (V1→V2→V3)
**Problem:** Adding ExerciseSet table and user_id columns later risks data loss if migrations are wrong.
**Mitigation:**
- Write `Migration` objects (never use `fallbackToDestructiveMigration` in production)
- ExerciseSet table created in V1 schema — just empty. Zero migration cost to use it in V2.
- `user_id` on Session created in V1 — populated with a local UUID from day one

### 6. Claude API latency on V2
**Problem:** Claude API calls take 2–10s. Users on watch expect instant feedback.
**Mitigation:**
- Never call Claude synchronously during a workout
- Recommendations are async, generated post-session on phone
- Cache last recommendation, show it before next session starts
- Voice Q&A on watch proxies through phone (watch mic → phone → Claude → TTS back)

### 7. V3 cloud sync conflicts
**Problem:** Session data recorded offline on watch, synced to phone, then synced to cloud — conflict resolution needed.
**Mitigation:**
- Use `started_at` timestamp as canonical session ID (UUIDs already set up)
- Adopt last-write-wins for Settings, append-only for SessionEvents
- Choose Firebase (real-time conflict handling built-in) over custom backend

### 8. iOS / cross-platform future
**Problem:** V3 social features are useless if friends have iPhones.
**Mitigation:**
- V3 backend (Firebase/Supabase) is cross-platform from day one
- Keep an iOS companion app as a future option — Kotlin Multiplatform for shared logic is viable by then
- Don't design Android-only data formats (avoid Parcelable in shared module, use pure Kotlin data classes)

### 9. Audio recording permissions
**Problem:** `RECORD_AUDIO` permission is sensitive — users may deny it, breaking the recording feature.
**Mitigation:**
- Request permission only when user taps Record (not at app launch)
- Graceful fallback: use TTS-generated clips if recording denied
- Clear explanation in permission rationale dialog

### 10. Watch app without paired phone (true standalone)
**Problem:** First-time setup requires phone for audio sync. If user sideloads watch app only, they get a bare timer.
**Mitigation:**
- Ship 3–5 built-in TTS motivational messages as defaults
- Watch app is fully functional as a pure timer even with zero synced audio
- Show "Connect phone app to add custom audio" prompt in watch UI

---

## Project Structure

```
my_personal_coach/
├── app-phone/          # Android phone app
├── app-wear/           # Wear OS watch app
├── shared/             # Shared Room DB, models, repositories
├── ARCHITECTURE.md     # This file
└── build.gradle.kts    # Root build config
```

---

## Build Order

1. `shared` module — Room schema, entities, DAOs
2. `app-wear` — Timer engine, TTS, basic UI (runnable standalone)
3. `app-phone` — Config UI, audio recorder, sync
4. Integration — Wearable Data Layer wiring, end-to-end test
5. V2 — ExerciseSet tracking, Claude API, reports
6. V3 — Firebase/Supabase, groups, friend dashboards
