# 从零实现一个迷你 Spring 框架：IoC、DI、AOP 全解析

> 50 个源文件，34 个测试用例，12 次 Git 提交——用最精简的代码讲清楚 Spring 核心原理。

---

## 一、为什么要造这个轮子

Spring 是 Java 生态的基石，但它的源码极其庞大——仅 `spring-context` 一个模块就有 1000+ 个类。对于想要深入理解 IoC、DI、AOP 核心机制的开发者来说，直接在 Spring 源码里"大海捞针"效率极低。

**这个项目的目标**：用大约 50 个源文件、3000 行代码，实现 Spring 最核心的三大能力——IoC 容器、依赖注入、AOP 切面编程。纯注解驱动，零 XML，跑在 Java 17 上。

项目地址：`E:\claude\mini_spring`（本地开发中）

---

## 二、项目全景

```
                                                  ┌─────────────────────┐
                                                  │   SampleApp.java    │  ← 入口
                                                  └──────────┬──────────┘
                                                             │
                                     ┌───────────────────────┼───────────────────────┐
                                     │                       │                       │
                              ┌──────▼──────┐         ┌──────▼──────┐         ┌──────▼──────┐
                              │ @Component  │         │ @Autowired  │         │  @Aspect    │
                              │ @Scope      │         │ @Qualifier  │         │  @Before    │
                              │ @PostConstruct│       │ @Value      │         │  @After     │
                              └─────────────┘         └─────────────┘         └─────────────┘
                                     │                       │                       │
┌────────────────────────────────────┼───────────────────────┼───────────────────────┼──────────┐
│                             IoC 容器                       DI 注入                  AOP 代理    │
│                                    │                       │                       │          │
│  ┌──────────────────┐    ┌────────▼────────┐    ┌─────────▼─────────┐    ┌───────▼────────┐ │
│  │ ClassPathScanner │───▶│ BeanDefinition  │───▶│ AbstractAutowire │───▶│ AspectBean     │ │
│  │ (包扫描)         │    │ (元数据注册)     │    │ CapableBeanFactory│   │ PostProcessor  │ │
│  └──────────────────┘    └─────────────────┘    │ (创建+装配)       │    │ (代理创建)     │ │
│                                                  └──────────────────┘    └────────────────┘ │
└──────────────────────────────────────────────────────────────────────────────────────────────┘
```

**技术栈**：Java 17 · Maven · CGLIB 3.3.0 · JUnit 5

**包结构**：

```
com.minispring
├── stereotype/   — 10 个注解（@Component, @Autowired, @Scope...）
├── beans/        — BeanDefinition, PropertyValue, 异常类
├── core/         — BeanFactory 体系（容器核心）
├── context/      — ApplicationContext, 扫描器
├── aop/          — 切面、通知、代理工厂（JDK + CGLIB）
└── beans/factory/ — BeanPostProcessor 扩展点
```

---

## 三、IoC 容器：BeanFactory 继承体系

IoC（Inversion of Control）的思想是**控制反转**——对象的创建和管理不再由调用者负责，而是交给容器。Spring 中这一职责由 `BeanFactory` 承担。

### 3.1 接口设计：从简单到复杂

```
BeanFactory (接口)
  │  Object getBean(String name)
  │
  └── AbstractBeanFactory (抽象类)
        │  实现 getBean() 模板方法
        │  管理 BeanPostProcessor 列表
        │
        └── AbstractAutowireCapableBeanFactory (抽象类)
             实现 createBean() → 完整生命周期
             持有 Map<String, BeanDefinition>
             持有 Set<String> 循环依赖检测
```

**关键代码——BeanFactory 顶层接口**：

```java
public interface BeanFactory {
    Object getBean(String name);
    <T> T getBean(String name, Class<T> requiredType);
    <T> T getBean(Class<T> requiredType);
    boolean containsBean(String name);
}
```

只用 4 个方法就定义了容器的全部对外能力。Spring 源码中 `BeanFactory` 有 20+ 个方法，但对理解原理来说，这 4 个已经足够。

