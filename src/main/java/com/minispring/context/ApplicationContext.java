package com.minispring.context;

import com.minispring.core.BeanFactory;

public interface ApplicationContext extends BeanFactory {

    String getApplicationName();

    long getStartupDate();
}
