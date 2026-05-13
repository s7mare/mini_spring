# Mini Spring Framework Design Spec

## Overview

从零实现一个迷你 Spring 框架，具备 IoC 容器、DI 依赖注入、AOP 面向切面编程等核心特性。Java 17 + Maven 单模块，纯注解驱动，参照 Spring 源码的架构分层。

**目标**：既能作为 GitHub 展示项目体现 Java 功底，又可在小型项目中实际使用。

---

## 1. 技术选型

| 决策点 | 选择 |
|--------|------|
| Java 版本 | 17 |
| 构建工具 | Maven |
| 配置方式 | 纯注解驱动 |
| AOP 代理 | JDK 动态代理 + CGLIB 双模式 |

## 2. 包结构与模块职责

```
com.minispring
├── beans/                    — Bean 定义元数据
│   ├── PropertyValue         — 属性键值对
│   ├── PropertyValues        — 属性集合
│   ├── BeanDefinition        — Bean 定义（类名、作用域、init/destroy 方法名、属性列表）
│   └── BeanReference         — Bean 间引用类型标记
│
├── core/                     — 容器核心（BeanFactory 体系）
│   ├── BeanFactory           — 顶层接口：Object getBean(String name)
│   ├── SingletonBeanRegistry — 单例注册表接口
│   ├── DefaultSingletonBeanRegistry — 单例注册表实现（ConcurrentHashMap）
│   ├── AbstractBeanFactory   — 模板方法：getBean() 流程骨架
│   └── AbstractAutowireCapableBeanFactory — 支持自动装配的抽象工厂
│
├── context/                  — 应用上下文
│   ├── ApplicationContext    — 上下文接口（继承 BeanFactory）
│   ├── ConfigurableApplicationContext — 可配置上下文接口
│   ├── AbstractApplicationContext — refresh() 模板方法
│   ├── AnnotationConfigApplicationContext — 注解配置入口（构造时传入扫描包名）
│   └── ClassPathBeanDefinitionScanner — Classpath 扫描器
│
├── stereotype/               — 注解定义
│   ├── Component             — @Component
│   ├── Autowired             — @Autowired
│   ├── Qualifier             — @Qualifier
│   ├── Value                 — @Value("${...}")
│   ├── Scope                 — @Scope("singleton"/"prototype")
│   ├── PostConstruct         — @PostConstruct
│   ├── PreDestroy            — @PreDestroy
│   ├── Conditional           — @Conditional(Class<? extends Condition>)
│   ├── Condition             — 条件判断接口
│   ├── Bean                  — @Bean
│   └── Configuration         — @Configuration
│
├── aop/                      — AOP 模块
│   ├── Pointcut              — 切入点接口
│   ├── AspectJExpressionPointcut — AspectJ execution 表达式解析
│   ├── PointcutAdvisor       — 切面（Pointcut + Advice）
│   ├── BeforeAdvice / AfterAdvice / AfterReturningAdvice / ThrowsAdvice — 通知接口
│   ├── Aspect / Before / After / AfterReturning / AfterThrowing / Around — AOP 注解
│   ├── ProxyFactory          — 代理工厂接口
│   ├── DefaultAopProxyFactory — 默认代理工厂（JDK/CGLIB 选择）
│   ├── JdkDynamicAopProxy    — InvocationHandler 实现
│   ├── CglibAopProxy         — MethodInterceptor 实现
│   └── ReflectiveMethodInvocation — 通知链责任链
│
└── beans/factory/
    └── BeanPostProcessor     — Bean 后处理器接口
```

## 3. 核心继承体系

```
BeanFactory
  └── AbstractBeanFactory
        └── AbstractAutowireCapableBeanFactory

ApplicationContext (继承 BeanFactory)
  └── AbstractApplicationContext
        └── AnnotationConfigApplicationContext
```

---

## 4. IoC 容器——refresh() 流程

```
prepareRefresh()
  → obtainFreshBeanFactory()         // 创建 BeanFactory，扫描 classpath
      → ClassPathBeanDefinitionScanner.scan(basePackages)
          → 找到 @Component/@Configuration 类
          → 提取 @Scope、@Lazy 等元数据
          → 构建 BeanDefinition 并注册
  → invokeBeanFactoryPostProcessors() // 处理 @Configuration 中的 @Bean 方法
  → registerBeanPostProcessors()      // 注册所有 BeanPostProcessor
  → finishBeanFactoryInitialization() // 实例化所有非懒加载单例
```

**扫描策略**：扫描指定包下所有类的 `.class` 文件（基于 ClassLoader 资源路径），过滤带有 `@Component` 或 `@Configuration` 注解的类。

## 5. Bean 生命周期

```
实例化 (Constructor)
  → 属性填充 (populateBean: @Autowired 字段注入 + @Value)
  → BeanPostProcessor.postProcessBeforeInitialization()
  → @PostConstruct
  → BeanPostProcessor.postProcessAfterInitialization()  ← AOP 代理在此创建
  → 存入单例池 (singletonObjects)
  → 容器关闭时: @PreDestroy
```

