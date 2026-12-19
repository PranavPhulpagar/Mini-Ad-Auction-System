package com.adauction.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ThreadPoolConfig {

    private final AuctionProperties auctionProperties;

    @Autowired
    public ThreadPoolConfig(AuctionProperties auctionProperties) {
        this.auctionProperties = auctionProperties;
    }

    @Bean
    public ExecutorService bidderExecutor() {
        return Executors.newFixedThreadPool(auctionProperties.getThreadPoolSize());
    }
}
