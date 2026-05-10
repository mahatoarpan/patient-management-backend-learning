package com.pm.billingservice.grpc;

import billing.BillingServiceGrpc;
import billing.BillingRequest;
import billing.BillingResponse;
import io.grpc.stub.StreamObserver;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@Slf4j
@GrpcService
public class BillingGrpcService extends BillingServiceGrpc.BillingServiceImplBase {
    
    @Override
    public void createBillingAccount(BillingRequest billingRequest, 
                                     StreamObserver<BillingResponse> responseObserver) {
        
        log.info("createBillingAccount request received {}", billingRequest.toString());
        
        // Simulate billing account creation logic
        BillingResponse response = BillingResponse.newBuilder()
                .setAccountId("ACC123456")
                .setStatus("ACTIVE")
                .build();
        
        responseObserver.onNext(response);
        responseObserver.onCompleted();
        
    }
}
