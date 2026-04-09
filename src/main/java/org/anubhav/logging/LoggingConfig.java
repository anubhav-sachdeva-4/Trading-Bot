package org.anubhav.logging;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;


public class LoggingConfig {
    public static Logger getLogger(Class<?>clazz){
        return LoggerFactory.getLogger(clazz);
    }
}
