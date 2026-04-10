package com.eveningoutpost.dexdrip.models;

import android.graphics.Color;
import android.provider.BaseColumns;

import com.activeandroid.Model;
import com.activeandroid.annotation.Column;
import com.activeandroid.annotation.Table;
import com.activeandroid.query.Select;
import com.activeandroid.util.SQLiteUtils;
import com.eveningoutpost.dexdrip.R;
import com.eveningoutpost.dexdrip.ui.helpers.ColorUtil;
import com.eveningoutpost.dexdrip.xdrip;
import com.google.gson.annotations.Expose;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.UUID;

@Table(name = "UserEvents", id = BaseColumns._ID)
public class UserEvent extends Model {

    private static final String TAG = UserEvent.class.getSimpleName();
    private static boolean patched = false;

    // Event type constants
    public static final int TYPE_FOOD = 0;
    public static final int TYPE_EXERCISE = 1;
    public static final int TYPE_STRESS = 2;
    public static final int TYPE_SLEEP = 3;
    public static final int TYPE_ILLNESS = 4;
    public static final int TYPE_ALCOHOL = 5;
    public static final int TYPE_MEDICATION = 6;
    public static final int TYPE_CAFFEINE = 7;
    public static final int TYPE_HYDRATION = 8;
    public static final int TYPE_OTHER = 9;
    public static final int TYPE_COUNT = 10;

    @Expose
    @Column(name = "timestamp", index = true)
    public long timestamp;

    @Expose
    @Column(name = "eventType")
    public int eventType;

    @Expose
    @Column(name = "description")
    public String description;

    @Expose
    @Column(name = "details")
    public String details;

    @Expose
    @Column(name = "uuid", unique = true, onUniqueConflicts = Column.ConflictAction.IGNORE)
    public String uuid;

    public static UserEvent create(int eventType, String description, String details, long timestamp) {
        final UserEvent event = new UserEvent();
        event.eventType = eventType;
        event.description = description;
        event.details = details;
        event.timestamp = timestamp;
        event.uuid = UUID.randomUUID().toString();
        event.save();
        return event;
    }

    public static UserEvent byUUID(String uuid) {
        if (uuid == null) return null;
        fixUpTable();
        try {
            return new Select()
                    .from(UserEvent.class)
                    .where("uuid = ?", uuid)
                    .executeSingle();
        } catch (Exception e) {
            return null;
        }
    }

    public static List<UserEvent> latestForGraph(long start, long end) {
        fixUpTable();
        try {
            return new Select()
                    .from(UserEvent.class)
                    .where("timestamp >= ? AND timestamp <= ?", start, end)
                    .orderBy("timestamp asc")
                    .execute();
        } catch (Exception e) {
            return null;
        }
    }

    public static void update(String uuid, int eventType, String description, String details) {
        final UserEvent event = byUUID(uuid);
        if (event == null) return;
        event.eventType = eventType;
        event.description = description;
        event.details = details;
        event.save();
    }

    public static void deleteByUUID(String uuid) {
        final UserEvent event = byUUID(uuid);
        if (event != null) {
            event.delete();
        }
    }

    public static int eventTypeNameRes(int type) {
        switch (type) {
            case TYPE_FOOD:       return R.string.event_food;
            case TYPE_EXERCISE:   return R.string.event_exercise;
            case TYPE_STRESS:     return R.string.event_stress;
            case TYPE_SLEEP:      return R.string.event_sleep;
            case TYPE_ILLNESS:    return R.string.event_illness;
            case TYPE_ALCOHOL:    return R.string.event_alcohol;
            case TYPE_MEDICATION: return R.string.event_medication;
            case TYPE_CAFFEINE:   return R.string.event_caffeine;
            case TYPE_HYDRATION:  return R.string.event_hydration;
            case TYPE_OTHER:      return R.string.event_other;
            default:              return R.string.event_other;
        }
    }

    public static String eventTypeName(int type) {
        return xdrip.getAppContext().getString(eventTypeNameRes(type));
    }

    public static int eventTypeIcon(int type) {
        return eventTypeIcon(type, null);
    }

