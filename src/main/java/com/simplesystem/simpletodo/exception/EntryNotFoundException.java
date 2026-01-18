package com.simplesystem.simpletodo.exception;

import lombok.Getter;

import java.io.Serial;

@Getter
public class EntryNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 6786208592797642939L;

    public EntryNotFoundException(String message) {
        super(message);
    }
}
