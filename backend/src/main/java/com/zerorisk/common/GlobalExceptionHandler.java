package com.zerorisk.common;

import com.zerorisk.auth.exception.InvalidCredentialsException;
import com.zerorisk.auth.exception.NotSignedInException;
import com.zerorisk.auth.exception.UsernameTakenException;
import com.zerorisk.news.exception.NewsException;
import com.zerorisk.order.exception.InsufficientBalanceException;
import com.zerorisk.order.exception.NotEnoughSharesException;
import com.zerorisk.stock.exception.StockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .findFirst()
                .orElse("Invalid request.");
        return new ApiError(message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleUnreadable() {
        return new ApiError("Invalid request.");
    }

    @ExceptionHandler(UsernameTakenException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleUsernameTaken(UsernameTakenException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiError handleInvalidCredentials(InvalidCredentialsException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(NotSignedInException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ApiError handleNotSignedIn(NotSignedInException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleInsufficientBalance(InsufficientBalanceException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(NotEnoughSharesException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleNotEnoughShares(NotEnoughSharesException e) {
        return new ApiError(e.getMessage());
    }

    /** 502 means: our backend is fine, but the service behind it (Marketaux) did not deliver. */
    @ExceptionHandler(NewsException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ApiError handleNews(NewsException e) {
        return new ApiError(e.getMessage());
    }

    /** 404 when the stock does not exist, 502 when Yahoo did not deliver. */
    @ExceptionHandler(StockException.class)
    public ResponseEntity<ApiError> handleStock(StockException e) {
        return ResponseEntity.status(e.getStatus()).body(new ApiError(e.getMessage()));
    }
}
