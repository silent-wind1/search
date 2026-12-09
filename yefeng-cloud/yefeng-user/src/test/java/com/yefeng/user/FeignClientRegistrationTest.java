package com.yefeng.user;

import com.yefeng.feign.api.OrderFeignClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.annotation.AnnotatedBeanDefinitionReader;
import org.springframework.context.annotation.ConfigurationClassPostProcessor;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeignClientRegistrationTest {

    @Test
    void registersOrderFeignClientForInjection() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("spring.boot.enableautoconfiguration", "false");
        DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
        new AnnotatedBeanDefinitionReader(beanFactory, environment).register(UserApplication.class);

        ConfigurationClassPostProcessor processor = new ConfigurationClassPostProcessor();
        processor.setEnvironment(environment);
        processor.postProcessBeanDefinitionRegistry(beanFactory);

        assertEquals(1, beanFactory.getBeanNamesForType(OrderFeignClient.class, true, false).length,
                "UserApplication must register an injectable OrderFeignClient");
    }
}
