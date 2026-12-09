package com.ironman.restaurant.controller.exception;

import static com.ironman.restaurant.controller.exception.ExceptionConstant.MESSAGE_UNEXPECTED_ERROR;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;
import org.jboss.logging.Logger;

/** Last line of defense: logs the cause and hides internal details from the client. */
@Provider
public class UnhandledExceptionMapper implements ExceptionMapper<Throwable> {

  private static final Logger LOG = Logger.getLogger(UnhandledExceptionMapper.class);

  @Override
  public Response toResponse(Throwable exception) {
    LOG.error("Unhandled exception", exception);

    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
        .entity(new ExceptionResponse(MESSAGE_UNEXPECTED_ERROR, List.of()))
        .build();
  }
}
