package com.solar.ai.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * 测试环境配置类
 * 通过配置文件禁用Spring AI相关配置以避免factoryBeanObjectType错误
 */
@Configuration
@Profile("test")
public class TestConfig {
    // 测试环境不需要额外的Bean配置
    // Spring AI配置通过application-test.yml中的enabled: false来禁用
}