### 3.2 模板方法模式：getBean() 的执行骨架

这是 Spring 最精妙的设计之一。`AbstractBeanFactory` 用模板方法定义了 `getBean()` 的完整流程，子类只需实现 `createBean()` 即可：

```java
// AbstractBeanFactory.java —— 模板方法
protected Object doGetBean(String name) {
    // 1. 先查单例缓存
    Object sharedInstance = getSingleton(name);
    if (sharedInstance != null) {
        return sharedInstance;
    }

    // 2. 获取 Bean 定义
    BeanDefinition bd = getBeanDefinition(name);
    if (bd == null) {
        throw new NoSuchBeanDefinitionException(name);
    }

    // 3. 创建 Bean（由子类实现）
    if (bd.isSingleton()) {
        Object singleton = createBean(name, bd);  // ← 子类实现
        registerSingleton(name, singleton);
        return singleton;
    } else {
        return createBean(name, bd);  // prototype 不缓存
    }
}
```

**设计要点**：
- 单例缓存用 `ConcurrentHashMap<String, Object>`（线程安全）
- `getBeanDefinition()` 是抽象方法，由子类 `AbstractAutowireCapableBeanFactory` 实现
- Singleton 和 Prototype 的区别仅在于是否缓存——**一个 if-else 搞定**

### 3.3 Bean 生命周期：createBean() 的四步曲

```java
// AbstractAutowireCapableBeanFactory.java
@Override
protected Object createBean(String beanName, BeanDefinition bd) {
    // ① 循环依赖检测
    if (singletonsCurrentlyInCreation.contains(beanName)) {
        throw new CircularDependencyException(beanName, ...);
    }
    singletonsCurrentlyInCreation.add(beanName);

    try {
        // ② 实例化
        Object instance = createBeanInstance(bd);

        // ③ 属性填充（DI）
        populateBean(beanName, bd, instance);

        // ④ 初始化（生命周期回调 + AOP）
        instance = initializeBean(beanName, instance, bd);
        return instance;
    } finally {
        singletonsCurrentlyInCreation.remove(beanName);
    }
}
```

**完整生命周期流程**：

```
scan → BeanDefinition → getBean()
  └→ doGetBean()
       └→ getSingleton()           ← 缓存命中直接返回
       └→ createBean()
            ├─ createBeanInstance()  ← 构造函数 / @Bean 工厂方法
            ├─ populateBean()        ← @Autowired 字段注入 + @Value
            └─ initializeBean()
                 ├─ BeanPostProcessor.before()
                 ├─ @PostConstruct
                 └─ BeanPostProcessor.after()  ← AOP 代理在这里创建
```

这张图值得仔细看——**每一次 `getBean()` 调用，走的都是完全相同的流程**。这就是为什么 Spring 可以一致地处理所有 Bean——不管是用户自己写的 Service，还是框架内部的 Processor。

---

## 四、依赖注入：让对象自动"连线"

### 4.1 @Autowired 字段注入

```java
// AbstractAutowireCapableBeanFactory.java
private void applyFieldAutowired(String beanName, Object instance) throws Exception {
    for (Field field : instance.getClass().getDeclaredFields()) {
        if (field.isAnnotationPresent(Autowired.class)) {
            field.setAccessible(true);

            // @Qualifier 优先
            Qualifier qualifier = field.getAnnotation(Qualifier.class);
            if (qualifier != null && !qualifier.value().isEmpty()) {
                dependency = getBean(qualifier.value());  // 按名称
            } else {
                try {
                    dependency = getBean(field.getType());  // 按类型
                } catch (NoSuchBeanDefinitionException e) {
                    dependency = getBean(field.getName());  // fallback: 按字段名
                }
            }
            field.set(instance, dependency);
        }
    }
}
```

注入优先级：`@Qualifier 指定名称 > 按类型匹配 > 按字段名匹配`，这与 Spring 的注入规则一致。

