package com.example.demo.exception;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum ErrorCode {

    UNKNOWN("E9999", "很抱歉，目前系統忙碌中，請稍後再試..."),

    USER_NOT_FOUND("E0001", "查無該使用者"),

    ;

    final String errorCode;

    final String message;
}
