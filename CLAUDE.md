# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

Maven is installed at `/c/Users/29519/.m2/wrapper/dists/apache-maven-3.9.11-bin/6mqf5t809d9geo83kj4ttckcbc/apache-maven-3.9.11/bin`. Prefix all `mvn` commands with `export PATH="<that-path>:$PATH"`.

```bash
# Compile only
mvn compile

# Run all tests (34 tests, 0 failures expected)
mvn clean test

# Run a single test class
mvn test -Dtest=PointcutTest

# Run a single test method
mvn test -Dtest=AopTest#jdkProxyShouldApplyAdviceToInterfaceBasedBean
```

The surefire plugin is configured with `--add-opens java.base/java.lang=ALL-UNNAMED` which is required for CGLIB to work on Java 17+.

## Architecture

This is a from-scratch mini Spring framework (Java 17, Maven, CGLIB 3.3.0). It implements IoC container, DI, and AOP — all annotation-driven, no XML.

### Core Container Hierarchy

```
BeanFactory (interface)
  └── AbstractBeanFactory extends DefaultSingletonBeanRegistry
        └── AbstractAutowireCapableBeanFactory
```

**BeanFactory** declares `getBean(name)`, `getBean(Class<T>)`, `containsBean(name)`.

**AbstractBeanFactory** implements the template method `doGetBean()`: check singleton cache → get BeanDefinition → `createBean()` → register singleton. Also holds `List<BeanPostProcessor>` and provides type-based lookup for `getBean(Class<T>)`.

**AbstractAutowireCapableBeanFactory** holds `Map<String, BeanDefinition> beanDefinitionMap` and implements `createBean()` with the full bean lifecycle:

1. Circular dependency check (`singletonsCurrentlyInCreation`)
2. `createBeanInstance()` — @Bean factory method OR @Autowired constructor OR no-arg constructor (with `setAccessible(true)`)
3. `populateBean()` — @Autowired field injection + @Value property resolution
4. `initializeBean()` — BeanPostProcessor.before → @PostConstruct → BeanPostProcessor.after

`resolvePlaceholder("${key}")` is overridden in the context layer to read from `application.properties`.

### ApplicationContext Hierarchy

```
ApplicationContext extends BeanFactory
  └── ConfigurableApplicationContext (adds refresh/close/registerShutdownHook)
        └── AbstractApplicationContext
              └── AnnotationConfigApplicationContext
```

**AbstractApplicationContext.refresh()** template:
1. `prepareRefresh()` — records startup time
2. `obtainFreshBeanFactory()` — scans classpath via `ClassPathBeanDefinitionScanner`, registers BeanDefinitions
3. `invokeBeanFactoryPostProcessors()` — processes @Configuration classes: registers @Bean methods as separate BeanDefinitions with `factoryBeanName`/`factoryMethodName`
4. `registerBeanPostProcessors()` — eagerly instantiates @Aspect beans (to parse advice before target beans), then registers user-defined BeanPostProcessors, then adds built-in `AspectBeanPostProcessor`
5. `finishBeanFactoryInitialization()` — instantiates all non-lazy singleton beans (skipping BeanPostProcessor types)

**AnnotationConfigApplicationContext** constructor takes base package strings, loads `application.properties`, creates an anonymous `AbstractAutowireCapableBeanFactory` that overrides `resolvePlaceholder` to resolve `${...}` against loaded properties, then calls `refresh()`.

### Bean Lifecycle (full path)

```
scan → BeanDefinition → getBean()
  → doGetBean() → singleton cache check
  → createBean()
    → createBeanInstance()     (constructor or @Bean factory method)
    → populateBean()           (@Autowired fields, @Value)
    → initializeBean()
      → BeanPostProcessor.postProcessBeforeInitialization()
      → @PostConstruct
      → BeanPostProcessor.postProcessAfterInitialization()  ← AOP proxy creation
  → registerSingleton()
```

### @Configuration + @Bean Flow

`@Configuration` is meta-annotated with `@Component`, so config classes are scanned as regular beans. During `invokeBeanFactoryPostProcessors()`, each `@Configuration` class is processed:
- Each `@Bean` method → new `BeanDefinition` with `factoryBeanName` (config class bean name) + `factoryMethodName` (method name)
- At instantiation time, `createBeanInstance()` checks `factoryMethodName != null` → calls `getBean(configBeanName)` to get the config instance → reflecsively invokes the factory method

### AOP Architecture

```
@Aspect class → parseAspectBean() → PointcutAdvisor(Pointcut, Advice)
  → for each @Before/@After/@AfterReturning/@AfterThrowing method

Target bean initialization:
  → AspectBeanPostProcessor.postProcessAfterInitialization()
    → matches any advisor pointcut against bean's methods?
    → DefaultAopProxyFactory.createProxy()
      → has interfaces? → JdkDynamicAopProxy (Proxy.newProxyInstance)
      → no interfaces?  → CglibAopProxy (Enhancer.create)

Method invocation:
  JdkDynamicAopProxy.invoke() / CglibAopProxy.intercept()
    → findMatchingAdvisors(method)
    → ReflectiveMethodInvocation.proceed()
      → BeforeAdvice → target method → AfterReturningAdvice
      → on exception: ThrowsAdvice
      → finally: AfterAdvice
```

**AspectJExpressionPointcut** parses `execution()` expressions manually (step-by-step string parsing, not regex) to handle `..` recursive package wildcards correctly. Format: `execution(returnType package.ClassName.method(params))`.

### Package-Package Accessibility

Tests use package-private classes for bean definitions. The framework uses `setAccessible(true)` extensively to reflectively access package-private constructors, methods, and fields — consistent with how real Spring handles this.

### Annotation Inventory

- `com.minispring.stereotype` — @Component, @Autowired, @Qualifier, @Value, @Scope, @PostConstruct, @PreDestroy, @Configuration, @Bean, @Conditional, Condition
- `com.minispring.aop` — @Aspect, @Before, @After, @AfterReturning, @AfterThrowing, @Around (defined but not yet wired into processor)
