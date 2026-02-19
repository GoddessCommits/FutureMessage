package com.yourcompany.message.api;

import com.yourcompany.message.model.ScheduledMessage;
import com.yourcompany.message.model.enums.MessageStatus;
import com.yourcompany.message.service.ScheduledMessageService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ScheduledMessageAPI {

    @Inject
    ScheduledMessageService service;


    /**
     * Endpoint to schedule a new message.
     * Maps to your service.scheduleNewMessage(messageDto)
     */
    @POST
    public Response createMessage(final ScheduledMessage messageDto) {
        service.createNewMessage(messageDto);
        return Response.status(Response.Status.CREATED).build();
    }

    @GET
    public Response getMessages(@QueryParam("status") MessageStatus status) {
        List<ScheduledMessage> messages;

        if (status != null) {
            messages = service.getMessagesByStatus(status);
        } else {
            messages = service.getAllMessages();
        }
        return Response.ok(messages).build();
    }

    /**
     * Endpoint to manually trigger the processing of pending messages.
     * Maps to your service.ProcessPendingMessages()
     */
    @POST
    @Path("/process")
    public Response triggerProcessing() {
        service.processPendingMessages();
        return Response.accepted().entity("Processing triggered").build();
    }
}
