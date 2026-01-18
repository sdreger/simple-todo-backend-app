package com.simplesystem.simpletodo.exception;

import lombok.Getter;

import java.io.Serial;

@Getter
public class PastDueItemException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = -4158459589420545077L;

    public PastDueItemException() {
        super("The item can not be changed because it is past due");
    }
}
