package com.shayanalejandra.nouri.data.remote;

/**
 * What a successful call delivers when the server answers 204 No Content (e.g. a DELETE):
 * there's no body, and ApiCallback.onSuccess needs a non-null value, so it gets this marker.
 */
public enum NoContent {
    INSTANCE
}
