package com.simplesystem.simpletodo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum ToDoStatus {
    NOT_DONE,
    DONE,
    PAST_DUE;

    @JsonCreator
    public static ToDoStatus forValues(String statusString) {
        for (ToDoStatus status : ToDoStatus.values()) {
            if (status.name().equalsIgnoreCase(statusString)) {
                return status;
            }
        }
        return null;
    }
}
