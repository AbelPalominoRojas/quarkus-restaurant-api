package com.ironman.restaurant.controller.exception;

import static com.ironman.restaurant.controller.exception.ExceptionConstant.*;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;

/** Handles framework errors such as malformed JSON (400), unknown routes (404) or bad methods. */
@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {
  @Override
  public Response toResponse(WebApplicationException exception) {
    int status = exception.getResponse().getStatus();

    var message =
        switch (status) {
          case 400 -> MESSAGE_INVALID_INPUT_DATA;
          case 404 -> MESSAGE_RESOURCE_NOT_FOUND;
          default -> status >= 500 ? MESSAGE_UNEXPECTED_ERROR : MESSAGE_REQUEST_NOT_PROCESSABLE;
        };

    return Response.status(status).entity(new ExceptionResponse(message, List.of())).build();
  }
}
