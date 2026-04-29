package com.ylsdev.library.core.exceptions;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ylsdev.library.core.exceptions.common.MissingParamException;
import com.ylsdev.library.core.exceptions.common.UnsupportedMediaTypeException;
import jakarta.ws.rs.NotAcceptableException;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import com.ylsdev.library.core.exceptions.common.ServerErrorException;
import org.slf4j.LoggerFactory;

import org.slf4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Provider
@Produces(MediaType.APPLICATION_JSON)
public class GlobalExceptionHandler implements ExceptionMapper<Throwable> {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final int ERROR_NOT_FOUND = 1004;
    private static final int ERROR_METHOD_NOT_ALLOWED = 1009;
    private static final int ERROR_JSON_MAPPING = 1019;
    private static final int ERROR_JSON_PARSE = 1020;
    private static final int ERROR_NOT_ACCEPTABLE = 1008;

    @Context
    private HttpHeaders httpHeaders;

    @Context
    private ContainerRequestContext requestContext;

    private static final ObjectMapper mapper = new ObjectMapper();


    @Override
    public Response toResponse(Throwable throwable) {

        throwable.printStackTrace();
        if (throwable instanceof BaseException e) {
            return handleBaseException(e);
        }

        if (throwable instanceof CustomJsonMessageBodyReader.JsonParseCustomException jsonEx) {
            return handleJsonProcessingException(jsonEx.getJsonException());
        }

        if (throwable instanceof CustomJsonMessageBodyReader.JsonMappingCustomException mappingEx) {
            return handleJsonMappingException(mappingEx.getJsonException());
        }

        if (throwable instanceof jakarta.ws.rs.NotFoundException) {
            return handleNotFoundException();
        }
        if (throwable instanceof jakarta.ws.rs.NotAllowedException e) {
            return handleNotAllowedException(e);
        }
        if (throwable instanceof jakarta.ws.rs.NotSupportedException) {
            return handleUnsupportedMediaException();
        }

        if (throwable instanceof jakarta.ws.rs.ProcessingException pe) {
            Throwable cause = pe.getCause();
            while (cause != null) {
                if (cause instanceof JsonParseException jpe) {
                    return handleJsonParseException(jpe);
                }
                if (cause instanceof JsonMappingException jme) {
                    return handleJsonMappingException(jme);
                }
                if (cause instanceof JsonProcessingException jpe) {
                    return handleJsonProcessingException(jpe);
                }
                cause = cause.getCause();
            }
        }

        if (throwable instanceof jakarta.ws.rs.BadRequestException bre) {
            Throwable cause = bre.getCause();
            // Check the entire cause chain
            while (cause != null) {
                if (cause instanceof JsonParseException jpe) {
                    return handleJsonParseException(jpe);
                }
                if (cause instanceof JsonMappingException jme) {
                    return handleJsonMappingException(jme);
                }
                if (cause instanceof JsonProcessingException jpe) {
                    return handleJsonProcessingException(jpe);
                }
                cause = cause.getCause();
            }
            return handleGenericException(bre);
        }

        if (throwable instanceof JsonMappingException mappingEx) {
            return handleJsonMappingException(mappingEx);
        }
        if (throwable instanceof JsonParseException parseEx) {
            return handleJsonParseException(parseEx);
        }
        if (throwable instanceof JsonProcessingException processingEx) {
            return handleJsonProcessingException(processingEx);
        }

        if (throwable instanceof NullPointerException) {
            log.error("Unhandled NullPointerException", throwable);
            return handleNullTypeException();
        }

        if (throwable instanceof NotAcceptableException) {
            return handleNotAcceptableException();
        }

        log.error("Unhandled exception", throwable);
        return handleGenericException(throwable);
    }

    private Response handleBaseException(BaseException e) {
        ErrorModel model = new ErrorModel(
                e.ErrorCode,
                e.getMessage(),
                e.MessageVars,
                e.NumericErrorCode,
                getOriginatingService()
        );

        return buildResponse(model, Response.Status.fromStatusCode(e.StatusCode));
    }

    private Response handleNotFoundException() {
        ErrorModel model = new ErrorModel(
                "errors.com.ylsdev.common.not_found",
                "Sorry, the resource you were trying to find could not be found",
                ERROR_NOT_FOUND,
                getOriginatingService()
        );
        return buildResponse(model, Response.Status.NOT_FOUND);
    }