### 4.2 @Autowired 构造器注入

```java
protected Object createBeanInstance(BeanDefinition bd) throws Exception {
    // ① @Bean 工厂方法优先
    if (bd.getFactoryMethodName() != null) {
        Object configInstance = getBean(bd.getFactoryBeanName());
        Method factoryMethod = configInstance.getClass()
                .getDeclaredMethod(bd.getFactoryMethodName());
        factoryMethod.setAccessible(true);
        return factoryMethod.invoke(configInstance);
    }

    // ② 找 @Autowired 构造器
    for (Constructor<?> ctor : beanClass.getDeclaredConstructors()) {
        if (ctor.isAnnotationPresent(Autowired.class)) {
            return instantiateWithConstructor(ctor);  // 递归解析参数
        }
    }

    // ③ 无参构造器
    return beanClass.getDeclaredConstructor().newInstance();
}
```

当 `@Autowired` 标在构造器上时，框架会递归调用 `getBean()` 解析每个参数类型——**这就是构造器注入自动解析依赖树的原理**。

### 4.3 @Value 属性注入

```java
// AbstractAutowireCapableBeanFactory.java
private void applyFieldValue(Object instance) throws Exception {
    for (Field field : instance.getClass().getDeclaredFields()) {
        if (field.isAnnotationPresent(Value.class)) {
            Value valueAnn = field.getAnnotation(Value.class);
            String placeholder = valueAnn.value();  // "${app.name}"
            String resolved = resolvePlaceholder(placeholder);  // → "MiniSpring"
            Object convertedValue = convertValueIfNeeded(field.getType(), resolved);
            field.set(instance, convertedValue);
        }
    }
}
```

`resolvePlaceholder` 在 `AnnotationConfigApplicationContext` 中被重写，读取 `application.properties` 文件进行占位符替换。

---

## 五、应用上下文：refresh() 启动流程

`ApplicationContext` 是 `BeanFactory` 的超集，除了管理 Bean，还负责整个容器的生命周期。

### 5.1 继承体系

```
ApplicationContext (extends BeanFactory)
  └── ConfigurableApplicationContext (refresh, close, shutdownHook)
        └── AbstractApplicationContext (refresh() 模板)
              └── AnnotationConfigApplicationContext (入口)
```

### 5.2 refresh() —— 容器的"开机键"

```java
// AbstractApplicationContext.java
public void refresh() {
    prepareRefresh();                       // ① 准备
    obtainFreshBeanFactory();               // ② 扫描并加载 BeanDefinition
    invokeBeanFactoryPostProcessors();      // ③ 处理 @Configuration
    registerBeanPostProcessors();           // ④ 注册后处理器（含 AOP）
    finishBeanFactoryInitialization();       // ⑤ 实例化所有单例 Bean
}
```

**第一步——prepareRefresh()**：记录启动时间。

**第二步——obtainFreshBeanFactory()**：调用 `ClassPathBeanDefinitionScanner` 扫描指定包，将 `@Component` 和 `@Configuration` 标记的类转为 `BeanDefinition` 注册到容器。

**第三步——invokeBeanFactoryPostProcessors()**：处理 `@Configuration` 配置类，将其中的 `@Bean` 方法注册为独立的 `BeanDefinition`，并通过 `factoryBeanName` + `factoryMethodName` 关联到配置类实例。

```java
// @Configuration + @Bean 的处理方式
BeanDefinition bd = new BeanDefinition(method.getReturnType());
bd.setFactoryBeanName(configBeanName);    // 配置类 Bean 名
bd.setFactoryMethodName(method.getName()); // @Bean 方法名
beanFactory.registerBeanDefinition(beanName, bd);
```

**第四步——registerBeanPostProcessors()**：先注册内置的 `AspectBeanPostProcessor`，再**提前实例化**所有 `@Aspect` Bean（确保切面逻辑在目标 Bean 创建前就位），最后扫描用户自定义的 `BeanPostProcessor`。

