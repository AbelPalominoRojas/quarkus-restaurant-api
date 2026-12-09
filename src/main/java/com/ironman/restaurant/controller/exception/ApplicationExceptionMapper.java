package com.ironman.restaurant.controller.exception;

import static com.ironman.restaurant.controller.exception.ExceptionConstant.*;

import com.ironman.restaurant.exception.ApplicationException;
import com.ironman.restaurant.exception.ExceptionType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;

@Provider
public class ApplicationExceptionMapper implements ExceptionMapper<ApplicationException> {
  @Override
  public Response toResponse(ApplicationException exception) {
    var detail = new ExceptionDetail(null, exception.getMessage());

    var message = messageFromExceptionType(exception.getExceptionType());
    var response = createExceptionResponse(message, List.of(detail));
    var status = mapToJaxRsExceptionType(exception.getExceptionType());

    return Response.status(status).entity(response).build();
  }

  private ExceptionResponse createExceptionResponse(String message, List<ExceptionDetail> details) {
    return new ExceptionResponse(message, details);
  }

  private String messageFromExceptionType(ExceptionType exceptionType) {
    return switch (exceptionType) {
      case BAD_REQUEST -> MESSAGE_INVALID_INPUT_DATA;
      case NOT_FOUND -> MESSAGE_RESOURCE_NOT_FOUND;
      case CONFLICT -> MESSAGE_BUSINESS_RULE_VIOLATION;
      default -> MESSAGE_UNEXPECTED_ERROR;
    };
  }

  private Response.Status mapToJaxRsExceptionType(ExceptionType exceptionType) {
    return switch (exceptionType) {
      case BAD_REQUEST -> Response.Status.BAD_REQUEST;
      case NOT_FOUND -> Response.Status.NOT_FOUND;
      case CONFLICT -> Response.Status.CONFLICT;
      default -> Response.Status.INTERNAL_SERVER_ERROR;
    };
  }
}
