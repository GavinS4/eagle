package com.eaglebank.api;

import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.service.TxnService;
import com.eaglebank.service.UserService;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@ControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex){
        List<BadRequestDetail> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new BadRequestDetail(fe.getField(), fe.getDefaultMessage(), fe.getCode()))
                .toList();
        return ResponseEntity.badRequest().body(new BadRequestErrorResponse("Invalid details supplied", details));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraint(ConstraintViolationException ex){
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<?> handleForbidden(SecurityException ex){
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("Forbidden"));
    }

    @ExceptionHandler(UserService.NotFoundException.class)
    public ResponseEntity<?> handleNotFound(UserService.NotFoundException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(UserService.ConflictException.class)
    public ResponseEntity<?> handleConflict(UserService.ConflictException ex){
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(TxnService.UnprocessableException.class)
    public ResponseEntity<?> handleUnprocessable(TxnService.UnprocessableException ex){
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleBadRequest(IllegalArgumentException ex){
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage()));
    }
}
