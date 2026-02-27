package com.yesmadam.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * LogManager — A thin wrapper that returns a Log4j2 Logger for a given class.
 * Centralises logger creation and keeps import statements clean in callers.
 *
 * Usage: private static final Logger log = LogUtils.getLogger(MyClass.class);
 */
public class LogUtils {

    private LogUtils() {
    }

    public static Logger getLogger(Class<?> clazz) {
        return LogManager.getLogger(clazz);
    }
}
