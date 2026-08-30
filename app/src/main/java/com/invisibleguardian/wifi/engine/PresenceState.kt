package com.invisibleguardian.wifi.engine

enum class PresenceState(val displayName: String) {
    EMPTY("Empty Room"),
    PERSON_APPROACHING("Person Enters / Approaching"),
    PERSON_PRESENT("Person Present"),
    PERSON_MOVING("Person Moving"),
    PERSON_LEAVING("Person Leaving"),
    UNEXPECTED_ACTIVITY("Unexpected Activity"),
    POSSIBLE_FALL("Possible Fall Detected")
}
