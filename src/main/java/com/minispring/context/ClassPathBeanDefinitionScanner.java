package com.minispring.context;

import com.minispring.beans.BeanDefinition;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.Configuration;
import com.minispring.stereotype.Scope;
import com.minispring.stereotype.Conditional;
import com.minispring.stereotype.Condition;

import java.io.File;
import java.net.URL;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class ClassPathBeanDefinitionScanner {

    private final String[] basePackages;

    public ClassPathBeanDefinitionScanner(String... basePackages) {
        this.basePackages = basePackages;
    }

    public Map<String, BeanDefinition> scan() {
        Map<String, BeanDefinition> definitions = new LinkedHashMap<>();
        for (String basePackage : basePackages) {
            try {
                scanPackage(basePackage, definitions);
            } catch (Exception e) {
                throw new RuntimeException("Failed to scan package: " + basePackage, e);
            }
        }
        return definitions;
    }

    private void scanPackage(String packageName, Map<String, BeanDefinition> definitions) throws Exception {
        String path = packageName.replace('.', '/');
        Enumeration<URL> resources = Thread.currentThread().getContextClassLoader().getResources(path);
        while (resources.hasMoreElements()) {
            URL resource = resources.nextElement();
            String protocol = resource.getProtocol();
            if ("file".equals(protocol)) {
                File dir = new File(resource.toURI());
                scanDirectory(dir, packageName, definitions);
            } else if ("jar".equals(protocol)) {
                scanJar(resource, packageName, definitions);
            }
        }
    }

    private void scanDirectory(File dir, String packageName, Map<String, BeanDefinition> definitions) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            String name = file.getName();
            if (file.isDirectory()) {
                scanDirectory(file, packageName + "." + name, definitions);
            } else if (name.endsWith(".class")) {
                String className = packageName + "." + name.substring(0, name.length() - 6);
                try {
                    Class<?> clazz = Class.forName(className);
                    if (clazz.isAnnotationPresent(Component.class) || clazz.isAnnotationPresent(Configuration.class)) {
                        if (!shouldSkip(clazz)) {
                            BeanDefinition bd = buildBeanDefinition(clazz);
                            String beanName = determineBeanName(clazz);
                            definitions.put(beanName, bd);
                        }
                    }
                } catch (ClassNotFoundException | NoClassDefFoundError ignored) {
                    // Skip classes that can't be loaded
                }
            }
        }
    }

    private void scanJar(URL resource, String packageName, Map<String, BeanDefinition> definitions) throws Exception {
        String jarPath = resource.getPath().substring(5, resource.getPath().indexOf("!"));
        try (JarFile jarFile = new JarFile(jarPath)) {
            String packagePath = packageName.replace('.', '/') + "/";
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();
                if (entryName.startsWith(packagePath) && entryName.endsWith(".class")) {
                    String className = entryName.substring(0, entryName.length() - 6).replace('/', '.');
                    try {
                        Class<?> clazz = Class.forName(className);
                        if (clazz.isAnnotationPresent(Component.class) || clazz.isAnnotationPresent(Configuration.class)) {
                            if (!shouldSkip(clazz)) {
                                BeanDefinition bd = buildBeanDefinition(clazz);
                                String beanName = determineBeanName(clazz);
                                definitions.put(beanName, bd);
                            }
                        }
                    } catch (ClassNotFoundException | NoClassDefFoundError ignored) {
                    }
                }
            }
        }
    }

    private BeanDefinition buildBeanDefinition(Class<?> clazz) {
        BeanDefinition bd = new BeanDefinition(clazz);
        if (clazz.isAnnotationPresent(Scope.class)) {
            bd.setScope(clazz.getAnnotation(Scope.class).value());
        }
        return bd;
    }

    private boolean shouldSkip(Class<?> clazz) {
        if (clazz.isAnnotationPresent(Conditional.class)) {
            Conditional conditional = clazz.getAnnotation(Conditional.class);
            try {
                var ctor = conditional.value().getDeclaredConstructor();
                ctor.setAccessible(true);
                Condition condition = ctor.newInstance();
                return !condition.matches();
            } catch (Exception e) {
                return true;
            }
        }
        return false;
    }

    public static String determineBeanName(Class<?> clazz) {
        Component comp = clazz.getAnnotation(Component.class);
        if (comp != null && !comp.value().isEmpty()) {
            return comp.value();
        }
        Configuration config = clazz.getAnnotation(Configuration.class);
        if (config != null && !config.value().isEmpty()) {
            return config.value();
        }
        String simpleName = clazz.getSimpleName();
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }
}
