package com.ironman.restaurant.shared.exception;

import java.util.List;

public record ExceptionResponse(String message, List<ExceptionDetail> details) {}
