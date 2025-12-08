package org.example;

public interface IngestService {

     void  handleIngest (String contentType, String tenantHeader, String body)
            throws BadRequestException, InternalErrorException;
}
