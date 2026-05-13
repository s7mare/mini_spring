# Mini Spring Framework Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a fully functional mini Spring framework from scratch with IoC container, DI, AOP (JDK + CGLIB), annotation-driven config, and an integrated sample app.

**Architecture:** Single Maven module (Java 17), layered by package. All 21 tasks build bottom-up — exceptions → annotations → bean metadata → core factory → scanner → context → DI → AOP → sample. Each task produces compilable, testable code.

**Tech Stack:** Java 17, Maven, JUnit 5, CGLIB 3.3.0

---

### Task 1: Project Scaffold

**Files:**
- Create: `E:/claude/mini_spring/pom.xml`

- [ ] **Step 1: Create pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.minispring</groupId>
    <artifactId>mini-spring</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>Mini Spring</name>
    <description>A mini Spring framework implementing IoC, DI, and AOP from scratch</description>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- CGLIB for AOP proxy -->
        <dependency>
            <groupId>cglib</groupId>
            <artifactId>cglib</artifactId>
            <version>3.3.0</version>
        </dependency>

        <!-- JUnit 5 -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.10.0</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>17</source>
                    <target>17</target>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.1.2</version>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Create directory structure**

```bash
cd E:/claude/mini_spring
mkdir -p src/main/java/com/minispring/{beans,core,context,stereotype,aop}
mkdir -p src/test/java/com/minispring/{unit,integration,sample}
mkdir -p src/test/java/com/minispring/sample/{controller,service/impl,config,aspect}
mkdir -p src/main/resources
mkdir -p src/test/resources
```

- [ ] **Step 3: Verify project compiles**

```bash
cd E:/claude/mini_spring && mvn compile
```
Expected: BUILD SUCCESS

- [ ] **Step 4: Initialize git and commit**

```bash
cd E:/claude/mini_spring && git init && git add pom.xml && git commit -m "chore: init Maven project with Java 17 and dependencies"
```

---

### Task 2: Exception Classes

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/BeansException.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/NoSuchBeanDefinitionException.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/BeanCreationException.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/CircularDependencyException.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/AopConfigException.java`

- [ ] **Step 1: Write unit test for BeansException**

Create `src/test/java/com/minispring/unit/ExceptionTest.java`:

```java
package com.minispring.unit;