    public static int eventTypeIcon(int type, String details) {
        switch (type) {
            case TYPE_FOOD:       return R.drawable.ic_event_food;
            case TYPE_EXERCISE:   return R.drawable.ic_event_exercise;
            case TYPE_STRESS:     return R.drawable.ic_event_stress;
            case TYPE_SLEEP:
                if (details != null) {
                    try {
                        final JSONObject json = new JSONObject(details);
                        final String sleepEvent = json.optString("sleepEvent", "");
                        if (sleepEvent.equals(xdrip.getAppContext().getString(R.string.sleep_event_wakeup))) {
                            return R.drawable.ic_event_sleep_end;
                        }
                    } catch (JSONException e) {
                        // fall through
                    }
                }
                return R.drawable.ic_event_sleep_start;
            case TYPE_ILLNESS:    return R.drawable.ic_event_illness;
            case TYPE_ALCOHOL:    return R.drawable.ic_event_alcohol;
            case TYPE_MEDICATION: return R.drawable.ic_event_medication;
            case TYPE_CAFFEINE:   return R.drawable.ic_event_caffeine;
            case TYPE_HYDRATION:  return R.drawable.ic_event_hydration;
            case TYPE_OTHER:      return R.drawable.ic_event_other;
            default:              return R.drawable.ic_event_other;
        }
    }

    public static int eventTypeColor(int type) {
        switch (type) {
            case TYPE_FOOD:       return ColorUtil.blendColor(Color.parseColor("#FF9400"), Color.TRANSPARENT, 0.2f);
            case TYPE_EXERCISE:   return ColorUtil.blendColor(Color.parseColor("#2eb82e"), Color.TRANSPARENT, 0.2f);
            case TYPE_STRESS:     return ColorUtil.blendColor(Color.parseColor("#FF2929"), Color.TRANSPARENT, 0.2f);
            case TYPE_SLEEP:      return ColorUtil.blendColor(Color.parseColor("#6666FF"), Color.TRANSPARENT, 0.2f);
            case TYPE_ILLNESS:    return ColorUtil.blendColor(Color.parseColor("#FF2929"), Color.TRANSPARENT, 0.2f);
            case TYPE_ALCOHOL:    return ColorUtil.blendColor(Color.parseColor("#FFAA00"), Color.TRANSPARENT, 0.2f);
            case TYPE_MEDICATION: return ColorUtil.blendColor(Color.parseColor("#00AAAA"), Color.TRANSPARENT, 0.2f);
            case TYPE_CAFFEINE:   return ColorUtil.blendColor(Color.parseColor("#8B4513"), Color.TRANSPARENT, 0.2f);
            case TYPE_HYDRATION:  return ColorUtil.blendColor(Color.parseColor("#4499DD"), Color.TRANSPARENT, 0.2f);
            case TYPE_OTHER:      return ColorUtil.blendColor(Color.parseColor("#666666"), Color.TRANSPARENT, 0.2f);
            default:              return ColorUtil.blendColor(Color.parseColor("#666666"), Color.TRANSPARENT, 0.2f);
        }
    }

    public String getSummary() {
        final StringBuilder sb = new StringBuilder(eventTypeName(eventType));
        final String sub = getDetailsString();
        if (sub != null) {
            sb.append(" (").append(sub).append(")");
        }
        if (description != null && !description.isEmpty()) {
            sb.append(": ").append(description);
        }
        return sb.toString();
    }

    public String getDetailsString() {
        if (details == null || details.isEmpty()) return null;
        try {
            final JSONObject json = new JSONObject(details);
            final StringBuilder sb = new StringBuilder();
            if (json.has("mealSize")) {
                sb.append(json.getString("mealSize"));
            }
            if (json.has("mealType")) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(json.getString("mealType"));
            }
            if (json.has("exerciseType")) {
                sb.append(json.getString("exerciseType"));
            }
            if (json.has("exerciseIntensity")) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(json.getString("exerciseIntensity"));
            }
            if (json.has("sleepQuality")) {
                sb.append(json.getString("sleepQuality"));
            }
            if (json.has("sleepEvent")) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(json.getString("sleepEvent"));
            }
            return sb.length() > 0 ? sb.toString() : null;
        } catch (JSONException e) {
            return null;
        }
    }

    public static void updateDB() {
        fixUpTable();
    }

    private static void fixUpTable() {
        if (patched) return;
        String[] patchup = {
                "CREATE TABLE IF NOT EXISTS UserEvents (_id INTEGER PRIMARY KEY AUTOINCREMENT);",
                "ALTER TABLE UserEvents ADD COLUMN timestamp INTEGER;",
                "ALTER TABLE UserEvents ADD COLUMN eventType INTEGER;",
                "ALTER TABLE UserEvents ADD COLUMN description TEXT;",
                "ALTER TABLE UserEvents ADD COLUMN details TEXT;",
                "ALTER TABLE UserEvents ADD COLUMN uuid TEXT;",
                "CREATE INDEX IF NOT EXISTS index_UserEvents_timestamp on UserEvents(timestamp);",
                "CREATE UNIQUE INDEX IF NOT EXISTS index_UserEvents_uuid on UserEvents(uuid);"};

        for (String patch : patchup) {
            try {
                SQLiteUtils.execSql(patch);
            } catch (Exception e) {
                // expected for already-applied patches
            }
        }
        patched = true;
    }
}
