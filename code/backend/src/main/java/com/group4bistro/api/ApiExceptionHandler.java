package com.group4bistro.api;

import com.group4bistro.domain.auth.NotAuthorizedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Turns an action the signed-in role may not take (a kitchen command, or an
 * order move such as a waiter marking food ready) into a 403 with an error
 * message, for every controller, so the controllers themselves stay thin.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(NotAuthorizedException.class)
    public ResponseEntity<ErrorResponse> notAuthorized(NotAuthorizedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(e.getMessage()));
    }
}
