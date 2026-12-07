package org.example;

class ApiException extends RuntimeException {
    final String code;
    ApiException(String code,String message) { super(message); this.code=code; }
}
