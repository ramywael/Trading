package com.trading.common.exception;

public class RemoteServiceException extends  BusinessException {

    public RemoteServiceException(ErrorCode errorCode) {
        super(errorCode);
    }
}
