package com.gritcoach.shared.db

import androidx.room.TypeConverter
import com.gritcoach.shared.model.AudioCategory
import com.gritcoach.shared.model.CountDirection
import com.gritcoach.shared.model.EventType
import com.gritcoach.shared.model.SessionMode
import com.gritcoach.shared.model.SessionType

class Converters {
    @TypeConverter fun fromSessionType(v: SessionType) = v.name
    @TypeConverter fun toSessionType(v: String) = SessionType.valueOf(v)

    @TypeConverter fun fromSessionMode(v: SessionMode) = v.name
    @TypeConverter fun toSessionMode(v: String) = SessionMode.valueOf(v)

    @TypeConverter fun fromEventType(v: EventType) = v.name
    @TypeConverter fun toEventType(v: String) = EventType.valueOf(v)

    @TypeConverter fun fromAudioCategory(v: AudioCategory) = v.name
    @TypeConverter fun toAudioCategory(v: String) = AudioCategory.valueOf(v)

    @TypeConverter fun fromCountDirection(v: CountDirection) = v.name
    @TypeConverter fun toCountDirection(v: String) = CountDirection.valueOf(v)
}
