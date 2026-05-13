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
