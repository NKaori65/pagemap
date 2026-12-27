package org.example.pagemap.storage;

import java.io.IOException;

/** このアプリのファイルとして読めないときのエラー */
public class BookFileException extends IOException {

    public BookFileException(String message) {
        super(message);
    }

    public BookFileException(String message, Throwable cause) {
        super(message, cause);
    }
}