**第五步——finishBeanFactoryInitialization()**：遍历所有非懒加载的 Singleton Bean，触发 `getBean()` → 完整生命周期。

### 5.3 类路径扫描器

扫描器支持 **filesystem**（IDE 开发）和 **JAR**（部署运行）两种协议，核心逻辑：

```java
// ClassPathBeanDefinitionScanner.java
private void scanPackage(String packageName, Map<String, BeanDefinition> definitions) {
    String path = packageName.replace('.', '/');
    // 用 ClassLoader.getResources() 查找资源
    Enumeration<URL> resources = Thread.currentThread()
            .getContextClassLoader().getResources(path);
    while (resources.hasMoreElements()) {
        URL resource = resources.nextElement();
        if ("file".equals(resource.getProtocol())) {
            scanDirectory(dir, packageName, definitions);  // IDE 模式
        } else if ("jar".equals(resource.getProtocol())) {
            scanJar(resource, packageName, definitions);    // JAR 模式
        }
    }
}
```

---

## 六、AOP：JDK + CGLIB 双代理

AOP（Aspect Oriented Programming）的核心思想是**在不修改原代码的情况下，为方法调用织入额外逻辑**。Spring AOP 通过动态代理实现这一点。

### 6.1 整体架构

```
@Aspect 类 ──parse──▶ PointcutAdvisor(Pointcut + Advice)
                           │
目标 Bean ──initializeBean()──▶ AspectBeanPostProcessor
                                    │
                           matches any advisor?
                                    │
                          ┌─────────┴─────────┐
                          ▼                   ▼
                   有接口 → JDK Proxy    无接口 → CGLIB Proxy
                          │                   │
                          └─────────┬─────────┘
                                    ▼
                    ReflectiveMethodInvocation.proceed()
                         ├─ BeforeAdvice
                         ├─ 目标方法
                         ├─ AfterReturningAdvice
                         ├─ ThrowsAdvice (异常时)
                         └─ AfterAdvice (finally)
```

### 6.2 AspectJ 表达式解析

这是 AOP 模块中最容易被低估的部分。`execution(* com.example..*.*(..))` 这样的表达式，需要正确解析出**返回类型、包/类名、方法名、参数列表**四个部分。

```java
// AspectJExpressionPointcut.java —— 手动逐段解析
private void parse() {
    // "execution(* com.example..*.*(..))"
    //           ↓
    String inner = expression.substring("execution(".length(),
                     expression.length() - 1);

    int firstSpace = inner.indexOf(' ');
    returnTypePattern = inner.substring(0, firstSpace);    // "*"

    String rest = inner.substring(firstSpace + 1);
    int lastParen = rest.lastIndexOf('(');
    String classAndMethod = rest.substring(0, lastParen);  // "com.example..*.*"
    paramPattern = rest.substring(lastParen + 1, ...);     // ".."

    int lastDot = classAndMethod.lastIndexOf('.');
    classPattern = classAndMethod.substring(0, lastDot);   // "com.example..*"
    methodPattern = classAndMethod.substring(lastDot + 1); // "*"
}
```

> **踩坑记录**：`..` 在 AspectJ 中表示"递归匹配任意子包"，如果直接用正则的 `(\S+)\.(\S+?)` 去拆分，会把 `..` 拆成两个普通的 `.`，导致匹配失败。最终改用**手动查找最后一个 `(` 和最后一个 `.` 的方式**逐段解析，才正确处理了所有边界情况。

### 6.3 通知链：ReflectiveMethodInvocation

