package com.desktopaccountingapi.quickbooksdesktop.errors;

/**
 * No HTTP response was received: the connection failed, was reset or dropped, or the thread was
 * interrupted. Thrown after the SDK's retries are used up. A write may have reached the API. Keep its
 * key. For a QuickBooks write, check the request log and company file. For a platform change, check the
 * affected resource or contact support. Do not resend an unconfirmed write.
 */
public class ApiConnectionException extends DaapiException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what failed
     * @param cause the underlying I/O exception
     */
    public ApiConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