import com.minispring.beans.*;
import com.minispring.aop.AopConfigException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionTest {

    @Test
    void beansExceptionShouldPreserveMessage() {
        BeansException ex = new BeansException("test error");
        assertEquals("test error", ex.getMessage());
    }

    @Test
    void noSuchBeanDefinitionExceptionShouldPreserveBeanName() {
        NoSuchBeanDefinitionException ex = new NoSuchBeanDefinitionException("userService");
        assertTrue(ex.getMessage().contains("userService"));
    }

    @Test
    void beanCreationExceptionShouldWrapCause() {
        RuntimeException cause = new RuntimeException("root cause");
        BeanCreationException ex = new BeanCreationException("userService", cause);
        assertEquals(cause, ex.getCause());
        assertTrue(ex.getMessage().contains("userService"));
    }

    @Test
    void circularDependencyExceptionShouldContainBeanName() {
        CircularDependencyException ex = new CircularDependencyException("a", "b");
        assertTrue(ex.getMessage().contains("a"));
        assertTrue(ex.getMessage().contains("b"));
    }

    @Test
    void aopConfigExceptionShouldPreserveMessage() {
        AopConfigException ex = new AopConfigException("invalid expression");
        assertEquals("invalid expression", ex.getMessage());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=ExceptionTest
```
Expected: FAIL (classes not found)

- [ ] **Step 3: Create BeansException**

```java
package com.minispring.beans;

public class BeansException extends RuntimeException {

    public BeansException(String message) {
        super(message);
    }

    public BeansException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

- [ ] **Step 4: Create NoSuchBeanDefinitionException**

```java
package com.minispring.beans;

public class NoSuchBeanDefinitionException extends BeansException {

    public NoSuchBeanDefinitionException(String beanName) {
        super("No bean named '" + beanName + "' is defined");
    }
}
```

- [ ] **Step 5: Create BeanCreationException**

```java
package com.minispring.beans;

public class BeanCreationException extends BeansException {

    public BeanCreationException(String beanName, Throwable cause) {
        super("Error creating bean with name '" + beanName + "'", cause);
    }
}
```

- [ ] **Step 6: Create CircularDependencyException**

```java
package com.minispring.beans;

public class CircularDependencyException extends BeansException {

    public CircularDependencyException(String beanName, String dependencyName) {
        super("Circular dependency detected: '" + beanName + "' -> '" + dependencyName + "'");
    }
}
```

- [ ] **Step 7: Create AopConfigException**

```java
package com.minispring.aop;

public class AopConfigException extends RuntimeException {

    public AopConfigException(String message) {
        super(message);
    }

    public AopConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

- [ ] **Step 8: Run test to verify it passes**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=ExceptionTest
```
Expected: PASS (5/5)

- [ ] **Step 9: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/beans/ src/main/java/com/minispring/aop/ src/test/ && git commit -m "feat: add exception hierarchy"
```

---

### Task 3: Stereotype Annotations

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Component.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Autowired.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Qualifier.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Value.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Scope.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/PostConstruct.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/PreDestroy.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Configuration.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Bean.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Conditional.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/stereotype/Condition.java`

- [ ] **Step 1: Write unit test**

Create `src/test/java/com/minispring/unit/AnnotationTest.java`:

```java
package com.minispring.unit;

import com.minispring.stereotype.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

class AnnotationTest {

    @Component("testBean")
    static class TestComponent {}

    @Test
    void componentShouldHaveRetentionRuntime() {
        assertTrue(Component.class.isAnnotationPresent(java.lang.annotation.Retention.class));
        assertEquals(java.lang.annotation.RetentionPolicy.RUNTIME,
            Component.class.getAnnotation(java.lang.annotation.Retention.class).value());
    }

    @Test
    void componentDefaultValueShouldBeEmpty() throws Exception {
        Component c = TestComponent.class.getAnnotation(Component.class);
        assertEquals("", c.value());
    }

    @Test
    void componentNamedValue() throws Exception {
        Component c = TestComponent.class.getAnnotation(Component.class);
        assertEquals("testBean", c.value());
    }

    @Test
    void scopeDefaultShouldBeSingleton() throws Exception {
        java.lang.reflect.Method m = Scope.class.getDeclaredMethod("value");
        Scope scope = m.getDefaultValue() instanceof Scope ? null : null;
        // Check default via reflection on annotation type
        assertEquals("singleton", Scope.class.getMethod("value").getDefaultValue());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=AnnotationTest
```
Expected: FAIL (annotations not found)

- [ ] **Step 3: Create @Component**

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Component {
    String value() default "";
}
```

- [ ] **Step 4: Create @Autowired**

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.CONSTRUCTOR})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Autowired {
}
```

- [ ] **Step 5: Create @Qualifier**

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Qualifier {
    String value() default "";
}
```

- [ ] **Step 6: Create @Value**

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Value {
    String value();
}
```

- [ ] **Step 7: Create @Scope**

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Scope {
    String value() default "singleton";
}
```

- [ ] **Step 8: Create @PostConstruct, @PreDestroy**

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PostConstruct {
}
```

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PreDestroy {
}
```

- [ ] **Step 9: Create @Configuration, @Bean**

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface Configuration {
    String value() default "";
}
```

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Bean {
    String value() default "";
}
```

- [ ] **Step 10: Create @Conditional and Condition interface**

```java
package com.minispring.stereotype;

import java.lang.annotation.*;

@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Conditional {
    Class<? extends Condition> value();
}
```

```java
package com.minispring.stereotype;

public interface Condition {
    boolean matches();
}
```

- [ ] **Step 11: Run test to verify it passes**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=AnnotationTest
```
Expected: PASS

- [ ] **Step 12: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/stereotype/ src/test/java/com/minispring/unit/AnnotationTest.java && git commit -m "feat: add stereotype annotations (@Component, @Autowired, @Scope, etc.)"
```

---

### Task 4: Bean Metadata (BeanDefinition, PropertyValue, BeanReference)

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/PropertyValue.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/PropertyValues.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/BeanReference.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/BeanDefinition.java`

- [ ] **Step 1: Write unit test**

Create `src/test/java/com/minispring/unit/BeanDefinitionTest.java`:

```java
package com.minispring.unit;

import com.minispring.beans.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BeanDefinitionTest {

    @Test
    void beanDefinitionShouldStoreBeanClassAndScope() {
        BeanDefinition bd = new BeanDefinition(String.class);
        assertEquals(String.class, bd.getBeanClass());
        assertEquals("singleton", bd.getScope());
    }

    @Test
    void beanDefinitionShouldDefaultToSingleton() {
        BeanDefinition bd = new BeanDefinition(String.class);
        assertTrue(bd.isSingleton());
        assertFalse(bd.isPrototype());
    }

    @Test
    void beanDefinitionScopePrototype() {
        BeanDefinition bd = new BeanDefinition(String.class);
        bd.setScope("prototype");
        assertTrue(bd.isPrototype());
        assertFalse(bd.isSingleton());
    }

    @Test
    void beanDefinitionShouldSupportInitDestroyMethods() {
        BeanDefinition bd = new BeanDefinition(String.class);
        bd.setInitMethodName("init");
        bd.setDestroyMethodName("cleanup");
        assertEquals("init", bd.getInitMethodName());
        assertEquals("cleanup", bd.getDestroyMethodName());
    }

    @Test
    void propertyValueShouldStoreKeyAndValue() {
        PropertyValue pv = new PropertyValue("name", "test");
        assertEquals("name", pv.getName());
        assertEquals("test", pv.getValue());
    }

    @Test
    void propertyValuesShouldSupportAddAndGet() {
        PropertyValues pvs = new PropertyValues();
        pvs.addPropertyValue(new PropertyValue("name", "test"));
        pvs.addPropertyValue(new PropertyValue("age", 18));
        assertNotNull(pvs.getPropertyValue("name"));
        assertNotNull(pvs.getPropertyValue("age"));
        assertNull(pvs.getPropertyValue("missing"));
        assertEquals(2, pvs.getPropertyValues().length);
    }

    @Test
    void beanReferenceShouldStoreReferencedBeanName() {
        BeanReference ref = new BeanReference("userService");
        assertEquals("userService", ref.getBeanName());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=BeanDefinitionTest
```
Expected: FAIL

- [ ] **Step 3: Create PropertyValue**

```java
package com.minispring.beans;

public class PropertyValue {

    private final String name;
    private final Object value;

    public PropertyValue(String name, Object value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public Object getValue() {
        return value;
    }
}
```

- [ ] **Step 4: Create PropertyValues**

```java
package com.minispring.beans;

import java.util.ArrayList;
import java.util.List;

public class PropertyValues {

    private final List<PropertyValue> propertyValueList = new ArrayList<>();

    public void addPropertyValue(PropertyValue pv) {
        propertyValueList.removeIf(existing -> existing.getName().equals(pv.getName()));
        propertyValueList.add(pv);
    }

    public PropertyValue[] getPropertyValues() {
        return propertyValueList.toArray(new PropertyValue[0]);
    }

    public PropertyValue getPropertyValue(String propertyName) {
        for (PropertyValue pv : propertyValueList) {
            if (pv.getName().equals(propertyName)) {
                return pv;
            }
        }
        return null;
    }

    public boolean isEmpty() {
        return propertyValueList.isEmpty();
    }
}
```

- [ ] **Step 5: Create BeanReference**

```java
package com.minispring.beans;

public class BeanReference {

    private final String beanName;

    public BeanReference(String beanName) {
        this.beanName = beanName;
    }

    public String getBeanName() {
        return beanName;
    }
}
```

- [ ] **Step 6: Create BeanDefinition**

```java
package com.minispring.beans;

public class BeanDefinition {

    public static final String SCOPE_SINGLETON = "singleton";
    public static final String SCOPE_PROTOTYPE = "prototype";

    private final Class<?> beanClass;
    private String scope = SCOPE_SINGLETON;
    private String initMethodName;
    private String destroyMethodName;
    private PropertyValues propertyValues;
    private boolean lazyInit = false;

    public BeanDefinition(Class<?> beanClass) {
        this.beanClass = beanClass;
    }

    public Class<?> getBeanClass() {
        return beanClass;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public boolean isSingleton() {
        return SCOPE_SINGLETON.equals(scope);
    }

    public boolean isPrototype() {
        return SCOPE_PROTOTYPE.equals(scope);
    }

    public String getInitMethodName() {
        return initMethodName;
    }

    public void setInitMethodName(String initMethodName) {
        this.initMethodName = initMethodName;
    }

    public String getDestroyMethodName() {
        return destroyMethodName;
    }

    public void setDestroyMethodName(String destroyMethodName) {
        this.destroyMethodName = destroyMethodName;
    }

    public PropertyValues getPropertyValues() {
        return propertyValues;
    }

    public void setPropertyValues(PropertyValues propertyValues) {
        this.propertyValues = propertyValues;
    }

    public boolean isLazyInit() {
        return lazyInit;
    }

    public void setLazyInit(boolean lazyInit) {
        this.lazyInit = lazyInit;
    }
}
```

- [ ] **Step 7: Run test to verify it passes**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=BeanDefinitionTest
```
Expected: PASS (7/7)

- [ ] **Step 8: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/beans/ src/test/java/com/minispring/unit/BeanDefinitionTest.java && git commit -m "feat: add BeanDefinition, PropertyValue, BeanReference"
```

---

### Task 5: Core Interfaces (BeanFactory, SingletonBeanRegistry)

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/core/BeanFactory.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/core/SingletonBeanRegistry.java`

- [ ] **Step 1: Create BeanFactory interface**

```java
package com.minispring.core;

public interface BeanFactory {

    Object getBean(String name);

    <T> T getBean(String name, Class<T> requiredType);

    <T> T getBean(Class<T> requiredType);

    boolean containsBean(String name);
}
```

- [ ] **Step 2: Create SingletonBeanRegistry interface**

```java
package com.minispring.core;

public interface SingletonBeanRegistry {

    void registerSingleton(String beanName, Object singletonObject);

    Object getSingleton(String beanName);

    boolean containsSingleton(String beanName);
}
```

- [ ] **Step 3: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/core/ && git commit -m "feat: add BeanFactory and SingletonBeanRegistry interfaces"
```

---

### Task 6: DefaultSingletonBeanRegistry

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/core/DefaultSingletonBeanRegistry.java`

- [ ] **Step 1: Write unit test**

Create `src/test/java/com/minispring/unit/SingletonRegistryTest.java`:

```java
package com.minispring.unit;

import com.minispring.core.DefaultSingletonBeanRegistry;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SingletonRegistryTest {

    @Test
    void shouldRegisterAndRetrieveSingleton() {
        DefaultSingletonBeanRegistry registry = new DefaultSingletonBeanRegistry();
        Object bean = new Object();
        registry.registerSingleton("test", bean);
        assertTrue(registry.containsSingleton("test"));
        assertSame(bean, registry.getSingleton("test"));
    }

    @Test
    void shouldReturnNullForMissingSingleton() {
        DefaultSingletonBeanRegistry registry = new DefaultSingletonBeanRegistry();
        assertNull(registry.getSingleton("missing"));
        assertFalse(registry.containsSingleton("missing"));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=SingletonRegistryTest
```
Expected: FAIL

- [ ] **Step 3: Create DefaultSingletonBeanRegistry**

```java
package com.minispring.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultSingletonBeanRegistry implements SingletonBeanRegistry {

    private final Map<String, Object> singletonObjects = new ConcurrentHashMap<>(64);

    @Override
    public void registerSingleton(String beanName, Object singletonObject) {
        singletonObjects.put(beanName, singletonObject);
    }

    @Override
    public Object getSingleton(String beanName) {
        return singletonObjects.get(beanName);
    }

    @Override
    public boolean containsSingleton(String beanName) {
        return singletonObjects.containsKey(beanName);
    }

    protected void removeSingleton(String beanName) {
        singletonObjects.remove(beanName);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=SingletonRegistryTest
```
Expected: PASS (2/2)

- [ ] **Step 5: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/core/DefaultSingletonBeanRegistry.java src/test/java/com/minispring/unit/SingletonRegistryTest.java && git commit -m "feat: implement DefaultSingletonBeanRegistry with ConcurrentHashMap"
```

---

### Task 7: BeanPostProcessor Interface

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/beans/factory/BeanPostProcessor.java`

- [ ] **Step 1: Create BeanPostProcessor interface**

```java
package com.minispring.beans.factory;

public interface BeanPostProcessor {

    default Object postProcessBeforeInitialization(Object bean, String beanName) {
        return bean;
    }

    default Object postProcessAfterInitialization(Object bean, String beanName) {
        return bean;
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/claude/mini_spring && mkdir -p src/main/java/com/minispring/beans/factory && git add src/main/java/com/minispring/beans/factory/BeanPostProcessor.java && git commit -m "feat: add BeanPostProcessor interface"
```

---

### Task 8: AbstractBeanFactory

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/core/AbstractBeanFactory.java`

- [ ] **Step 1: Create AbstractBeanFactory**

```java
package com.minispring.core;

import com.minispring.beans.BeansException;
import com.minispring.beans.NoSuchBeanDefinitionException;
import com.minispring.beans.BeanDefinition;
import com.minispring.beans.factory.BeanPostProcessor;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class AbstractBeanFactory extends DefaultSingletonBeanRegistry implements BeanFactory {

    private final List<BeanPostProcessor> beanPostProcessors = new CopyOnWriteArrayList<>();

    public abstract BeanDefinition getBeanDefinition(String beanName);

    protected abstract Object createBean(String beanName, BeanDefinition bd);

    @Override
    public Object getBean(String name) {
        return doGetBean(name);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getBean(String name, Class<T> requiredType) {
        Object bean = getBean(name);
        if (!requiredType.isInstance(bean)) {
            throw new BeansException("Bean named '" + name + "' is not of required type " + requiredType.getName());
        }
        return (T) bean;
    }

    @Override
    public <T> T getBean(Class<T> requiredType) {
        // Find by type: scan all registered bean definitions
        String[] beanNames = getBeanDefinitionNames();
        for (String beanName : beanNames) {
            BeanDefinition bd = getBeanDefinition(beanName);
            if (requiredType.isAssignableFrom(bd.getBeanClass())) {
                return getBean(beanName, requiredType);
            }
        }
        throw new NoSuchBeanDefinitionException(requiredType.getName());
    }

    @Override
    public boolean containsBean(String name) {
        return containsSingleton(name) || getBeanDefinition(name) != null;
    }

    protected abstract String[] getBeanDefinitionNames();

    // Template method for getBean
    protected Object doGetBean(String name) {
        Object sharedInstance = getSingleton(name);
        if (sharedInstance != null) {
            return sharedInstance;
        }

        BeanDefinition bd = getBeanDefinition(name);
        if (bd == null) {
            throw new NoSuchBeanDefinitionException(name);
        }

        if (bd.isSingleton()) {
            Object singleton = createBean(name, bd);
            registerSingleton(name, singleton);
            return singleton;
        } else {
            return createBean(name, bd);
        }
    }

    public void addBeanPostProcessor(BeanPostProcessor processor) {
        beanPostProcessors.remove(processor);
        beanPostProcessors.add(processor);
    }

    public List<BeanPostProcessor> getBeanPostProcessors() {
        return beanPostProcessors;
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/core/AbstractBeanFactory.java && git commit -m "feat: implement AbstractBeanFactory with template method pattern"
```

---

### Task 9: AbstractAutowireCapableBeanFactory

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/core/AbstractAutowireCapableBeanFactory.java`

- [ ] **Step 1: Create AbstractAutowireCapableBeanFactory**

```java
package com.minispring.core;

import com.minispring.beans.*;
import com.minispring.beans.factory.BeanPostProcessor;
import com.minispring.stereotype.Autowired;
import com.minispring.stereotype.Qualifier;
import com.minispring.stereotype.Value;
import com.minispring.stereotype.PostConstruct;
import com.minispring.stereotype.PreDestroy;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractAutowireCapableBeanFactory extends AbstractBeanFactory {

    private final Map<String, BeanDefinition> beanDefinitionMap = new ConcurrentHashMap<>(64);
    private final Set<String> singletonsCurrentlyInCreation = Collections.newSetFromMap(new ConcurrentHashMap<>());

    public void registerBeanDefinition(String beanName, BeanDefinition bd) {
        beanDefinitionMap.put(beanName, bd);
    }

    @Override
    public BeanDefinition getBeanDefinition(String beanName) {
        return beanDefinitionMap.get(beanName);
    }

    @Override
    protected String[] getBeanDefinitionNames() {
        return beanDefinitionMap.keySet().toArray(new String[0]);
    }

    public Map<String, BeanDefinition> getBeanDefinitionMap() {
        return beanDefinitionMap;
    }

    @Override
    protected Object createBean(String beanName, BeanDefinition bd) {
        if (singletonsCurrentlyInCreation.contains(beanName)) {
            throw new CircularDependencyException(beanName, String.join(",", singletonsCurrentlyInCreation));
        }
        singletonsCurrentlyInCreation.add(beanName);

        try {
            Object instance = createBeanInstance(bd);
            populateBean(beanName, bd, instance);
            instance = initializeBean(beanName, instance, bd);
            return instance;
        } catch (BeansException e) {
            throw e;
        } catch (Exception e) {
            throw new BeanCreationException(beanName, e);
        } finally {
            singletonsCurrentlyInCreation.remove(beanName);
        }
    }

    // Sub-step: instantiation
    protected Object createBeanInstance(BeanDefinition bd) throws Exception {
        Class<?> beanClass = bd.getBeanClass();
        // Find @Autowired constructor, or default no-arg
        Constructor<?>[] constructors = beanClass.getDeclaredConstructors();
        Constructor<?> autowiredConstructor = null;
        for (Constructor<?> ctor : constructors) {
            if (ctor.isAnnotationPresent(Autowired.class)) {
                autowiredConstructor = ctor;
                break;
            }
        }
        if (autowiredConstructor != null) {
            return instantiateWithConstructor(autowiredConstructor);
        }
        // Use no-arg constructor
        return beanClass.getDeclaredConstructor().newInstance();
    }

    private Object instantiateWithConstructor(Constructor<?> ctor) throws Exception {
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            args[i] = getBean(paramTypes[i]);
        }
        return ctor.newInstance(args);
    }

    // Sub-step: populate properties (will be enhanced later)
    protected void populateBean(String beanName, BeanDefinition bd, Object instance) throws Exception {
        applyFieldAutowired(beanName, instance);
        applyFieldValue(instance);
    }

    private void applyFieldAutowired(String beanName, Object instance) throws Exception {
        Class<?> clazz = instance.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Autowired.class)) {
                field.setAccessible(true);
                Object dependency;
                Qualifier qualifier = field.getAnnotation(Qualifier.class);
                if (qualifier != null && !qualifier.value().isEmpty()) {
                    dependency = getBean(qualifier.value());
                } else {
                    try {
                        dependency = getBean(field.getType());
                    } catch (NoSuchBeanDefinitionException e) {
                        // Fallback: try by field name
                        dependency = getBean(field.getName());
                    }
                }
                field.set(instance, dependency);
            }
        }
    }

    private void applyFieldValue(Object instance) throws Exception {
        Class<?> clazz = instance.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Value.class)) {
                field.setAccessible(true);
                Value valueAnn = field.getAnnotation(Value.class);
                String placeholder = valueAnn.value(); // ${property.key}
                String resolved = resolvePlaceholder(placeholder);
                Object convertedValue = convertValueIfNeeded(field.getType(), resolved);
                field.set(instance, convertedValue);
            }
        }
    }

    protected String resolvePlaceholder(String placeholder) {
        if (placeholder.startsWith("${") && placeholder.endsWith("}")) {
            String key = placeholder.substring(2, placeholder.length() - 1);
            // Will be overridden in context that has properties
            return getProperty(key);
        }
        return placeholder;
    }

    protected String getProperty(String key) {
        // Default: no properties; subclasses override
        return null;
    }

    private Object convertValueIfNeeded(Class<?> type, String value) {
        if (type == String.class) return value;
        if (type == int.class || type == Integer.class) return Integer.parseInt(value);
        if (type == long.class || type == Long.class) return Long.parseLong(value);
        if (type == boolean.class || type == Boolean.class) return Boolean.parseBoolean(value);
        if (type == double.class || type == Double.class) return Double.parseDouble(value);
        return value;
    }

    // Sub-step: initialize
    protected Object initializeBean(String beanName, Object instance, BeanDefinition bd) throws Exception {
        // 1. BeanPostProcessor before
        for (BeanPostProcessor processor : getBeanPostProcessors()) {
            instance = processor.postProcessBeforeInitialization(instance, beanName);
        }

        // 2. @PostConstruct
        invokeInitMethod(instance, bd);

        // 3. BeanPostProcessor after (AOP proxy creation here)
        for (BeanPostProcessor processor : getBeanPostProcessors()) {
            instance = processor.postProcessAfterInitialization(instance, beanName);
        }

        return instance;
    }

    protected void invokeInitMethod(Object instance, BeanDefinition bd) throws Exception {
        Class<?> clazz = instance.getClass();
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(PostConstruct.class)) {
                method.setAccessible(true);
                method.invoke(instance);
            }
        }
    }

    /**
     * Invoke @PreDestroy methods on a bean during container shutdown.
     */
    public void invokeDestroyMethods(Object instance, String beanName) {
        Class<?> clazz = instance.getClass();
        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(PreDestroy.class)) {
                try {
                    method.setAccessible(true);
                    method.invoke(instance);
                } catch (Exception e) {
                    // Log and continue
                    System.err.println("Error invoking @PreDestroy on " + beanName + ": " + e.getMessage());
                }
            }
        }
    }

    protected Set<String> getSingletonsCurrentlyInCreation() {
        return singletonsCurrentlyInCreation;
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/core/AbstractAutowireCapableBeanFactory.java && git commit -m "feat: implement AbstractAutowireCapableBeanFactory with createBean lifecycle"
```

---

### Task 10: ClassPathBeanDefinitionScanner

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/context/ClassPathBeanDefinitionScanner.java`

- [ ] **Step 1: Create ClassPathBeanDefinitionScanner**

```java
package com.minispring.context;

import com.minispring.beans.BeanDefinition;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.Configuration;
import com.minispring.stereotype.Scope;
import com.minispring.stereotype.Conditional;
import com.minispring.stereotype.Condition;

import java.io.File;
import java.net.URI;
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
                // IDE / filesystem
                File dir = new File(resource.toURI());
                scanDirectory(dir, packageName, definitions);
            } else if ("jar".equals(protocol)) {
                // Run from JAR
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
                Condition condition = conditional.value().getDeclaredConstructor().newInstance();
                return !condition.matches();
            } catch (Exception e) {
                return true; // skip if condition can't be instantiated
            }
        }
        return false;
    }

    public static String determineBeanName(Class<?> clazz) {
        // Check @Component value first
        Component comp = clazz.getAnnotation(Component.class);
        if (comp != null && !comp.value().isEmpty()) {
            return comp.value();
        }
        Configuration config = clazz.getAnnotation(Configuration.class);
        if (config != null && !config.value().isEmpty()) {
            return config.value();
        }
        // Default: simple class name with lowercase first char
        String simpleName = clazz.getSimpleName();
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/context/ClassPathBeanDefinitionScanner.java && git commit -m "feat: implement ClassPathBeanDefinitionScanner with JAR support"
```

---

### Task 11: ApplicationContext Hierarchy

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/context/ApplicationContext.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/context/ConfigurableApplicationContext.java`

- [ ] **Step 1: Create ApplicationContext interface**

```java
package com.minispring.context;

import com.minispring.core.BeanFactory;

public interface ApplicationContext extends BeanFactory {

    String getApplicationName();

    long getStartupDate();
}
```

- [ ] **Step 2: Create ConfigurableApplicationContext interface**

```java
package com.minispring.context;

public interface ConfigurableApplicationContext extends ApplicationContext {

    void refresh();

    void close();

    void registerShutdownHook();
}
```

- [ ] **Step 3: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/context/ && git commit -m "feat: add ApplicationContext and ConfigurableApplicationContext interfaces"
```

---

### Task 12: AbstractApplicationContext

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/context/AbstractApplicationContext.java`

- [ ] **Step 1: Create AbstractApplicationContext**

```java
package com.minispring.context;

import com.minispring.beans.BeanDefinition;
import com.minispring.beans.BeansException;
import com.minispring.beans.factory.BeanPostProcessor;
import com.minispring.core.AbstractAutowireCapableBeanFactory;
import com.minispring.stereotype.Bean;
import com.minispring.stereotype.Configuration;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Properties;

public abstract class AbstractApplicationContext implements ConfigurableApplicationContext {

    protected AbstractAutowireCapableBeanFactory beanFactory;
    protected Properties properties = new Properties();
    private long startupDate;
    private boolean active = false;
    private boolean closed = false;

    public AbstractApplicationContext() {
        this.beanFactory = createBeanFactory();
    }

    protected abstract AbstractAutowireCapableBeanFactory createBeanFactory();

    @Override
    public void refresh() {
        prepareRefresh();
        obtainFreshBeanFactory();
        invokeBeanFactoryPostProcessors();
        registerBeanPostProcessors();
        finishBeanFactoryInitialization();
    }

    protected void prepareRefresh() {
        this.startupDate = System.currentTimeMillis();
        System.out.println("[MiniSpring] Refreshing ApplicationContext...");
    }

    protected void obtainFreshBeanFactory() {
        Map<String, BeanDefinition> definitions = loadBeanDefinitions();
        for (Map.Entry<String, BeanDefinition> entry : definitions.entrySet()) {
            beanFactory.registerBeanDefinition(entry.getKey(), entry.getValue());
        }
        System.out.println("[MiniSpring] Loaded " + definitions.size() + " bean definitions");
    }

    protected abstract Map<String, BeanDefinition> loadBeanDefinitions();

    /**
     * Process @Configuration classes: register @Bean methods as bean definitions.
     */
    protected void invokeBeanFactoryPostProcessors() {
        String[] beanNames = beanFactory.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
            Class<?> clazz = bd.getBeanClass();
            if (clazz.isAnnotationPresent(Configuration.class)) {
                processConfigurationClass(clazz);
            }
        }
    }

    private void processConfigurationClass(Class<?> configClass) {
        for (Method method : configClass.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Bean.class)) {
                Bean beanAnnotation = method.getAnnotation(Bean.class);
                String beanName = beanAnnotation.value().isEmpty()
                        ? method.getName()
                        : beanAnnotation.value();
                BeanDefinition bd = new BeanDefinition(method.getReturnType());
                bd.setInitMethodName(method.getName());
                // Mark as needing factory method invocation
                bd.setPropertyValues(new com.minispring.beans.PropertyValues());
                beanFactory.registerBeanDefinition(beanName, bd);
            }
        }
    }

    protected void registerBeanPostProcessors() {
        // Find and instantiate BeanPostProcessors
        String[] beanNames = beanFactory.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
            if (BeanPostProcessor.class.isAssignableFrom(bd.getBeanClass())) {
                try {
                    BeanPostProcessor processor = (BeanPostProcessor) bd.getBeanClass().getDeclaredConstructor().newInstance();
                    beanFactory.addBeanPostProcessor(processor);
                } catch (Exception e) {
                    throw new BeansException("Failed to register BeanPostProcessor: " + beanName, e);
                }
            }
        }
    }

    protected void finishBeanFactoryInitialization() {
        // Instantiate all non-lazy singleton beans
        String[] beanNames = beanFactory.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
            if (bd.isSingleton() && !bd.isLazyInit()
                    && !BeanPostProcessor.class.isAssignableFrom(bd.getBeanClass())) {
                getBean(beanName);
            }
        }
        this.active = true;
        System.out.println("[MiniSpring] ApplicationContext started in " + (System.currentTimeMillis() - startupDate) + "ms");
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        System.out.println("[MiniSpring] Closing ApplicationContext...");
        // Destroy singleton beans
        for (String beanName : beanFactory.getBeanDefinitionNames()) {
            Object instance = beanFactory.getSingleton(beanName);
            if (instance != null) {
                beanFactory.invokeDestroyMethods(instance, beanName);
            }
        }
        this.active = false;
    }

    @Override
    public void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(this::close));
    }

    // BeanFactory delegation
    @Override
    public Object getBean(String name) {
        return beanFactory.getBean(name);
    }

    @Override
    public <T> T getBean(String name, Class<T> requiredType) {
        return beanFactory.getBean(name, requiredType);
    }

    @Override
    public <T> T getBean(Class<T> requiredType) {
        return beanFactory.getBean(requiredType);
    }

    @Override
    public boolean containsBean(String name) {
        return beanFactory.containsBean(name);
    }

    @Override
    public String getApplicationName() {
        return getClass().getSimpleName();
    }

    @Override
    public long getStartupDate() {
        return startupDate;
    }

    public boolean isActive() {
        return active;
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/context/AbstractApplicationContext.java && git commit -m "feat: implement AbstractApplicationContext with refresh() template method"
```

---

### Task 13: AnnotationConfigApplicationContext

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/context/AnnotationConfigApplicationContext.java`

- [ ] **Step 1: Create AnnotationConfigApplicationContext**

```java
package com.minispring.context;

import com.minispring.beans.BeanDefinition;
import com.minispring.core.AbstractAutowireCapableBeanFactory;

import java.util.Map;
import java.util.Properties;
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
```

- [ ] **Step 2: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/context/AnnotationConfigApplicationContext.java && git commit -m "feat: implement AnnotationConfigApplicationContext as container entry point"
```

---

### Task 14: Integration Smoke Test (First end-to-end test)

**Files:**
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/integration/SmokeTest.java`

- [ ] **Step 1: Create test beans and smoke test**

Create `src/test/java/com/minispring/integration/SmokeTest.java`:

```java
package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.Autowired;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Component
class GreetingService {
    public String greet() { return "Hello from Mini Spring!"; }
}

@Component
class GreetingController {
    @Autowired
    private GreetingService greetingService;
    public String handle() { return greetingService.greet(); }
}

class SmokeTest {

    @Test
    void shouldBootContainerAndInjectDependency() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        GreetingController controller = ctx.getBean(GreetingController.class);
        assertNotNull(controller);
        assertEquals("Hello from Mini Spring!", controller.handle());

        // Verify singleton: same instance
        GreetingController controller2 = ctx.getBean(GreetingController.class);
        assertSame(controller, controller2);

        ctx.close();
    }
}
```

- [ ] **Step 2: Run smoke test**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=SmokeTest
```
Expected: PASS — container boots, injects dependency, returns greeting

- [ ] **Step 3: Commit**

```bash
cd E:/claude/mini_spring && git add src/test/java/com/minispring/integration/SmokeTest.java && git commit -m "test: add integration smoke test for IoC + DI"
```

---

### Task 15: @Qualifier and Constructor Injection Tests

**Files:**
- Modify: `E:/claude/mini_spring/src/main/java/com/minispring/core/AbstractAutowireCapableBeanFactory.java` (enhance DI logic)
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/integration/DependencyInjectionTest.java`

- [ ] **Step 1: Write DI integration test**

Create `src/test/java/com/minispring/integration/DependencyInjectionTest.java`:

```java
package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

interface PaymentService {
    String pay();
}

@Component("alipay")
class AlipayService implements PaymentService {
    public String pay() { return "Alipay"; }
}

@Component("wechat")
class WechatPayService implements PaymentService {
    public String pay() { return "WeChat"; }
}

@Component
class PaymentController {
    @Autowired
    @Qualifier("alipay")
    private PaymentService paymentService;

    public String checkout() { return paymentService.pay(); }

    // Constructor injection
    private final GreetingService greetingService;

    @Autowired
    public PaymentController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }
}

class DependencyInjectionTest {

    @Test
    void qualifierShouldSelectCorrectBean() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        PaymentController controller = ctx.getBean(PaymentController.class);
        assertEquals("Alipay", controller.checkout());

        ctx.close();
    }
}
```

- [ ] **Step 2: Run test**

Note: GreetingService is moved to a shared location. We'll place it under `com.minispring.integration.common`.

Let me restructure — the smoke test and DI test share `GreetingService`. We'll fix imports in Task 14 if needed.

For now, ensure both test classes are in the same package `com.minispring.integration`, so `GreetingService` is accessible.

- [ ] **Step 3: Ensure GreetingService is accessible**

The `SmokeTest.java` already defines `GreetingService` in `com.minispring.integration`. The DI test is in the same package, so it can reference it. No change needed.

```bash
cd E:/claude/mini_spring && mvn test -Dtest=DependencyInjectionTest
```
Expected: PASS

- [ ] **Step 4: Commit**

```bash
cd E:/claude/mini_spring && git add src/test/java/com/minispring/integration/DependencyInjectionTest.java && git commit -m "test: add @Qualifier and constructor injection integration test"
```

---

### Task 16: @Value and Properties

**Files:**
- Create: `E:/claude/mini_spring/src/test/resources/application.properties`

- [ ] **Step 1: Create test properties file**

Create `src/test/resources/application.properties`:

```properties
app.name=MiniSpring
app.version=1.0.0
app.max-size=100
app.enabled=true
```

- [ ] **Step 2: Write @Value integration test**

Create `src/test/java/com/minispring/integration/ValueInjectionTest.java`:

```java
package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.Value;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Component
class AppInfo {
    @Value("${app.name}")
    private String name;

    @Value("${app.version}")
    private String version;

    @Value("${app.max-size}")
    private int maxSize;

    public String getName() { return name; }
    public String getVersion() { return version; }
    public int getMaxSize() { return maxSize; }
}

class ValueInjectionTest {

    @Test
    void shouldInjectPropertyValues() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        AppInfo info = ctx.getBean(AppInfo.class);
        assertEquals("MiniSpring", info.getName());
        assertEquals("1.0.0", info.getVersion());
        assertEquals(100, info.getMaxSize());

        ctx.close();
    }
}
```

- [ ] **Step 3: Run test**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=ValueInjectionTest
```
Expected: PASS

- [ ] **Step 4: Commit**

```bash
cd E:/claude/mini_spring && git add src/test/resources/ src/test/java/com/minispring/integration/ValueInjectionTest.java && git commit -m "feat: support @Value property injection"
```

---

### Task 17: @PostConstruct and @PreDestroy

**Files:**
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/integration/LifecycleTest.java`

- [ ] **Step 1: Write lifecycle integration test**

```java
package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.PostConstruct;
import com.minispring.stereotype.PreDestroy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Component
class LifecycleBean {
    private boolean initialized = false;
    private boolean destroyed = false;

    @PostConstruct
    void init() {
        initialized = true;
    }

    @PreDestroy
    void cleanup() {
        destroyed = true;
    }

    boolean isInitialized() { return initialized; }
    boolean isDestroyed() { return destroyed; }
}

class LifecycleTest {

    @Test
    void shouldInvokePostConstruct() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        LifecycleBean bean = ctx.getBean(LifecycleBean.class);
        assertTrue(bean.isInitialized());
        assertFalse(bean.isDestroyed());

        ctx.close();
        assertTrue(bean.isDestroyed());
    }
}
```

- [ ] **Step 2: Run test**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=LifecycleTest
```
Expected: PASS

- [ ] **Step 3: Commit**

```bash
cd E:/claude/mini_spring && git add src/test/java/com/minispring/integration/LifecycleTest.java && git commit -m "test: verify @PostConstruct and @PreDestroy lifecycle callbacks"
```

---

### Task 18: @Scope (Prototype) and @Configuration + @Bean

**Files:**
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/integration/ScopeAndConfigTest.java`

- [ ] **Step 1: Write scope and config test**

```java
package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@Component
@Scope("prototype")
class PrototypeBean {
}

@Configuration
class TestConfig {
    @Bean
    public String appTitle() {
        return "Mini Spring via @Bean";
    }
}

class ScopeAndConfigTest {

    @Test
    void prototypeShouldCreateNewInstanceEachTime() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        PrototypeBean b1 = ctx.getBean(PrototypeBean.class);
        PrototypeBean b2 = ctx.getBean(PrototypeBean.class);
        assertNotSame(b1, b2);

        ctx.close();
    }

    @Test
    void configurationBeanShouldBeRegistered() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        String title = ctx.getBean("appTitle", String.class);
        assertEquals("Mini Spring via @Bean", title);

        ctx.close();
    }
}
```

- [ ] **Step 2: Enhance @Bean processing**

The current `processConfigurationClass` in `AbstractApplicationContext` needs to actually invoke the @Bean method and register the result. Update `AbstractApplicationContext.invokeBeanFactoryPostProcessors()`.

Modify `AbstractApplicationContext.processConfigurationClass()` to also handle @Conditional on methods:

Read the current file first, then update.

Actually, looking at the current implementation, `processConfigurationClass` just registers a BeanDefinition for the return type but doesn't link it to the factory method. We need a different approach — store the factory method reference in the BeanDefinition, and during bean creation, invoke the config class's @Bean method.

Let me enhance the approach in the plan. The `BeanDefinition` needs a way to reference:
1. Normal class-based beans (instantiate via constructor)
2. Factory-method-based beans (invoke @Bean method on @Configuration instance)

Let me add a `factoryBeanName` and `factoryMethodName` to `BeanDefinition`.

Updated implementation for BeanDefinition:

```java
// Add to BeanDefinition:
private String factoryBeanName;
private String factoryMethodName;

public String getFactoryBeanName() { return factoryBeanName; }
public void setFactoryBeanName(String factoryBeanName) { this.factoryBeanName = factoryBeanName; }
public String getFactoryMethodName() { return factoryMethodName; }
public void setFactoryMethodName(String factoryMethodName) { this.factoryMethodName = factoryMethodName; }
```

And in `AbstractAutowireCapableBeanFactory.createBeanInstance()`:

```java
protected Object createBeanInstance(BeanDefinition bd) throws Exception {
    // If it's a @Bean method produced bean
    if (bd.getFactoryMethodName() != null) {
        Object configInstance = getBean(bd.getFactoryBeanName());
        Method factoryMethod = configInstance.getClass().getMethod(bd.getFactoryMethodName());
        return factoryMethod.invoke(configInstance);
    }
    // ... existing constructor logic
}
```

And in `AbstractApplicationContext.processConfigurationClass()`:

```java
private void processConfigurationClass(Class<?> configClass) {
    for (Method method : configClass.getDeclaredMethods()) {
        if (method.isAnnotationPresent(Bean.class)) {
            Bean beanAnnotation = method.getAnnotation(Bean.class);
            String beanName = beanAnnotation.value().isEmpty()
                    ? method.getName()
                    : beanAnnotation.value();
            BeanDefinition bd = new BeanDefinition(method.getReturnType());
            bd.setFactoryBeanName(determineBeanName(configClass));
            bd.setFactoryMethodName(method.getName());
            if (method.isAnnotationPresent(Scope.class)) {
                bd.setScope(method.getAnnotation(Scope.class).value());
            }
            // Handle @Conditional on @Bean method
            if (method.isAnnotationPresent(Conditional.class)) {
                Conditional cond = method.getAnnotation(Conditional.class);
                try {
                    Condition condition = cond.value().getDeclaredConstructor().newInstance();
                    if (!condition.matches()) return;
                } catch (Exception e) { return; }
            }
            beanFactory.registerBeanDefinition(beanName, bd);
        }
    }
}
```

This is complex for inline plan editing. Let me handle this properly in the plan — I'll list the specific changes.

- [ ] **Step 2: Enhance BeanDefinition for @Bean factory method support**

Add fields to `BeanDefinition.java`:

```java
// After the existing fields, add:
private String factoryBeanName;
private String factoryMethodName;

// Add getters/setters:
public String getFactoryBeanName() { return factoryBeanName; }
public void setFactoryBeanName(String factoryBeanName) { this.factoryBeanName = factoryBeanName; }
public String getFactoryMethodName() { return factoryMethodName; }
public void setFactoryMethodName(String factoryMethodName) { this.factoryMethodName = factoryMethodName; }
```

- [ ] **Step 3: Update AbstractAutowireCapableBeanFactory.createBeanInstance()**

Replace the method with version that handles @Bean factory methods:

```java
protected Object createBeanInstance(BeanDefinition bd) throws Exception {
    // @Bean factory method
    if (bd.getFactoryMethodName() != null) {
        Object configInstance = getBean(bd.getFactoryBeanName());
        Method factoryMethod = configInstance.getClass().getDeclaredMethod(bd.getFactoryMethodName());
        factoryMethod.setAccessible(true);
        return factoryMethod.invoke(configInstance);
    }
    // Standard constructor instantiation
    Class<?> beanClass = bd.getBeanClass();
    Constructor<?>[] constructors = beanClass.getDeclaredConstructors();
    Constructor<?> autowiredConstructor = null;
    for (Constructor<?> ctor : constructors) {
        if (ctor.isAnnotationPresent(Autowired.class)) {
            autowiredConstructor = ctor;
            break;
        }
    }
    if (autowiredConstructor != null) {
        return instantiateWithConstructor(autowiredConstructor);
    }
    return beanClass.getDeclaredConstructor().newInstance();
}
```

- [ ] **Step 4: Update processConfigurationClass()**

Replace the method in `AbstractApplicationContext`:

```java
private void processConfigurationClass(Class<?> configClass) {
    String configBeanName = ClassPathBeanDefinitionScanner.determineBeanName(configClass);
    for (Method method : configClass.getDeclaredMethods()) {
        if (method.isAnnotationPresent(Bean.class)) {
            Bean beanAnnotation = method.getAnnotation(Bean.class);
            String beanName = beanAnnotation.value().isEmpty()
                    ? method.getName()
                    : beanAnnotation.value();
            // Check @Conditional on method
            if (method.isAnnotationPresent(Conditional.class)) {
                Conditional cond = method.getAnnotation(Conditional.class);
                try {
                    Condition condition = cond.value().getDeclaredConstructor().newInstance();
                    if (!condition.matches()) continue;
                } catch (Exception e) { continue; }
            }
            BeanDefinition bd = new BeanDefinition(method.getReturnType());
            bd.setFactoryBeanName(configBeanName);
            bd.setFactoryMethodName(method.getName());
            if (method.isAnnotationPresent(Scope.class)) {
                bd.setScope(method.getAnnotation(Scope.class).value());
            }
            beanFactory.registerBeanDefinition(beanName, bd);
        }
    }
}
```

- [ ] **Step 5: Run the scope and config test**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=ScopeAndConfigTest
```
Expected: PASS (2/2)

- [ ] **Step 6: Commit**

```bash
cd E:/claude/mini_spring && git add -A && git commit -m "feat: support @Scope(prototype) and @Configuration + @Bean with factory method"
```

---

### Task 19: @Conditional

**Files:**
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/integration/ConditionalTest.java`

- [ ] **Step 1: Write conditional test**

```java
package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.*;
import com.minispring.beans.NoSuchBeanDefinitionException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AlwaysTrueCondition implements Condition {
    public boolean matches() { return true; }
}

class AlwaysFalseCondition implements Condition {
    public boolean matches() { return false; }
}

@Component
@Conditional(AlwaysTrueCondition.class)
class ConditionalTrueBean {
    public String value() { return "enabled"; }
}

@Component
@Conditional(AlwaysFalseCondition.class)
class ConditionalFalseBean {
    public String value() { return "disabled"; }
}

class ConditionalTest {

    @Test
    void shouldRegisterConditionalTrueBean() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        ConditionalTrueBean bean = ctx.getBean(ConditionalTrueBean.class);
        assertEquals("enabled", bean.value());

        ctx.close();
    }

    @Test
    void shouldSkipConditionalFalseBean() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        assertThrows(NoSuchBeanDefinitionException.class, () -> {
            ctx.getBean(ConditionalFalseBean.class);
        });

        ctx.close();
    }
}
```

- [ ] **Step 2: Run test**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=ConditionalTest
```
Expected: PASS (2/2)

- [ ] **Step 3: Commit**

```bash
cd E:/claude/mini_spring && git add src/test/java/com/minispring/integration/ConditionalTest.java && git commit -m "test: verify @Conditional bean registration"
```

---

### Task 20: AOP — Pointcut and AspectJExpressionPointcut

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/Pointcut.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/AspectJExpressionPointcut.java`

- [ ] **Step 1: Write unit test**

Create `src/test/java/com/minispring/unit/PointcutTest.java`:

```java
package com.minispring.unit;

import com.minispring.aop.AspectJExpressionPointcut;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

interface TestService {
    void doSomething();
    String getName();
}

class TestServiceImpl implements TestService {
    public void doSomething() {}
    public String getName() { return "test"; }
    public void extraMethod() {}
    public String fetchUser(int id) { return "user" + id; }
}

class PointcutTest {

    @Test
    void shouldMatchAllMethodsInPackage() throws Exception {
        AspectJExpressionPointcut pc = new AspectJExpressionPointcut(
            "execution(* com.minispring.unit.TestServiceImpl.*(..))");

        assertTrue(pc.matches(TestServiceImpl.class.getMethod("doSomething"), TestServiceImpl.class));
        assertTrue(pc.matches(TestServiceImpl.class.getMethod("getName"), TestServiceImpl.class));
        assertTrue(pc.matches(TestServiceImpl.class.getMethod("extraMethod"), TestServiceImpl.class));
    }

    @Test
    void shouldNotMatchMethodsOutsideExpression() throws Exception {
        AspectJExpressionPointcut pc = new AspectJExpressionPointcut(
            "execution(* com.minispring.unit.TestServiceImpl.do*(..))");

        assertTrue(pc.matches(TestServiceImpl.class.getMethod("doSomething"), TestServiceImpl.class));
        assertFalse(pc.matches(TestServiceImpl.class.getMethod("getName"), TestServiceImpl.class));
    }

    @Test
    void shouldMatchWildcardPackage() throws Exception {
        AspectJExpressionPointcut pc = new AspectJExpressionPointcut(
            "execution(* com.minispring..*(..))");

        assertTrue(pc.matches(TestServiceImpl.class.getMethod("doSomething"), TestServiceImpl.class));
    }

    @Test
    void shouldMatchSpecificReturnType() throws Exception {
        AspectJExpressionPointcut pc = new AspectJExpressionPointcut(
            "execution(String com.minispring.unit.TestServiceImpl.*(..))");

        assertTrue(pc.matches(TestServiceImpl.class.getMethod("getName"), TestServiceImpl.class));
        assertFalse(pc.matches(TestServiceImpl.class.getMethod("doSomething"), TestServiceImpl.class));
    }

    @Test
    void shouldMatchMethodWithParams() throws Exception {
        AspectJExpressionPointcut pc = new AspectJExpressionPointcut(
            "execution(* com.minispring.unit.TestServiceImpl.fetchUser(int))");

        assertTrue(pc.matches(TestServiceImpl.class.getMethod("fetchUser", int.class), TestServiceImpl.class));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=PointcutTest
```
Expected: FAIL

- [ ] **Step 3: Create Pointcut interface**

```java
package com.minispring.aop;

import java.lang.reflect.Method;

public interface Pointcut {
    boolean matches(Method method, Class<?> targetClass);
}
```

- [ ] **Step 4: Create AspectJExpressionPointcut**

```java
package com.minispring.aop;

import java.lang.reflect.Method;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses a simplified AspectJ execution expression.
 * Format: execution(modifiers? returnType package.class.method(params))
 * Examples:
 *   execution(* com.example..*.*(..))
 *   execution(public * com.example.service.UserService.get*(..))
 *   execution(String com.example.*.*(int, ..))
 */
public class AspectJExpressionPointcut implements Pointcut {

    private static final Pattern EXECUTION_PATTERN = Pattern.compile(
        "execution\\((.+?)\\s+(\\S+)\\.(\\S+?)\\((.*?)\\)\\)");

    private final String expression;
    private volatile String returnTypePattern;
    private volatile String classPattern;
    private volatile String methodPattern;
    private volatile String paramPattern;
    private volatile boolean parsed;

    public AspectJExpressionPointcut(String expression) {
        this.expression = expression;
    }

    private void parse() {
        if (parsed) return;
        Matcher m = EXECUTION_PATTERN.matcher(expression);
        if (!m.find()) {
            throw new AopConfigException("Invalid execution expression: " + expression);
        }
        returnTypePattern = m.group(1).trim();   // e.g., *  or String or public *
        classPattern = m.group(2).trim();         // e.g., com.example..* or com.example.service.UserService
        methodPattern = m.group(3).trim();        // e.g., * or get* or doSomething
        paramPattern = m.group(4).trim();          // e.g., .. or int, String
        parsed = true;
    }

    @Override
    public boolean matches(Method method, Class<?> targetClass) {
        parse();
        return matchReturnType(method)
            && matchClass(targetClass)
            && matchMethod(method)
            && matchParams(method);
    }

    private boolean matchReturnType(Method method) {
        String rt = returnTypePattern;
        if ("*".equals(rt)) return true;
        String modifiers = "";
        String typePart = rt;
        // Handle "public *" style
        int lastSpace = rt.lastIndexOf(' ');
        if (lastSpace >= 0) {
            modifiers = rt.substring(0, lastSpace).trim();
            typePart = rt.substring(lastSpace + 1).trim();
        }
        return typePart.equals("*") || typePart.equals(method.getReturnType().getSimpleName())
            || typePart.equals(method.getReturnType().getName());
    }

    private boolean matchClass(Class<?> targetClass) {
        String targetName = targetClass.getName();
        // Convert pattern to regex
        String regex = classPattern
            .replace(".", "\\.")
            .replace("*", "[^.]+")
            .replace("\\.\\.", "(\\.\\w+)*");  // ".." means recursive package
        return targetName.matches(regex);
    }

    private boolean matchMethod(Method method) {
        String name = method.getName();
        if ("*".equals(methodPattern)) return true;
        String regex = methodPattern.replace("*", ".*");
        return name.matches(regex);
    }

    private boolean matchParams(Method method) {
        if ("..".equals(paramPattern)) return true;
        Class<?>[] params = method.getParameterTypes();
        String[] parts = paramPattern.split("\\s*,\\s*");
        if (parts.length != params.length) return false;
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if ("*".equals(part) || "..".equals(part)) continue;
            if (!part.equals(params[i].getSimpleName()) && !part.equals(params[i].getName())) {
                return false;
            }
        }
        return true;
    }
}
```

- [ ] **Step 5: Run test to verify it passes**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=PointcutTest
```
Expected: PASS (5/5)

- [ ] **Step 6: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/aop/ src/test/java/com/minispring/unit/PointcutTest.java && git commit -m "feat: add Pointcut and AspectJExpressionPointcut with execution() parsing"
```

---

### Task 21: AOP — Advice Interfaces and PointcutAdvisor

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/BeforeAdvice.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/AfterAdvice.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/AfterReturningAdvice.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/ThrowsAdvice.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/PointcutAdvisor.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/Aspect.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/Before.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/After.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/AfterReturning.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/AfterThrowing.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/Around.java`

- [ ] **Step 1: Create all AOP annotations and advice interfaces (batch)**

Create `Around.java`:

```java
package com.minispring.aop;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Around {
    String value();
}
```

Create `AfterThrowing.java`:

```java
package com.minispring.aop;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AfterThrowing {
    String value();
}
```

Create `AfterReturning.java`:

```java
package com.minispring.aop;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AfterReturning {
    String value();
}
```

Create `After.java`:

```java
package com.minispring.aop;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface After {
    String value();
}
```

Create `Before.java`:

```java
package com.minispring.aop;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Before {
    String value();
}
```

Create `Aspect.java`:

```java
package com.minispring.aop;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Aspect {
}
```

Create `BeforeAdvice.java`:

```java
package com.minispring.aop;

import java.lang.reflect.Method;

public interface BeforeAdvice {
    void before(Method method, Object[] args, Object target);
}
```

Create `AfterAdvice.java`:

```java
package com.minispring.aop;

import java.lang.reflect.Method;

public interface AfterAdvice {
    void after(Method method, Object[] args, Object target);
}
```

Create `AfterReturningAdvice.java`:

```java
package com.minispring.aop;

import java.lang.reflect.Method;

public interface AfterReturningAdvice {
    void afterReturning(Object returnValue, Method method, Object[] args, Object target);
}
```

Create `ThrowsAdvice.java`:

```java
package com.minispring.aop;

import java.lang.reflect.Method;

public interface ThrowsAdvice {
    void afterThrowing(Exception ex, Method method, Object[] args, Object target);
}
```

Create `PointcutAdvisor.java`:

```java
package com.minispring.aop;

public class PointcutAdvisor {

    private final Pointcut pointcut;
    private final Object advice; // Could be BeforeAdvice, AfterAdvice, etc.

    public PointcutAdvisor(Pointcut pointcut, Object advice) {
        this.pointcut = pointcut;
        this.advice = advice;
    }

    public Pointcut getPointcut() {
        return pointcut;
    }

    public Object getAdvice() {
        return advice;
    }
}
```

- [ ] **Step 2: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/aop/ && git commit -m "feat: add AOP annotations and advice interfaces"
```

---

### Task 22: AOP — ProxyFactory and Proxies

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/ProxyFactory.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/DefaultAopProxyFactory.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/JdkDynamicAopProxy.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/CglibAopProxy.java`
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/ReflectiveMethodInvocation.java`

- [ ] **Step 1: Create ProxyFactory interface**

```java
package com.minispring.aop;

public interface ProxyFactory {
    Object createProxy(Object target, PointcutAdvisor[] advisors);
}
```

- [ ] **Step 2: Create ReflectiveMethodInvocation (advice chain executor)**

```java
package com.minispring.aop;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Implements a chain of responsibility for advice execution.
 */
public class ReflectiveMethodInvocation {

    private final Object target;
    private final Method method;
    private final Object[] arguments;
    private final List<PointcutAdvisor> advisors;
    private int currentIndex = -1;

    public ReflectiveMethodInvocation(Object target, Method method, Object[] arguments,
                                       List<PointcutAdvisor> advisors) {
        this.target = target;
        this.method = method;
        this.arguments = arguments;
        this.advisors = advisors;
    }

    public Object proceed() throws Throwable {
        currentIndex++;

        // Execute before-advices first, then target method, then after-advices
        if (currentIndex < advisors.size()) {
            PointcutAdvisor advisor = advisors.get(currentIndex);
            Object advice = advisor.getAdvice();

            if (advice instanceof BeforeAdvice) {
                ((BeforeAdvice) advice).before(method, arguments, target);
                return proceed();
            } else {
                return proceed();
            }
        }

        // All interceptors executed, now invoke target
        try {
            Object result = method.invoke(target, arguments);

            // AfterReturning
            for (PointcutAdvisor advisor : advisors) {
                if (advisor.getAdvice() instanceof AfterReturningAdvice) {
                    ((AfterReturningAdvice) advisor.getAdvice())
                        .afterReturning(result, method, arguments, target);
                }
            }
            return result;
        } catch (Exception e) {
            // AfterThrowing
            for (PointcutAdvisor advisor : advisors) {
                if (advisor.getAdvice() instanceof ThrowsAdvice) {
                    ((ThrowsAdvice) advisor.getAdvice())
                        .afterThrowing(e, method, arguments, target);
                }
            }
            throw e;
        } finally {
            // After (always)
            for (PointcutAdvisor advisor : advisors) {
                if (advisor.getAdvice() instanceof AfterAdvice) {
                    ((AfterAdvice) advisor.getAdvice()).after(method, arguments, target);
                }
            }
        }
    }
}
```

- [ ] **Step 3: Create JdkDynamicAopProxy**

```java
package com.minispring.aop;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

public class JdkDynamicAopProxy implements InvocationHandler {

    private final Object target;
    private final PointcutAdvisor[] advisors;

    public JdkDynamicAopProxy(Object target, PointcutAdvisor[] advisors) {
        this.target = target;
        this.advisors = advisors;
    }

    public static Object createProxy(Object target, PointcutAdvisor[] advisors) {
        return Proxy.newProxyInstance(
            target.getClass().getClassLoader(),
            target.getClass().getInterfaces(),
            new JdkDynamicAopProxy(target, advisors)
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        List<PointcutAdvisor> matching = findMatchingAdvisors(method);
        if (matching.isEmpty()) {
            return method.invoke(target, args);
        }
        return new ReflectiveMethodInvocation(target, method, args, matching).proceed();
    }

    private List<PointcutAdvisor> findMatchingAdvisors(Method method) {
        List<PointcutAdvisor> result = new ArrayList<>();
        for (PointcutAdvisor advisor : advisors) {
            if (advisor.getPointcut().matches(method, target.getClass())) {
                result.add(advisor);
            }
        }
        return result;
    }
}
```

- [ ] **Step 4: Create CglibAopProxy**

```java
package com.minispring.aop;

import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class CglibAopProxy implements MethodInterceptor {

    private final Object target;
    private final PointcutAdvisor[] advisors;

    public CglibAopProxy(Object target, PointcutAdvisor[] advisors) {
        this.target = target;
        this.advisors = advisors;
    }

    public static Object createProxy(Object target, PointcutAdvisor[] advisors) {
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(target.getClass());
        enhancer.setCallback(new CglibAopProxy(target, advisors));
        return enhancer.create();
    }

    @Override
    public Object intercept(Object obj, Method method, Object[] args, MethodProxy proxy) throws Throwable {
        List<PointcutAdvisor> matching = findMatchingAdvisors(method);
        if (matching.isEmpty()) {
            return proxy.invoke(target, args);
        }
        return new ReflectiveMethodInvocation(target, method, args, matching).proceed();
    }

    private List<PointcutAdvisor> findMatchingAdvisors(Method method) {
        List<PointcutAdvisor> result = new ArrayList<>();
        for (PointcutAdvisor advisor : advisors) {
            if (advisor.getPointcut().matches(method, target.getClass())) {
                result.add(advisor);
            }
        }
        return result;
    }
}
```

- [ ] **Step 5: Create DefaultAopProxyFactory**

```java
package com.minispring.aop;

public class DefaultAopProxyFactory implements ProxyFactory {

    @Override
    public Object createProxy(Object target, PointcutAdvisor[] advisors) {
        Class<?> targetClass = target.getClass();
        if (targetClass.getInterfaces().length > 0) {
            return JdkDynamicAopProxy.createProxy(target, advisors);
        } else {
            return CglibAopProxy.createProxy(target, advisors);
        }
    }
}
```

- [ ] **Step 6: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/aop/ && git commit -m "feat: implement JDK and CGLIB AOP proxies with advice chain"
```

---

### Task 23: AOP — AspectBeanPostProcessor (Integration)

**Files:**
- Create: `E:/claude/mini_spring/src/main/java/com/minispring/aop/AspectBeanPostProcessor.java`

- [ ] **Step 1: Create AspectBeanPostProcessor**

```java
package com.minispring.aop;

import com.minispring.beans.factory.BeanPostProcessor;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * BeanPostProcessor that scans @Aspect beans and creates AOP proxies
 * for beans whose methods match the aspect's pointcut expressions.
 */
public class AspectBeanPostProcessor implements BeanPostProcessor {

    private final List<PointcutAdvisor> advisors = new ArrayList<>();

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        // If the bean is an @Aspect, parse its advice methods
        if (bean.getClass().isAnnotationPresent(Aspect.class)) {
            parseAspectBean(bean);
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (bean.getClass().isAnnotationPresent(Aspect.class)) {
            return bean; // Don't proxy aspect classes themselves
        }

        // Find matching advisors
        List<PointcutAdvisor> matchedAdvisors = new ArrayList<>();
        for (PointcutAdvisor advisor : advisors) {
            for (Method method : bean.getClass().getMethods()) {
                try {
                    if (advisor.getPointcut().matches(method, bean.getClass())) {
                        matchedAdvisors.add(advisor);
                        break; // One match per advisor is enough
                    }
                } catch (Exception ignored) {}
            }
        }

        if (matchedAdvisors.isEmpty()) {
            return bean;
        }

        // Create proxy
        ProxyFactory factory = new DefaultAopProxyFactory();
        return factory.createProxy(bean, matchedAdvisors.toArray(new PointcutAdvisor[0]));
    }

    private void parseAspectBean(Object aspectBean) {
        Class<?> aspectClass = aspectBean.getClass();
        for (Method method : aspectClass.getDeclaredMethods()) {
            String expression = null;
            Object adviceType = null;

            if (method.isAnnotationPresent(Before.class)) {
                expression = method.getAnnotation(Before.class).value();
                adviceType = createBeforeAdvice(aspectBean, method);
            } else if (method.isAnnotationPresent(After.class)) {
                expression = method.getAnnotation(After.class).value();
                adviceType = createAfterAdvice(aspectBean, method);
            } else if (method.isAnnotationPresent(AfterReturning.class)) {
                expression = method.getAnnotation(AfterReturning.class).value();
                adviceType = createAfterReturningAdvice(aspectBean, method);
            } else if (method.isAnnotationPresent(AfterThrowing.class)) {
                expression = method.getAnnotation(AfterThrowing.class).value();
                adviceType = createThrowsAdvice(aspectBean, method);
            }

            if (expression != null && adviceType != null) {
                Pointcut pointcut = new AspectJExpressionPointcut(expression);
                advisors.add(new PointcutAdvisor(pointcut, adviceType));
            }
        }
    }

    private BeforeAdvice createBeforeAdvice(Object aspectBean, Method method) {
        return (m, args, target) -> {
            try {
                method.setAccessible(true);
                method.invoke(aspectBean);
            } catch (Exception e) {
                throw new RuntimeException("Error invoking @Before advice", e);
            }
        };
    }

    private AfterAdvice createAfterAdvice(Object aspectBean, Method method) {
        return (m, args, target) -> {
            try {
                method.setAccessible(true);
                method.invoke(aspectBean);
            } catch (Exception e) {
                throw new RuntimeException("Error invoking @After advice", e);
            }
        };
    }

    private AfterReturningAdvice createAfterReturningAdvice(Object aspectBean, Method method) {
        return (returnValue, m, args, target) -> {
            try {
                method.setAccessible(true);
                method.invoke(aspectBean);
            } catch (Exception e) {
                throw new RuntimeException("Error invoking @AfterReturning advice", e);
            }
        };
    }

    private ThrowsAdvice createThrowsAdvice(Object aspectBean, Method method) {
        return (ex, m, args, target) -> {
            try {
                method.setAccessible(true);
                method.invoke(aspectBean, ex);
            } catch (Exception exc) {
                throw new RuntimeException("Error invoking @AfterThrowing advice", exc);
            }
        };
    }
}
```

- [ ] **Step 2: Register AspectBeanPostProcessor in AbstractApplicationContext**

Modify `AbstractApplicationContext.registerBeanPostProcessors()`. Currently it instantiates BeanPostProcessors found via scanning. We also need to register the built-in `AspectBeanPostProcessor`:

Update the method:

```java
protected void registerBeanPostProcessors() {
    // Always register AOP post-processor
    beanFactory.addBeanPostProcessor(new AspectBeanPostProcessor());

    // Scan for user-defined BeanPostProcessors
    String[] beanNames = beanFactory.getBeanDefinitionNames();
    for (String beanName : beanNames) {
        BeanDefinition bd = beanFactory.getBeanDefinition(beanName);
        if (BeanPostProcessor.class.isAssignableFrom(bd.getBeanClass())) {
            try {
                BeanPostProcessor processor = (BeanPostProcessor) bd.getBeanClass().getDeclaredConstructor().newInstance();
                beanFactory.addBeanPostProcessor(processor);
            } catch (Exception e) {
                throw new BeansException("Failed to register BeanPostProcessor: " + beanName, e);
            }
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
cd E:/claude/mini_spring && git add src/main/java/com/minispring/aop/AspectBeanPostProcessor.java src/main/java/com/minispring/context/AbstractApplicationContext.java && git commit -m "feat: integrate AOP via AspectBeanPostProcessor"
```

---

### Task 24: AOP Integration Test

**Files:**
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/integration/AopTest.java`

- [ ] **Step 1: Write AOP integration test**

```java
package com.minispring.integration;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.stereotype.Component;
import com.minispring.aop.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Service interface for JDK proxy test
interface CalculatorService {
    int add(int a, int b);
    int subtract(int a, int b);
}

@Component
class CalculatorServiceImpl implements CalculatorService {
    public int add(int a, int b) { return a + b; }
    public int subtract(int a, int b) { return a - b; }
}

// No-interface class for CGLIB proxy test
@Component
class Greeter {
    public String sayHello(String name) {
        return "Hello, " + name;
    }
}

@Aspect
@Component
class LoggingAspect {
    private static boolean beforeCalled = false;
    private static boolean afterCalled = false;
    private static boolean afterReturningCalled = false;

    @Before("execution(* com.minispring.integration.CalculatorServiceImpl.*(..))")
    public void logBefore() {
        beforeCalled = true;
        System.out.println("[AOP Before] " + java.time.LocalTime.now());
    }

    @After("execution(* com.minispring.integration.CalculatorServiceImpl.*(..))")
    public void logAfter() {
        afterCalled = true;
        System.out.println("[AOP After] " + java.time.LocalTime.now());
    }

    @AfterReturning("execution(* com.minispring.integration.CalculatorServiceImpl.add(..))")
    public void logReturn() {
        afterReturningCalled = true;
    }
}

class AopTest {

    @Test
    void jdkProxyShouldApplyAdviceToInterfaceBasedBean() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        CalculatorService calc = ctx.getBean(CalculatorService.class);

        // Verify it's a proxy
        assertTrue(java.lang.reflect.Proxy.isProxyClass(calc.getClass()));

        int result = calc.add(3, 5);
        assertEquals(8, result);

        // Verify advice was invoked
        assertTrue(LoggingAspect.beforeCalled);
        assertTrue(LoggingAspect.afterCalled);
        assertTrue(LoggingAspect.afterReturningCalled);

        ctx.close();
    }

    @Test
    void cglibProxyShouldApplyAdviceToNoInterfaceBean() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        Greeter greeter = ctx.getBean(Greeter.class);

        // Verify it's a CGLIB proxy
        assertTrue(greeter.getClass().getName().contains("$$"));

        String result = greeter.sayHello("World");
        assertEquals("Hello, World", result);

        ctx.close();
    }
}
```

- [ ] **Step 2: Run AOP integration test**

```bash
cd E:/claude/mini_spring && mvn test -Dtest=AopTest
```
Expected: PASS (2/2) — JDK proxy works, CGLIB proxy works

- [ ] **Step 3: Commit**

```bash
cd E:/claude/mini_spring && git add src/test/java/com/minispring/integration/AopTest.java && git commit -m "test: verify AOP JDK and CGLIB proxy with @Aspect advice"
```

---

### Task 25: Sample Application

**Files:**
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/sample/service/UserService.java`
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/sample/service/impl/UserServiceImpl.java`
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/sample/service/OrderService.java`
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/sample/config/AppConfig.java`
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/sample/aspect/LoggingAspect.java`
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/sample/controller/UserController.java`
- Create: `E:/claude/mini_spring/src/test/java/com/minispring/sample/SampleApp.java`

- [ ] **Step 1: Create UserService interface**

```java
package com.minispring.sample.service;

public interface UserService {
    String getUser(Long id);
    void saveUser(String name);
}
```

- [ ] **Step 2: Create UserServiceImpl**

```java
package com.minispring.sample.service.impl;

import com.minispring.sample.service.UserService;
import com.minispring.stereotype.Component;
import com.minispring.stereotype.PostConstruct;
import com.minispring.stereotype.PreDestroy;

@Component
public class UserServiceImpl implements UserService {

    @PostConstruct
    void init() {
        System.out.println("[Sample] UserServiceImpl initialized");
    }

    @PreDestroy
    void cleanup() {
        System.out.println("[Sample] UserServiceImpl destroyed");
    }

    @Override
    public String getUser(Long id) {
        return "User{id=" + id + ", name='Alice'}";
    }

    @Override
    public void saveUser(String name) {
        System.out.println("[Sample] Saving user: " + name);
    }
}
```

- [ ] **Step 3: Create OrderService (no interface, CGLIB demo)**

```java
package com.minispring.sample.service;

import com.minispring.stereotype.Component;
import com.minispring.stereotype.Value;

@Component
public class OrderService {

    @Value("${app.name}")
    private String appName;

    public String createOrder(String item) {
        return "Order{app=" + appName + ", item='" + item + "', status='CREATED'}";
    }
}
```

- [ ] **Step 4: Create AppConfig**

```java
package com.minispring.sample.config;

import com.minispring.stereotype.Configuration;
import com.minispring.stereotype.Bean;

@Configuration
public class AppConfig {

    @Bean
    public String apiBaseUrl() {
        return "http://localhost:8080/api";
    }
}
```

- [ ] **Step 5: Create LoggingAspect**

```java
package com.minispring.sample.aspect;

import com.minispring.aop.Aspect;
import com.minispring.aop.Before;
import com.minispring.aop.After;
import com.minispring.aop.AfterReturning;
import com.minispring.aop.AfterThrowing;
import com.minispring.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* com.minispring.sample.service..*(..))")
    public void beforeAdvice() {
        System.out.println("[AOP] >>> Before service method call");
    }

    @After("execution(* com.minispring.sample.service..*(..))")
    public void afterAdvice() {
        System.out.println("[AOP] <<< After service method call");
    }

    @AfterReturning("execution(* com.minispring.sample.service..*(..))")
    public void afterReturningAdvice() {
        System.out.println("[AOP] ✓  Method returned successfully");
    }

    @AfterThrowing("execution(* com.minispring.sample.service..*(..))")
    public void afterThrowingAdvice(Exception ex) {
        System.out.println("[AOP] ✗  Method threw: " + ex.getMessage());
    }
}
```

- [ ] **Step 6: Create UserController**

```java
package com.minispring.sample.controller;

import com.minispring.sample.service.UserService;
import com.minispring.sample.service.OrderService;
import com.minispring.stereotype.Autowired;
import com.minispring.stereotype.Qualifier;
import com.minispring.stereotype.Component;

@Component
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    @Autowired
    @Qualifier("apiBaseUrl")
    private String apiBaseUrl;

    public void run() {
        System.out.println("========================================");
        System.out.println("  Mini Spring Sample Application");
        System.out.println("========================================");
        System.out.println("API Base URL: " + apiBaseUrl);
        System.out.println();

        // Test UserService (JDK proxy)
        System.out.println("--- UserService (JDK Proxy) ---");
        String user = userService.getUser(1L);
        System.out.println("Result: " + user);
        userService.saveUser("Bob");

        // Test OrderService (CGLIB proxy)
        System.out.println("\n--- OrderService (CGLIB Proxy) ---");
        String order = orderService.createOrder("Laptop");
        System.out.println("Result: " + order);

        System.out.println("\n========================================");
        System.out.println("  Sample app completed successfully!");
        System.out.println("========================================");
    }
}
```

- [ ] **Step 7: Create SampleApp main class**

```java
package com.minispring.sample;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.sample.controller.UserController;

public class SampleApp {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.sample");

        UserController controller = ctx.getBean(UserController.class);
        controller.run();

        ctx.close();
    }
}
```

- [ ] **Step 8: Create application.properties for sample**

Create `src/test/resources/application.properties` (update existing):

```properties
app.name=MiniSpring
app.version=1.0.0
app.max-size=100
app.enabled=true
```

(Already created in Task 16.)

- [ ] **Step 9: Run SampleApp**

```bash
cd E:/claude/mini_spring && mvn exec:java -Dexec.mainClass="com.minispring.sample.SampleApp"
```

Or via test:

Create `src/test/java/com/minispring/sample/SampleAppTest.java`:

```java
package com.minispring.sample;

import com.minispring.context.AnnotationConfigApplicationContext;
import com.minispring.sample.controller.UserController;
import org.junit.jupiter.api.Test;

class SampleAppTest {

    @Test
    void sampleAppShouldRunSuccessfully() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.sample");

        UserController controller = ctx.getBean(UserController.class);
        controller.run();

        ctx.close();
        // If we got here without exception, test passes
    }
}
```

```bash
cd E:/claude/mini_spring && mvn test -Dtest=SampleAppTest
```
Expected: PASS with full sample output

- [ ] **Step 10: Commit**

```bash
cd E:/claude/mini_spring && git add src/test/java/com/minispring/sample/ && git commit -m "feat: add sample application demonstrating IoC, DI, and AOP"
```

---

### Task 26: Run All Tests and README

**Files:**
- Create: `E:/claude/mini_spring/README.md`

- [ ] **Step 1: Run all tests**

```bash
cd E:/claude/mini_spring && mvn clean test
```
Expected: ALL TESTS PASS

- [ ] **Step 2: Create README.md**

```markdown
# Mini Spring

从零实现的 Java 迷你 Spring 框架，具备 IoC 容器、DI 依赖注入、AOP 面向切面编程等核心特性。

## 特性

- **IoC 容器** — AnnotationConfigApplicationContext，基于注解的 Bean 扫描与注册
- **DI 依赖注入** — @Autowired 字段/构造器注入，@Qualifier 按名称注入，@Value 属性注入
- **AOP 切面编程** — JDK 动态代理 + CGLIB 双模式，@Aspect @Before @After @AfterReturning @AfterThrowing
- **Bean 生命周期** — @PostConstruct / @PreDestroy，BeanPostProcessor 扩展点
- **作用域** — Singleton 单例（默认）、Prototype 原型
- **条件装配** — @Conditional 按条件注册 Bean
- **配置类** — @Configuration + @Bean

## 快速开始

```java
public class App {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.example");

        MyService service = ctx.getBean(MyService.class);
        service.doWork();

        ctx.close();
    }
}
```

## 项目结构

```
com.minispring
├── beans/       — BeanDefinition, PropertyValue, BeanReference
├── core/        — BeanFactory, SingletonBeanRegistry, AbstractBeanFactory
├── context/     — ApplicationContext, ClassPathBeanDefinitionScanner
├── stereotype/  — @Component, @Autowired, @Qualifier, @Value, @Scope...
└── aop/         — Pointcut, AspectJExpressionPointcut, ProxyFactory, JDK/CGLIB代理
```

## 构建

```bash
mvn clean package
```

## License

MIT
```

- [ ] **Step 3: Final commit**

```bash
cd E:/claude/mini_spring && git add README.md && git commit -m "docs: add README with quick start and feature overview"
```