```java
// ReflectiveMethodInvocation.java
public Object proceed() throws Throwable {
    currentIndex++;

    // ① Before 通知链（递归调用）
    if (currentIndex < advisors.size()) {
        PointcutAdvisor advisor = advisors.get(currentIndex);
        if (advisor.getAdvice() instanceof BeforeAdvice) {
            ((BeforeAdvice) advisor.getAdvice()).before(method, args, target);
            return proceed();  // ← 递归：继续下一个通知或执行目标方法
        }
    }

    // ② 执行目标方法
    try {
        method.setAccessible(true);
        Object result = method.invoke(target, args);

        // ③ AfterReturning 通知
        for (PointcutAdvisor advisor : advisors) {
            if (advisor.getAdvice() instanceof AfterReturningAdvice)
                ((AfterReturningAdvice) advisor.getAdvice())
                    .afterReturning(result, method, args, target);
        }
        return result;
    } catch (Exception e) {
        // ④ ThrowsAdvice 通知
        for (...) { ... }
        throw e;
    } finally {
        // ⑤ After 通知（类似 finally，一定执行）
        for (...) { ... }
    }
}
```

通知执行顺序与 Spring 完全一致：**Before → 目标方法 → AfterReturning/Throws → After**。

### 6.4 JDK 动态代理 vs CGLIB 代理

```java
// DefaultAopProxyFactory.java —— 自动选择代理方式
public Object createProxy(Object target, PointcutAdvisor[] advisors) {
    Class<?> targetClass = target.getClass();
    if (targetClass.getInterfaces().length > 0) {
        return JdkDynamicAopProxy.createProxy(target, advisors);  // JDK
    } else {
        return CglibAopProxy.createProxy(target, advisors);       // CGLIB
    }
}
```

| 特性 | JDK 动态代理 | CGLIB 代理 |
|------|-------------|-----------|
| 原理 | `Proxy.newProxyInstance()` | `Enhancer.create()` 生成子类 |
| 要求 | 目标类必须实现接口 | 目标类不能是 final |
| 代理对象类型 | 接口的代理类 | 目标类的子类（类名含 `$$`） |
| Spring 默认 | 有接口时优先使用 | 无接口时使用 |

### 6.5 CGLIB 在 Java 17 上的坑

CGLIB 3.3.0 通过反射访问 `ClassLoader.defineClass()`，而 Java 17 的模块系统禁止了这种操作。测试能通过是因为 Maven Surefire 插件配置了 `--add-opens`：

```xml
<!-- pom.xml -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <configuration>
        <argLine>--add-opens java.base/java.lang=ALL-UNNAMED</argLine>
    </configuration>
</plugin>
```

如果直接运行 `SampleApp.main()`，需要手动添加 JVM 参数。

---

## 七、踩坑实录

### 坑 1：Package-private 类的反射访问

测试类及其内部 Bean 定义了大量 package-private 类，框架代码在 `com.minispring.core` 包中，反射调用时抛出 `IllegalAccessException`。

**解决方案**：在所有 `Constructor.newInstance()`、`Method.invoke()`、`Field.set()` 之前统一调用 `setAccessible(true)`。Spring 源码中也是这样处理的。

### 坑 2：@Conditional 条件类的实例化

条件类（如 `AlwaysTrueCondition`）是 package-private 的，扫描器的 `shouldSkip()` 方法无法通过 `newInstance()` 创建它们。

```java
// 修复前
Condition condition = conditional.value().getDeclaredConstructor().newInstance();

// 修复后
var ctor = conditional.value().getDeclaredConstructor();
ctor.setAccessible(true);
Condition condition = ctor.newInstance();
```

### 坑 3：@Configuration 的 @Bean 方法如何关联到配置实例

最初的设计里，`@Bean` 方法产出的 Bean 是直接调用 `method.invoke(configInstance)` 的，但 `configInstance` 需要先从容器中获取，而这时配置类可能还没实例化。

**解决方案**：在 `BeanDefinition` 中增加 `factoryBeanName` 和 `factoryMethodName` 两个字段。扫描阶段只注册元数据（"这个 Bean 由哪个配置类的哪个方法产生"），实例化时才调用工厂方法。这是典型的**延迟绑定**模式。

### 坑 4：@Autowired 构造器的循环依赖

当两个 Bean 在构造器中互相依赖时，框架会陷入无限递归。

