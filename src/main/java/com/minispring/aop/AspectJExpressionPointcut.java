package com.minispring.aop;

import java.lang.reflect.Method;

/**
 * Parses a simplified AspectJ execution expression.
 * Format: execution(modifiers? returnType package.class.method(params))
 * Examples:
 *   execution(* com.example..*.*(..))
 *   execution(String com.example.*.*(int, ..))
 */
public class AspectJExpressionPointcut implements Pointcut {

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
        // Strip "execution(" prefix and trailing ")"
        String inner = expression.substring("execution(".length(), expression.length() - 1);

        // Split returnType from the rest (first space)
        int firstSpace = inner.indexOf(' ');
        if (firstSpace < 0) {
            throw new AopConfigException("Invalid execution expression: " + expression);
        }
        returnTypePattern = inner.substring(0, firstSpace).trim();
        String methodQualifier = inner.substring(firstSpace + 1).trim();

        // Split params (last '(' ... ')')
        int lastParen = methodQualifier.lastIndexOf('(');
        if (lastParen < 0) {
            throw new AopConfigException("Invalid execution expression: " + expression);
        }
        String classAndMethod = methodQualifier.substring(0, lastParen);
        paramPattern = methodQualifier.substring(lastParen + 1, methodQualifier.length() - 1);

        // Split class/package from method name (last '.')
        int lastDot = classAndMethod.lastIndexOf('.');
        if (lastDot < 0) {
            throw new AopConfigException("Invalid execution expression: " + expression);
        }
        classPattern = classAndMethod.substring(0, lastDot);
        methodPattern = classAndMethod.substring(lastDot + 1);

        // Handle ".." being split: if classPattern ends with ".", the dot
        // between class and method was actually part of ".."
        if (classPattern.endsWith(".")) {
            classPattern += ".";
        }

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
        String typePart = rt;
        int lastSpace = rt.lastIndexOf(' ');
        if (lastSpace >= 0) {
            typePart = rt.substring(lastSpace + 1).trim();
        }
        return typePart.equals("*") || typePart.equals(method.getReturnType().getSimpleName())
            || typePart.equals(method.getReturnType().getName());
    }

    private boolean matchClass(Class<?> targetClass) {
        String targetName = targetClass.getName();
        String regex = buildClassRegex(classPattern);
        return targetName.matches(regex);
    }

    private String buildClassRegex(String pattern) {
        int ddIdx = pattern.indexOf("..");
        if (ddIdx >= 0) {
            String prefix = pattern.substring(0, ddIdx);
            String suffix = pattern.substring(ddIdx + 2);
            String prefixRegex = prefix.replace(".", "\\.").replace("*", "[^.]+");
            if (suffix.isEmpty()) {
                return prefixRegex + "(\\.[^.]+)*";
            }
            String suffixRegex = suffix.replace(".", "\\.").replace("*", "[^.]+");
            return prefixRegex + "(\\.[^.]+)*\\." + suffixRegex;
        }
        return pattern.replace(".", "\\.").replace("*", "[^.]+");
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
        if (params.length == 0 && paramPattern.isEmpty()) return true;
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
