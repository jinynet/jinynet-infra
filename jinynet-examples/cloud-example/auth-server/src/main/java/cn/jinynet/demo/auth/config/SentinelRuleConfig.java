package cn.jinynet.demo.auth.config;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.degrade.circuitbreaker.CircuitBreakerStrategy;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * sentinel 规则配置
 *
 * @author jinty
 * @since 1.0
 */

@Component
public class SentinelRuleConfig {

    @PostConstruct
    public void initRules() {
        initFlowRules();
        initDegradeRules();
    }

    private void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        FlowRule loginRule = new FlowRule();
        loginRule.setResource("/auth/login");
        loginRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        loginRule.setCount(50);
        loginRule.setLimitApp("default");
        rules.add(loginRule);


        FlowRule registerRule = new FlowRule();
        registerRule.setResource("/auth/register");
        registerRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        registerRule.setCount(20);
        rules.add(registerRule);

        FlowRule globalRule = new FlowRule();
        globalRule.setResource("/*");
        globalRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        globalRule.setCount(100);
        rules.add(globalRule);

        FlowRuleManager.loadRules(rules);
    }

    private void initDegradeRules() {
        List<DegradeRule> rules = new ArrayList<>();

        DegradeRule loginDegradeRule = new DegradeRule();
        loginDegradeRule.setResource("/auth/login");
        loginDegradeRule.setGrade(CircuitBreakerStrategy.SLOW_REQUEST_RATIO.getType());
        loginDegradeRule.setCount(0.5);
        loginDegradeRule.setTimeWindow(10);
        loginDegradeRule.setMinRequestAmount(10);
        loginDegradeRule.setStatIntervalMs(10000);
        rules.add(loginDegradeRule);

        DegradeRuleManager.loadRules(rules);
    }
}