**解决方案**：用 `Set<String> singletonsCurrentlyInCreation` 跟踪当前正在创建的 Bean，一旦发现递归就抛出 `CircularDependencyException`。**注意**：Spring 可以通过三级缓存解决 Setter 注入的循环依赖，但构造器注入的循环依赖任何 IoC 容器都无法解决——这是 Java 语言层面的限制。

---

## 八、项目数据一览

完成这个项目的过程中：

```
12 次 Git 提交
50 个源代码文件（src/main/java）
20 个测试文件（src/test/java）
34 个测试用例，0 失败，0 错误
3000+ 行源代码
```

**测试覆盖**：

```
├── 单元测试 (5 文件)
│   ├── AnnotationTest       — 注解元数据验证
│   ├── BeanDefinitionTest   — BeanDefinition 属性
│   ├── ExceptionTest        — 异常层次结构
│   ├── SingletonRegistryTest — 单例注册表
│   └── PointcutTest         — AspectJ 表达式解析
│
├── 集成测试 (8 文件)
│   ├── SmokeTest            — 端到端冒烟测试
│   ├── DependencyInjectionTest — @Qualifier + 构造器注入
│   ├── ValueInjectionTest   — @Value 属性注入
│   ├── LifecycleTest        — @PostConstruct / @PreDestroy
│   ├── ScopeAndConfigTest   — @Scope + @Configuration + @Bean
│   ├── ConditionalTest      — @Conditional 条件装配
│   ├── AopTest              — JDK 代理 + CGLIB 代理
│   └── SampleAppTest        — 完整示例应用
```

---

## 九、与真实 Spring 的对比

| 特性 | Mini Spring | 真实 Spring |
|------|-------------|-------------|
| 配置方式 | 纯注解 | 注解 + XML + Java Config |
| BeanFactory 层级 | 3 层 | 7 层 |
| AOP 代理 | JDK + CGLIB | JDK + CGLIB + AspectJ 织入 |
| 循环依赖解决 | 构造器检测 + 抛异常 | 三级缓存（Setter 注入可解） |
| BeanPostProcessor 数 | 1 个（AOP） | 10+ 个内置 |
| 事件机制 | 无 | ApplicationEvent 体系 |
| 国际化 | 无 | MessageSource |

**刻意简化的部分**：
- 不支持 XML 配置（纯注解驱动，代码更干净）
- 不支持三级缓存（构造器循环依赖直接抛异常）
- 不支持 `@Around` 环绕通知（已定义注解，留给读者扩展）
- 不支持 Prototype 作用域的 `@PreDestroy` 回调

---

## 十、总结

从零实现一个 Spring 框架，最大的收获不是"写出了一个能跑的容器"，而是**真正理解了 Spring 的设计哲学**：

1. **模板方法模式无处不在**：`getBean()`、`refresh()`、`createBean()` 都是骨架流程，子类只负责填充细节。理解了这个，就读懂了 Spring 源码的"目录结构"。

2. **BeanPostProcessor 是 Spring 的"插件系统"**：AOP、事务、参数校验……几乎所有高级特性都是通过 `BeanPostProcessor` 织入的，而不是硬编码在 `createBean()` 里。这个扩展点让框架保持了极大的灵活性。

3. **"约定优于配置"的威力**：通过 `@Component` + 包扫描，开发者几乎不需要写任何配置。但背后的 `ClassPathBeanDefinitionScanner` 需要处理 filesystem/JAR 两种协议、递归扫描、条件过滤等边界情况。

4. **动态代理是 AOP 的基础，但不是全部**：`ReflectiveMethodInvocation` 的通知链设计才是 AOP 的精髓——它用责任链模式让 Before/After/AfterReturning/Throws 四种通知以正确的顺序执行。

---

> **项目仍在完善中**。如果你对某个模块的实现感兴趣，欢迎直接看源码——每个文件都保持在 100 行以内，读起来不会太累。最好的学习方式永远是：**Read the Source, Luke.**
