package com.campusapi.mapper;

import com.campusapi.exception.DataNotFoundException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.HashMap;
import java.util.Map;

@Provider
public class DataNotFoundExceptionMapper 
        implements ExceptionMapper<DataNotFoundException> {

    @Override
    public Response toResponse(DataNotFoundException exception) {
        Map<String, Object> error = new HashMap<>();
        error.put("errorMessage", exception.getMessage());
        error.put("errorCode", 404);
        error.put("documentation", "https://campus-api.docs/errors");
        return Response.status(Response.Status.NOT_FOUND)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
