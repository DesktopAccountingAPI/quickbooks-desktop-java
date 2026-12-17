package com.desktopaccountingapi.quickbooksdesktop.errors;

import com.desktopaccountingapi.quickbooksdesktop.models.Request;

/**
 * The SDK did not return a final result: the call's time budget ran out, a poll failed (429, 5xx,
 * 404, network), or a single check found the request unfinished. A failed poll says nothing about
 * the write, so the SDK throws this instead of the poll's own exception. Check the request by ID
 * ({@code client.requests().retrieve(requestId())}) or wait for a subscribed webhook such as
 * {@code request.succeeded} / {@code request.failed}. Do not resend a pending write.
 */
public class RequestPendingException extends DaapiException {
    private static final long serialVersionUID = 1L;
    private final String requestId;
    private final transient Request request;
    private final ApiException timeoutError;
    private final DaapiException pollError;

    /**
     * Creates the exception.
     *
     * @param requestId ID of the pending request ({@code req_...})
     * @param request last snapshot of the request, or null if none was read
     */
    public RequestPendingException(String requestId, Request request) {
        this(requestId, request, null, null, null);
    }

    /**
     * Creates the exception with the error that started the wait and the poll failure that ended it.
     *
     * @param requestId ID of the pending request ({@code req_...})
     * @param request last snapshot of the request, or null if none was read
     * @param timeoutError the {@code 504 QBD_REQUEST_TIMEOUT} that started the wait (also the cause), or null
     * @param pollError the failed poll that ended the wait, or null
     * @param idempotencyKey the write's {@code Idempotency-Key}, or null
     */
    public RequestPendingException(String requestId, Request request, ApiException timeoutError, DaapiException pollError, String idempotencyKey) {
        super("The SDK did not return a final result for request " + requestId
            + (pollError == null ? "" : " (checking it failed: " + pollError.getMessage() + ")") + "."
            + (request != null && request.status() != null ? " Last observed status was " + request.status() + "." : "")
            + " Check the request by ID with client.requests().retrieve(\"" + requestId + "\") or wait for a subscribed webhook."
            + " Do not resend a pending write.",
            timeoutError != null ? timeoutError : pollError, idempotencyKey);
        this.requestId = requestId;
        this.request = request;
        this.timeoutError = timeoutError;
        this.pollError = pollError;
    }

    /**
     * The {@code 504 QBD_REQUEST_TIMEOUT} exception (with {@code details.diagnosis} when available) that started the wait.
     *
     * @return the exception, or null
     */
    public ApiException timeoutError() {
        return timeoutError;
    }

    /**
     * The failed poll that ended the wait. It says nothing about the write.
     *
     * @return the exception, or null when no poll failed
     */
    public DaapiException pollError() {
        return pollError;
    }

    /**
     * ID of the pending request.
     *
     * @return the {@code req_...} ID
     */
    public String requestId() {
        return requestId;
    }

    /**
     * The last request snapshot the SDK read.
     *
     * @return the snapshot, or null
     */
    public Request request() {
        return request;
    }
}
