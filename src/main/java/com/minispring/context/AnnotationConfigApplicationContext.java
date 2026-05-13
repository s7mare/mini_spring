package com.minispring.context;

import com.minispring.beans.BeanDefinition;
import com.minispring.core.AbstractAutowireCapableBeanFactory;

import java.util.Map;
import java.io.InputStream;

public class AnnotationConfigApplicationContext extends AbstractApplicationContext {

    private final String[] basePackages;

    public AnnotationConfigApplicationContext(String... basePackages) {
        this.basePackages = basePackages;
        loadProperties();
        refresh();
    }

    @Override
    protected AbstractAutowireCapableBeanFactory createBeanFactory() {
        return new AbstractAutowireCapableBeanFactory() {
            @Override
            protected String resolvePlaceholder(String placeholder) {
                if (placeholder.startsWith("${") && placeholder.endsWith("}")) {
                    String key = placeholder.substring(2, placeholder.length() - 1);
                    String val = properties.getProperty(key);
                    return val != null ? val : placeholder;
                }
                return placeholder;
            }
        };
    }

    private void loadProperties() {
        try (InputStream is = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("application.properties")) {
            if (is != null) {
                properties.load(is);
            }
        } catch (Exception e) {
            System.out.println("[MiniSpring] No application.properties found, using defaults");
        }
    }

    @Override
    protected Map<String, BeanDefinition> loadBeanDefinitions() {
        ClassPathBeanDefinitionScanner scanner = new ClassPathBeanDefinitionScanner(basePackages);
        return scanner.scan();
    }
}
