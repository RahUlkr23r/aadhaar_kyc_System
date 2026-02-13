// import org.apache.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.ExceptionHandler;
// import org.springframework.web.bind.annotation.RestControllerAdvice;

// import com.aadhaarkyc.application.exception.AadhaarKycException;

// @RestControllerAdvice
// public class GlobalExceptionHandler {

//     @Exception
//     Handler(AadhaarKycException.class)
//     public ResponseEntity<ApiError> handleKycException(AadhaarKycException ex) {

//         ApiError error = ApiError.builder()
//                 .status(HttpStatus.BAD_REQUEST.value())
//                 .error("KYC_ERROR")
//                 .message(ex.getMessage())
//                 .timestamp(System.currentTimeMillis())
//                 .build();

//         return ResponseEntity
//                 .status(HttpStatus.BAD_REQUEST)
//                 .body(error);
//     }

//     @ExceptionHandler(ResourceNotFoundException.class)
//     public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex) {

//         ApiError error = ApiError.builder()
//                 .status(HttpStatus.NOT_FOUND.value())
//                 .error("NOT_FOUND")
//                 .message(ex.getMessage())
//                 .timestamp(System.currentTimeMillis())
//                 .build();

//         return ResponseEntity
//                 .status(HttpStatus.NOT_FOUND)
//                 .body(error);
//     }

//     @ExceptionHandler(UnauthorizedException.class)
//     public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException ex) {

//         ApiError error = ApiError.builder()
//                 .status(HttpStatus.UNAUTHORIZED.value())
//                 .error("UNAUTHORIZED")
//                 .message(ex.getMessage())
//                 .timestamp(System.currentTimeMillis())
//                 .build();

//         return ResponseEntity
//                 .status(HttpStatus.UNAUTHORIZED)
//                 .body(error);
//     }

//     @ExceptionHandler(ForbiddenException.class)
//     public ResponseEntity<ApiError> handleForbidden(ForbiddenException ex) {

//         ApiError error = ApiError.builder()
//                 .status(HttpStatus.FORBIDDEN.value())
//                 .error("FORBIDDEN")
//                 .message(ex.getMessage())
//                 .timestamp(System.currentTimeMillis())
//                 .build();

//         return ResponseEntity
//                 .status(HttpStatus.FORBIDDEN)
//                 .body(error);
//     }

//     @ExceptionHandler(TooManyRequestsException.class)
//     public ResponseEntity<ApiError> handleTooManyRequests(TooManyRequestsException ex) {

//         ApiError error = ApiError.builder()
//                 .status(HttpStatus.TOO_MANY_REQUESTS.value())
//                 .error("TOO_MANY_REQUESTS")
//                 .message(ex.getMessage())
//                 .timestamp(System.currentTimeMillis())
//                 .build();

//         return ResponseEntity
//                 .status(HttpStatus.TOO_MANY_REQUESTS)
//                 .body(error);
//     }

//     @ExceptionHandler(Exception.class)
//     public ResponseEntity<ApiError> handleGeneric(Exception ex) {

//         ApiError error = ApiError.builder()
//                 .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
//                 .error("INTERNAL_SERVER_ERROR")
//                 .message("Something went wrong. Please try again.")
//                 .timestamp(System.currentTimeMillis())
//                 .build();

//         return ResponseEntity
//                 .status(HttpStatus.INTERNAL_SERVER_ERROR)
//                 .body(error);
//     }
// }