    private Response handleNotAllowedException(jakarta.ws.rs.NotAllowedException e) {
        Response originalResponse = e.getResponse();
        ErrorModel model = new ErrorModel(
                "errors.com.ylsdev.common.method_not_allowed",
                "Sorry, the resource you were trying to access cannot be accessed with the HTTP method you used.",
                ERROR_METHOD_NOT_ALLOWED,
                getOriginatingService()
        );

        return buildResponse(model, Response.Status.METHOD_NOT_ALLOWED, Map.of("Allow", originalResponse.getHeaderString("Allow")));
    }

    private Response handleUnsupportedMediaException() {
        UnsupportedMediaTypeException serverError = new UnsupportedMediaTypeException();
        ErrorModel model = new ErrorModel(
                serverError.ErrorCode,
                serverError.getMessage(),
                serverError.MessageVars,
                serverError.NumericErrorCode,
                getOriginatingService()
        );
        return buildResponse(model, Response.Status.UNSUPPORTED_MEDIA_TYPE);
    }

    private Response handleJsonMappingException(JsonMappingException ex) {
        List<String> fields = ex.getPath().stream()
                .map(JsonMappingException.Reference::getFieldName)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        ErrorModel model = new ErrorModel(
                "errors.com.ylsdev.common.json_mapping_error",
                "Json mapping failed.",
                fields.toArray(String[]::new),
                ERROR_JSON_MAPPING,
                getOriginatingService()
        );

        return buildResponse(model, Response.Status.BAD_REQUEST);
    }

    private Response handleNullTypeException() {
        MissingParamException serverError = new MissingParamException();
        ErrorModel model = new ErrorModel(
                serverError.ErrorCode,
                serverError.getMessage(),
                serverError.MessageVars,
                serverError.NumericErrorCode,
                getOriginatingService()
        );
        return buildResponse(model, Response.Status.BAD_REQUEST);
    }

    private Response handleGenericException(Throwable e) {
        ServerErrorException serverError = new ServerErrorException((Exception) e);
        ErrorModel model = new ErrorModel(
                serverError.ErrorCode,
                serverError.getMessage(),
                serverError.MessageVars,
                serverError.NumericErrorCode,
                getOriginatingService()
        );
        return buildResponse(model, Response.Status.INTERNAL_SERVER_ERROR);
    }

    private Response handleJsonParseException(JsonParseException ex) {
        String position = "line: " + ex.getLocation().getLineNr() +
                "; column: " + ex.getLocation().getColumnNr();

        ErrorModel model = new ErrorModel(
                "errors.com.ylsdev.common.json_parse_error",
                "Json parse failed.",
                new String[]{ position },
                ERROR_JSON_PARSE,
                getOriginatingService()
        );

        return buildResponse(model, Response.Status.BAD_REQUEST);
    }

    private Response handleJsonProcessingException(JsonProcessingException ex) {
        // Extract location information if available
        String[] messageVars = new String[]{};
        if (ex.getLocation() != null) {
            String position = "line: " + ex.getLocation().getLineNr() +
                    "; column: " + ex.getLocation().getColumnNr();
            messageVars = new String[]{ position };
        }

        ErrorModel model = new ErrorModel(
                "errors.com.ylsdev.common.json_parse_error",
                "Json parse failed.",
                messageVars,
                ERROR_JSON_PARSE,
                getOriginatingService()
        );

        return buildResponse(model, Response.Status.BAD_REQUEST);
    }

    private Response handleNotAcceptableException() {
        ErrorModel model = new ErrorModel(
                "errors.com.ylsdev.common.request_not_acceptable",
                "Sorry your request could not be processed as you do not accept the response type generated by this resource. Please check your Accept header.",
                ERROR_NOT_ACCEPTABLE,
                getOriginatingService()
        );

        return buildResponse(model, Response.Status.NOT_ACCEPTABLE);
    }

    private Response buildResponse(ErrorModel model, Response.Status status) {
        return buildResponse(model, status, Map.of());
    }

    private Response buildResponse(ErrorModel model, Response.Status status, Map<String, Object> headers) {
        Response.ResponseBuilder builder = Response.status(status)
                .header("X-YLSDev-Error-Name", model.ErrorCode)
                .header("X-YLSDev-Error-Code", String.valueOf(model.NumericErrorCode))
                .type(MediaType.APPLICATION_JSON)
                .entity(model);

        headers.forEach(builder::header);

        return builder.build();
    }

    public String getOriginatingService() {
        try {
            return "com.ylsdev.library-service";
        } catch (Exception e) {
            return "unknown";
        }
    }
}
