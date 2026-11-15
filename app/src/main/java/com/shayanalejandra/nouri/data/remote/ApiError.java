package com.shayanalejandra.nouri.data.remote;

/**
 * The backend failures the app reacts to. HTTP status codes and exceptions are translated
 * into these in ApiCalls, the same way AuthError hides Firebase's exceptions.
 */
public enum ApiError {
    /** 400: the request was malformed. A bug on our side, not the user's. */
    BAD_REQUEST,
    /** 401: missing or expired token. The user needs to sign in again. */
    UNAUTHORIZED,
    /** 403: signed in, but not allowed to do this. */
    FORBIDDEN,
    /** 404: the thing doesn't exist (for /api/me: the account was never created). */
    NOT_FOUND,
    /** 409: it already exists (for POST /api/me: the account was already created). */
    CONFLICT,
    /** 5xx: the server failed. */
    SERVER,
    /** No response, and the phone has no internet connection. */
    OFFLINE,
    /** No response, but the phone is online: our server is down, unreachable or too slow. */
    SERVER_UNREACHABLE,
    /** Anything else, including a response we couldn't read. */
    UNKNOWN;

    static ApiError fromStatus(int status) {
        switch (status) {
            case 400: return BAD_REQUEST;
            case 401: return UNAUTHORIZED;
            case 403: return FORBIDDEN;
            case 404: return NOT_FOUND;
            case 409: return CONFLICT;
            default: return status >= 500 ? SERVER : UNKNOWN;
        }
    }
}
