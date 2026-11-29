package com.trading.common.exception;

import lombok.Getter;

/**
 *  A business rule said no: wrong password, not enough money, unknown stock...
 *   Usage:  throw new BusinessException(UserErrorCode.INSUFFICIENT_BALANCE, needed, available);
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;;

   public BusinessException(ErrorCode errorCode,Object... args){
       super(errorCode.format(args));
       this.errorCode=errorCode;
   }

}
