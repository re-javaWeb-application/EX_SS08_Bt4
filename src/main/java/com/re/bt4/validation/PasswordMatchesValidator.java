package com.re.bt4.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, Object> {

    private String passwordField;
    private String confirmPasswordField;
    private String message;

    @Override
    public void initialize(PasswordMatches constraintAnnotation) {
        this.passwordField = constraintAnnotation.passwordField();
        this.confirmPasswordField = constraintAnnotation.confirmPasswordField();
        this.message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        Object password = readProperty(value, passwordField);
        Object confirmPassword = readProperty(value, confirmPasswordField);

        boolean matched = Objects.equals(password, confirmPassword);
        if (!matched) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(confirmPasswordField)
                    .addConstraintViolation();
        }

        return matched;
    }

    private Object readProperty(Object bean, String propertyName) {
        try {
            for (PropertyDescriptor descriptor : Introspector.getBeanInfo(bean.getClass()).getPropertyDescriptors()) {
                if (descriptor.getName().equals(propertyName)) {
                    if (descriptor.getReadMethod() == null) {
                        throw new IllegalArgumentException("Property has no getter: " + propertyName);
                    }
                    return descriptor.getReadMethod().invoke(bean);
                }
            }
        } catch (IntrospectionException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalArgumentException("Cannot read property: " + propertyName, exception);
        }

        throw new IllegalArgumentException("Property not found: " + propertyName);
    }
}