## 6. 依赖注入

- **@Autowired 字段注入**：反射扫描字段，按类型从容器获取依赖
- **@Autowired 构造器注入**：选取标注构造器，解析参数类型获取依赖
- **@Qualifier**：同类型多 Bean 时按名称精确匹配
- **@Value**：从 Properties 文件读取并替换占位符 `${...}`
- **循环依赖检测**：`singletonsCurrentlyInCreation` Set 记录正在创建的 Bean，构造器注入时检测到循环则抛异常

## 7. AOP 设计

### 切入方式
- Bean 初始化完成后，`BeanPostProcessor.postProcessAfterInitialization()` 切入
- `DefaultAopProxyFactory` 根据目标类是否含接口选择 JDK 代理或 CGLIB 代理

### 通知链执行顺序
```
AroundAdvice.proceed()
  → BeforeAdvice.invoke()
  → targetMethod.invoke()
  → AfterReturningAdvice.invoke()
  → AfterAdvice.invoke() (finally)
  → 异常时: AfterThrowingAdvice → AfterAdvice
```

### 切入点表达式
仅支持 `execution(modifiers returnType package.class.method(params))` 精简语法。

## 8. 作用域

| 作用域 | 行为 |
|--------|------|
| Singleton（默认） | 存入 singletonObjects Map，每次 getBean() 返回同一实例 |
| Prototype | 每次创建新实例，不入单例池，不执行销毁回调 |

## 9. 异常体系

- `BeansException` — 基类异常
- `NoSuchBeanDefinitionException` — 找不到 Bean
- `BeanCreationException` — Bean 创建失败
- `CircularDependencyException` — 循环依赖检测
- `AopConfigException` — AOP 配置错误

## 10. 测试策略

### 单元测试
- 各模块独立测试（BeanDefinition 构建、注入逻辑、代理创建、表达式解析）
- Mock 依赖，不启动完整容器

### 集成测试
- 完整 ApplicationContext 启动 + getBean() + 注入验证 + AOP 切面生效验证

### 集成示例项目（sample）

在 `sample/` 子包下放置一个完整的使用演示，既是集成测试也是项目使用文档：

```
场景：一个迷你用户服务系统
├── UserController  — @Component，入口
├── UserService     — 接口（演示 JDK 代理）
├── UserServiceImpl — @Component，实现类
├── OrderService    — @Component，无接口类（演示 CGLIB 代理）
├── AppConfig       — @Configuration + @Bean 手动注册
└── LoggingAspect   — @Aspect，记录所有 service 方法调用
```

**sample 验证清单**：
- [ ] IoC：扫描包启动容器，所有 @Component 被注册
- [ ] DI：UserController 中的 UserService、OrderService 通过 @Autowired 注入
- [ ] @Qualifier：多个同类型 Bean 按名称注入
- [ ] @Value：application.properties 配置值注入
- [ ] Singleton 单例：多次 getBean() 返回同一实例
- [ ] Prototype：@Scope("prototype") 每次新建实例
- [ ] @PostConstruct / @PreDestroy：初始化与销毁回调
- [ ] @Configuration + @Bean：AppConfig 中手动声明 Bean
- [ ] AOP JDK 代理：UserService 方法被切面拦截增强
- [ ] AOP CGLIB 代理：OrderService 方法被切面拦截增强
- [ ] @Conditional：条件性注册 Bean
- [ ] 入口 Main 类：一行代码启动，直观展示用法

### 示例入口代码（期望的最终用法）

```java
public class SampleApp {
    public static void main(String[] args) {
        var ctx = new AnnotationConfigApplicationContext("com.minispring.sample");
        var controller = ctx.getBean(UserController.class);
        controller.run();
        ctx.close();
    }
}
```

## 11. 项目结构

```
mini-spring/
├── pom.xml
├── src/main/java/com/minispring/
│   ├── beans/          — 框架源码（beans、core、context、stereotype、aop）
│   ├── core/
│   ├── context/
│   ├── stereotype/
│   └── aop/
├── src/main/resources/
│   └── application.properties
├── src/test/java/com/minispring/
│   ├── unit/            — 单元测试
│   └── integration/     — 集成测试
├── src/test/java/com/minispring/sample/   — 集成示例项目
│   ├── SampleApp.java
│   ├── controller/UserController.java
│   ├── service/UserService.java
│   ├── service/impl/UserServiceImpl.java
│   ├── service/OrderService.java
│   ├── config/AppConfig.java
│   └── aspect/LoggingAspect.java
├── docs/superpowers/specs/2026-05-13-mini-spring-design.md
└── README.md
```

> 注：sample 放在 `src/test/java` 下，既可被 Maven 测试阶段执行，又独立于框架源码。框架本身无任何 sample 依赖。
