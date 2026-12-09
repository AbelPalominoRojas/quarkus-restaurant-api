package com.ironman.restaurant.controller.exception;

import java.util.List;

public record ExceptionResponse(String message, List<ExceptionDetail> details) {}
