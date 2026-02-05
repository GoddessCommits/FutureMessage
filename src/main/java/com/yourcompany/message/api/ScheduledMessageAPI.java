package com.yourcompany.message.api;

//TODO think of enpoints you want

import com.yourcompany.message.model.ScheduledMessage;
import com.yourcompany.message.service.ScheduledMessageService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ScheduledMessageAPI {

    @Inject
    ScheduledMessageService service;

    /**
     * Endpoint to schedule a new message.
     * Maps to your service.scheduleNewMessage(messagedto)
     */
    @POST
    public Response schedule(final ScheduledMessage messageDto) {
        service.scheduleNewMessage(messageDto);
        return Response.status(Response.Status.CREATED).build();
    }

    /**
     * Endpoint to manually trigger the processing of pending messages.
     * Maps to your service.ProcessPendingMessages()
     */
    @POST
    @Path("/process")
    public Response triggerProcessing() {
        service.ProcessPendingMessages();
        return Response.accepted().entity("Processing triggered").build();
    }
}