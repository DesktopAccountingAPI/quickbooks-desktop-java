package com.desktopaccountingapi.quickbooksdesktop.errors;

/**
 * An internal error in Desktop Accounting API. Check {@link #outcome()}: do not resend a pending or unknown write. Check the request by ID with {@code client.requests().retrieve(...)}. For an unknown outcome, also verify the change in QuickBooks.
 *
 * <p>Thrown for error type {@code INTERNAL_ERROR}.
 */
public class InternalException extends ApiException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception from parsed error fields.
     *
     * @param info the error fields
     */
    public InternalException(ApiErrorInfo info) {
        super(info);
    }
}
