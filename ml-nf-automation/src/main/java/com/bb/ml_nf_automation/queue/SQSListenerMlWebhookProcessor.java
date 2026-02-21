package com.bb.ml_nf_automation.queue;


import com.bb.ml_nf_automation.domain.dto.MlWebHookDTO;
import com.bb.ml_nf_automation.domain.dto.SqsWebhookMessageDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageResponse;

import java.util.concurrent.ExecutionException;

@Component
@RequiredArgsConstructor
@Setter
public class SQSListenerMlWebhookProcessor {

    @Value("${aws.sqs.queue.mlWebhook}")
    @Setter(AccessLevel.PROTECTED)
    private String queueEndpoint;

    private final ObjectMapper mapper;

    private final SqsAsyncClient client;

    @Scheduled(fixedDelayString = "5000")
    public void receiveCustomer() throws ExecutionException, InterruptedException {
        ReceiveMessageRequest receiveMessageRequest = ReceiveMessageRequest.builder()
                .queueUrl(queueEndpoint)
                .waitTimeSeconds(10)
                .maxNumberOfMessages(10)
                .build();

        ReceiveMessageResponse receiveMessageResponse = client.receiveMessage(receiveMessageRequest).get();

        if (receiveMessageResponse.hasMessages())
        {
            receiveMessageResponse.messages().forEach(
                    msg -> {
                        try {
                            SqsWebhookMessageDTO webhookMessageDTO = mapper.readValue(
                                        msg.body(),
                                        SqsWebhookMessageDTO.class
                            );

                            MlWebHookDTO event = mapper.readValue(webhookMessageDTO.getPayload(), MlWebHookDTO.class);

                            //PROCESS

                            this.deleteMessage(msg);

                        } catch (JsonProcessingException e) {
                            throw new RuntimeException(e);
                        }
                    }
            );
        }
    }

    private void deleteMessage(Message message){
        DeleteMessageRequest deleteMessageRequest = DeleteMessageRequest.builder()
                .queueUrl(queueEndpoint)
                .receiptHandle(message.receiptHandle())
                .build();

        client.deleteMessage(deleteMessageRequest);
    }
}
