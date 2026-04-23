package com.bytefactory.annotation.platform.exception;

/**
 * 机构未找到异常
 * 
 * @author ByteFactory
 * @version 1.0.0
 */
public class OrganizationNotFoundException extends RuntimeException {

    public OrganizationNotFoundException(String message) {
        super(message);
    }

    public OrganizationNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}