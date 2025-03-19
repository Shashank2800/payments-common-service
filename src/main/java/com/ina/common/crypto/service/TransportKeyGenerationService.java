package com.ina.common.crypto.service;


import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.crypto.config.PropertyConfig;
import com.ina.common.crypto.entity.DeviceKey;
import com.ina.common.crypto.model.keys.TransportKeyInfo;
import com.ina.common.crypto.model.keys.TransportKeyRequest;
import com.ina.common.crypto.model.keys.TransportKeyResponse;
import com.ina.common.crypto.repository.DeviceKeyRepository;
import com.ina.common.response.message.InaPayMessages;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;

import static com.ina.common.constants.AppErrorConstants.*;
import static com.ina.common.crypto.util.CryptoUtils.certHandlerException;
import static com.ina.common.crypto.util.CryptoUtils.getApiOutContext;
import static java.util.Objects.nonNull;

@Slf4j
@Service
public class TransportKeyGenerationService {

    @Autowired
    HttpConnectionManager connectionManager;

    private final PropertyConfig propertyConfig;

    private final InaPayMessages messages;

    private final DeviceKeyRepository deviceKeyRepository;


    public TransportKeyGenerationService(PropertyConfig propertyConfig, InaPayMessages messages, DeviceKeyRepository deviceKeyRepository) {
        this.propertyConfig = propertyConfig;
        this.messages = messages;
        this.deviceKeyRepository = deviceKeyRepository;
    }

    public TransportKeyResponse getTransportKey(String ephemeralKey, String inputReferenceId, String deviceId) {

        TransportKeyResponse transportKeyResponse = new TransportKeyResponse();


        TransportKeyRequest transportKeyRequest = TransportKeyRequest.builder()
                .eph_pk(ephemeralKey)
                .algo(propertyConfig.getAlgoToBeUsed().get("LEAF"))
                .key_type("TMK")
                .use_mode("BOTH")
                .build();

        TransportKeyInfo transportKeyInfo = callApiToGenerateTransportKey(transportKeyRequest, inputReferenceId);
        transportKeyResponse = updateTransportKeyInfo(transportKeyInfo, deviceId, inputReferenceId);

        return transportKeyResponse;
    }

    private TransportKeyResponse updateTransportKeyInfo(TransportKeyInfo transportKeyInfo, String deviceId, String inputReferenceId) {
        TransportKeyResponse transportKeyResponse = new TransportKeyResponse();

        DeviceKey byKeyTypeAndKeyAliasAndDeviceId = deviceKeyRepository
                .findByKeyTypeAndKeyAliasAndDeviceId("AES", "TRANSPORT_KEY", deviceId);

        if(nonNull(byKeyTypeAndKeyAliasAndDeviceId)){
            deviceKeyRepository.delete(byKeyTypeAndKeyAliasAndDeviceId);
        }

        saveKeyInfo(transportKeyInfo, deviceId);

        transportKeyResponse.setTransportKeyInfo(transportKeyInfo);
        transportKeyResponse.setApiOutContext(getApiOutContext(
                inputReferenceId, TRANSPORT_KEY_CREATION_SUCCESSFUL, messages.get(TRANSPORT_KEY_CREATION_SUCCESSFUL), messages.get(SUCCESS_CODE)));

        return transportKeyResponse;
    }

    private void saveKeyInfo(TransportKeyInfo transportKeyInfo, String deviceId) {
        DeviceKey deviceKey = DeviceKey.builder()
                .deviceId(deviceId)
                .keyType("AES")
                .keyAlias("TRANSPORT_KEY")
                .keyContent(prepareKeyContent(transportKeyInfo))
                .keyExpiry(new Timestamp(System.currentTimeMillis() + 300000))
                .enteredBy("SYSTEM")
                .entryDate(new Timestamp(System.currentTimeMillis()))
                .updateBy("SYSTEM")
                .updatedDate(new Timestamp(System.currentTimeMillis()))
                .build();
        deviceKeyRepository.save(deviceKey);
    }

    private String prepareKeyContent(TransportKeyInfo transportKeyInfo) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("derived_key", transportKeyInfo.getDerived_key())
                .put("recp_eph_pk", transportKeyInfo.getRecp_eph_pk())
                .put("kcv", transportKeyInfo.getKcv());
        return jsonObject.toString();
    }


    private TransportKeyInfo callApiToGenerateTransportKey(TransportKeyRequest transportKeyRequest, String inputReferenceId) {
        try {
            // Prepare client service connection
            ClientService<TransportKeyRequest, TransportKeyInfo> clientService = new ClientService<>(
                    connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(), propertyConfig.getCryptoConfig().getPathToGenerateTransportKey(), "v1", null);
            log.info("Request for pki service to generate transport key: {}", transportKeyRequest.toString());
            // Calling Api and getting response
            return clientService.process(transportKeyRequest, TransportKeyInfo.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId, TRANSPORT_KEY_CREATION_FAILED, messages.get(TRANSPORT_KEY_CREATION_FAILED));
        }
    }

    public String getHexTransportKey(String deviceId) {
        DeviceKey deviceKey = deviceKeyRepository.findByKeyTypeAndKeyAliasAndDeviceId("AES", "TRANSPORT_KEY", deviceId);
        Timestamp currentTimestamp = Timestamp.from(Instant.now());
            String keyContent = deviceKeyRepository
                    .fetchKeyContentByKeyTypeAndKeyAliasAndDeviceId("AES", "TRANSPORT_KEY", deviceId);
            JSONObject jsonObject = new JSONObject(keyContent);
        String transKey = jsonObject.getString("derived_key");
        log.info("Generated Trans key: {}", transKey);

        log.info("Generated public key : {}", jsonObject.getString("recp_eph_pk"));
        return transKey;
    }

}



