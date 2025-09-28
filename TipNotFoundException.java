

package com.greentips;

public class TipNotFoundException extends Exception {
    public TipNotFoundException(String message) {
        super(message);
    }

    public TipNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
