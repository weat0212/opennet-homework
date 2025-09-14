package com.example.demo.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class ActionException extends Exception {

    private String errorCode;

    private String message;

    public ActionException(ErrorCode errorCode) {
        this.errorCode = errorCode.errorCode;
        this.message = errorCode.message;
    }
}
