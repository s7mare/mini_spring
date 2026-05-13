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
