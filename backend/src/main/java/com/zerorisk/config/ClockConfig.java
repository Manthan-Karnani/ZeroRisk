package com.zerorisk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class ClockConfig {

    /** The current time, as a bean so tests can move time forward instead of waiting. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
