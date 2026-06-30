package com.project.ecommerce.exceptions;

public class ResourceNotFoundException extends RuntimeException {
    String resourceName;
    String fieldName;
    String field;
    Long fieldId;

    public ResourceNotFoundException() {

    }

    public ResourceNotFoundException(String resourceName, String field, String fieldName) {
        super(String.format("%s not found with %s : %s", resourceName , field, fieldName));

        this.resourceName = resourceName;
        this.field = field;
        this.fieldName = fieldName;

    }
    public ResourceNotFoundException(String fieldName, String field, Long fieldId) {
        super(String.format("%s not found with %s : %d", fieldName , field, fieldId));

        this.fieldName = fieldName;
        this.field = field;
        this.fieldId = fieldId;

    }

}
