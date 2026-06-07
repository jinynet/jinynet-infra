package cn.jinynet.starter.mail.event;

import org.springframework.context.ApplicationEvent;

/**
 * 邮件配置改变事件
 *
 * @author jinty
 */
public class EmailConfigChangeEvent extends ApplicationEvent {

    public EmailConfigChangeEvent(Object source) {
        super(source);
    }
}
