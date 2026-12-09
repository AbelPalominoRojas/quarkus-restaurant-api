package com.ironman.restaurant.exception;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

/** Maps domain errors to RFC 9457 Problem Details. */
@Provider
public class DomainExceptionMapper implements ExceptionMapper<DomainException> {

  @Override
  public Response toResponse(DomainException exception) {
    Status status =
        switch (exception) {
          case ResourceNotFoundException _ -> Status.NOT_FOUND;
          case DuplicateResourceException _ -> Status.CONFLICT;
        };
    return Response.status(status)
        .type("application/problem+json")
        .entity(
            Map.of(
                "title", status.getReasonPhrase(),
                "status", status.getStatusCode(),
                "detail", exception.getMessage()))
        .build();
  }
}
