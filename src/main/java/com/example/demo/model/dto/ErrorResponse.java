package com.example.demo.model.dto;

import java.io.Serializable;
import java.util.List;

import com.example.demo.enums.RequestStatus;
import com.example.demo.exception.ValidationError;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ErrorResponse implements Serializable {

    /**
     * 狀態
     */
    private RequestStatus status;

    /**
     * 錯誤訊息
     */
    private String message;

    /**
     * 欄位檢核訊息
     */
    private List<ValidationError> validationErrors;
}
