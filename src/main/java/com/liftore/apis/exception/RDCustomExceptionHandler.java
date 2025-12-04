package com.liftore.apis.exception;

import com.liftore.apis.service.IRDFileService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@ControllerAdvice
public class RDCustomExceptionHandler {
    @Value("${file.load.path}")
    private String LOAD_PATH;
    private Logger logger = LoggerFactory.getLogger(RDCustomExceptionHandler.class);
    private final IRDFileService fileService;

    public RDCustomExceptionHandler(IRDFileService fileService) {
        this.fileService = fileService;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException e) {
        logger.error("Exception in MethodArgumentNotValidException ", e);
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RDUnAuthorizedException.class)
    public ResponseEntity<RDExceptionResponse> handleUnAuthorizeException(RDUnAuthorizedException e) {
        logger.error("Exception in MethodArgumentNotValidException ", e);
        RDExceptionResponse exceptionResponse = new RDExceptionResponse(HttpStatus.UNAUTHORIZED.ordinal(), e.getMessage());
        return new ResponseEntity<>(exceptionResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<RDExceptionResponse> usernameNotFoundException(UsernameNotFoundException e) {
        logger.error("Exception in MethodArgumentNotValidException ", e);
        RDExceptionResponse exceptionResponse = new RDExceptionResponse(HttpStatus.UNAUTHORIZED.ordinal(), e.getMessage());
        return new ResponseEntity<>(exceptionResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(RDBaseException.class)
    public ResponseEntity<RDExceptionResponse> handleBaseException(RDBaseException e) {
        HttpStatus httpStatus = null;
        try {
            httpStatus = HttpStatus.valueOf(e.getStatusCode());
        } catch (Exception ex) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        RDExceptionResponse response = new RDExceptionResponse(
                httpStatus.value(),
                e.getMessage()
        );
        return new ResponseEntity<>(response, httpStatus);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<RDExceptionResponse> handleGeneralException(Exception e) {
        logger.error("Exception in MethodArgumentNotValidException ", e);
        RDExceptionResponse response = new RDExceptionResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                e.getMessage()
        );
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<?> NoResourceFoundException(HttpServletRequest request, NoResourceFoundException e) {
        String requestURL = request.getRequestURI(); // Get the request URL
        logger.warn("No handler found for URL: {}", requestURL);

        if (requestURL.startsWith(LOAD_PATH)) {
            ResponseEntity<?> response = fileService.handleImageProcessing(requestURL);

            if (response != null && response.getBody() instanceof byte[]) {
                return ResponseEntity.ok()
                        .contentType(Objects.requireNonNull(response.getHeaders().getContentType())) // Preserves the content type (e.g., image/jpeg)
                        .body(response.getBody());
            } else if (response != null && response.getBody() instanceof String) {
                return ResponseEntity.ok((String) response.getBody()); // Cast and return the processed image or response
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Image processing failed.");
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Resource not found");
    }
}