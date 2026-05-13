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

    private final GreetingService greetingService;

    @Autowired
    public PaymentController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    public String greet() { return greetingService.greet(); }
}

class DependencyInjectionTest {

    @Test
    void qualifierShouldSelectCorrectBean() {
        AnnotationConfigApplicationContext ctx =
                new AnnotationConfigApplicationContext("com.minispring.integration");

        PaymentController controller = ctx.getBean(PaymentController.class);
        assertEquals("Alipay", controller.checkout());
        assertEquals("Hello from Mini Spring!", controller.greet());

        ctx.close();
    }
}
