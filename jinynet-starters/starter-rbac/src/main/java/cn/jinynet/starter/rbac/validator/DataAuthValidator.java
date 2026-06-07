package cn.jinynet.starter.rbac.validator;

import cn.jinynet.starter.common.helper.SpringHelper;
import cn.jinynet.starter.rbac.annotation.DataAuth;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 基于jakarta.validation.ConstraintValidator的数据权限校验器
 *
 * @author jinty
 */
public class DataAuthValidator implements ConstraintValidator<DataAuth, Object> {
    private DataAuthService validateService;

    @Override
    public void initialize(DataAuth constraintAnnotation) {
        Class<? extends DataAuthService> service = constraintAnnotation.service();
        validateService = SpringHelper.getBean(service);
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(Object data, ConstraintValidatorContext constraintValidatorContext) {
        validateService.checkAuth(data);
        return true;
    }
}
