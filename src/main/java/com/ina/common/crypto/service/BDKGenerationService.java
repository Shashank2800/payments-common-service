package com.ina.common.crypto.service;


import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.crypto.config.PropertyConfig;
import com.ina.common.crypto.entity.ServerKey;
import com.ina.common.crypto.model.keys.*;
import com.ina.common.crypto.repository.ServerKeyRepository;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.ina.common.constants.AppConstants.CRYPTO;
import static com.ina.common.constants.AppConstants.HSM_VARIABLE;
import static com.ina.common.constants.AppErrorConstants.*;
import static com.ina.common.crypto.util.CryptoUtils.certHandlerException;
import static com.ina.common.crypto.util.CryptoUtils.getApiOutContext;

@Slf4j
@Service
public class BDKGenerationService {

    @Autowired
    HttpConnectionManager connectionManager;

    private final PropertyConfig propertyConfig;

    private final InaPayMessages messages;

    private final ServerKeyRepository serverKeyRepository;

    public BDKGenerationService(PropertyConfig propertyConfig, InaPayMessages messages,
                                ServerKeyRepository serverKeyRepository) {
        this.propertyConfig = propertyConfig;
        this.messages = messages;
        this.serverKeyRepository = serverKeyRepository;
    }

    public BDKGenerationCommonResponse generateBDKKey(String serverType, String inputReferenceId) {

        log.info("Started generated BDK key......!");

        BDKGenerationCommonResponse bdkGenerationCommonResponse;

        try {
            boolean bdkKeyIsNotExisted = serverKeyRepository
                    .existsByKeyTypeAndKeyAlias("AES", "SERVER_BDK");

            if (bdkKeyIsNotExisted) {
                serverKeyRepository.deleteByKeyTypeAndKeyAlias("AES", "SERVER_BDK");
            }
            bdkGenerationCommonResponse = getBdkGenerationCommonResponse(serverType, inputReferenceId);
            return bdkGenerationCommonResponse;

        } catch (CommonValidationException e) {
            throw certHandlerException(inputReferenceId,
                    BDK_KEY_GENERATION_FAILED, messages.get(BDK_KEY_GENERATION_FAILED));
        }
    }

    private BDKGenerationCommonResponse getBdkGenerationCommonResponse(String serverType, String inputReferenceId) {
        log.info("BDK generation.....!");

        BDKGenerationCommonResponse bdkGenerationCommonResponse;
        ApiOutContext apiOutContext;

        BDKGenerationRequest bdkGenerationRequest = BDKGenerationRequest.builder()
                .algo("A128")
                .use_mode("DERIV")
                .key_type("BDK")
                .build();

        BDKGenerationResponse bdkGenerationResponse = callApiToGenerateKeyPair(bdkGenerationRequest, inputReferenceId);

        String issuerId = propertyConfig.getIssuerDetails().get(serverType);
        bdkGenerationCommonResponse =
                saveBDKKeyIntoDB(bdkGenerationResponse, "SERVER_BDK", serverType, issuerId);

        apiOutContext = getApiOutContext(inputReferenceId, BDK_KEY_GENERATION_SUCCESS,
                messages.get(BDK_KEY_GENERATION_SUCCESS), messages.get(SUCCESS_CODE));
        bdkGenerationCommonResponse.setApiOutContext(apiOutContext);

        return bdkGenerationCommonResponse;
    }

    private BDKGenerationResponse callApiToGenerateKeyPair(BDKGenerationRequest bdkGenerationRequest, String inputReferenceId) {
        try {
            ClientService<BDKGenerationRequest, BDKGenerationResponse> clientService = generateBDKFromHSM(inputReferenceId);
            log.info("Key pair generation request : {}", bdkGenerationRequest.toString());
            // Calling Api and getting response
            return clientService.process(bdkGenerationRequest, BDKGenerationResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId,
                    BDK_KEY_GENERATION_FAILED, messages.get(BDK_KEY_GENERATION_FAILED));
        }
    }

    private ClientService<BDKGenerationRequest, BDKGenerationResponse> generateBDKFromHSM(String inputReferenceId) {
        Map<String, String> headers = new HashMap<>();
        headers.put("inputRefId", inputReferenceId);

        // Prepare client service connection
        return new ClientService<>(
                connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                propertyConfig.getCryptoConfig().getPathToGenerateKey()
                        + HSM_VARIABLE
                        + propertyConfig.getCryptoConfig().getHsmName(), CRYPTO, headers);
    }


    public BDKGenerationCommonResponse injectAcquirerBDK(InjectBDKRequest request, String inputReferenceId) {

        log.info("Started injecting keys into DB......!");

        BDKGenerationCommonResponse bdkGenerationCommonResponse;
        ApiOutContext apiOutContext;

        BDKGenerationResponse bdkGenerationResponse = new BDKGenerationResponse();

        bdkGenerationResponse.setKey_lmk(request.getKey());
        bdkGenerationResponse.setKcv(request.getKcv());

        boolean isKeyExisted = serverKeyRepository
                .existsByCertIssuerIdAndKeyAlias(request.getIssuerId(), request.getKeyAlias());

        if(isKeyExisted){
            log.info("Delete existing keys from DB of existing in DB....!");
            serverKeyRepository.deleteByCertIssuerIdAndKeyAlias(request.getIssuerId(), request.getKeyAlias());
        }

        bdkGenerationCommonResponse = saveBDKKeyIntoDB(bdkGenerationResponse, request.getKeyAlias(),
                request.getIssuer(), request.getIssuerId());

        apiOutContext = getApiOutContext(inputReferenceId, BDK_KEY_GENERATION_SUCCESS,
                messages.get(BDK_KEY_GENERATION_SUCCESS), messages.get(SUCCESS_CODE));
        bdkGenerationCommonResponse.setApiOutContext(apiOutContext);
        return bdkGenerationCommonResponse;
    }


    private BDKGenerationCommonResponse saveBDKKeyIntoDB(BDKGenerationResponse bdkKey, String keyAlias, String issuer, String issuerId) {
        log.info("Started saving into DB...!");
        BDKGenerationCommonResponse response = new BDKGenerationCommonResponse();
        ServerKey serverKey = ServerKey.builder()
                .certIssuer(issuer)
                .certIssuerId(issuerId)
                .keyType(keyAlias.equalsIgnoreCase("SERVER_BDK") ? "AES" : "TDES")
                .keyAlias(keyAlias)
                .keyExpiry(new Timestamp(System.currentTimeMillis() + 2 * Long.parseLong(propertyConfig.getKeyExpiryInMilliSeconds())))
                .keyContent(prepareKeyContent(bdkKey))
                .enteredBy("SERVER")
                .entryDate(new Timestamp(System.currentTimeMillis()))
                .updateBy("SERVER")
                .updatedDate(new Timestamp(System.currentTimeMillis()))
                .build();
        serverKeyRepository.save(serverKey);
        log.info("Saved to db successfully.....!");
        response.setBdkGenerationResponse(bdkKey);
        return response;
    }

    private String prepareKeyContent(BDKGenerationResponse bdkGenerationResponse) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("key_lmk", bdkGenerationResponse.getKey_lmk())
                .put("kcv", bdkGenerationResponse.getKcv());
        return jsonObject.toString();
    }

    public ServerKeysResponse getBDKKeys(String inputRefId){

        log.info("Retrieve the server keys from DB......!");


        ServerKeysResponse serverKeysResponse = new ServerKeysResponse();

        try {
            List<ServerKey> serverKeysExistedInDB = serverKeyRepository.findAll();

            log.info("Retrieved list from DB : {}", serverKeysExistedInDB);

            if(CollectionUtils.isNotEmpty(serverKeysExistedInDB)){

                List<BDKKeyResponse> serverKeys = serverKeysExistedInDB.stream()
                        .filter(Objects::nonNull)
                        .map(key -> {
                            BDKKeyResponse keyResponse = new BDKKeyResponse();
                            JSONObject jsonObject = new JSONObject(key.getKeyContent());
                            keyResponse.setKey_lmk(jsonObject.getString("key_lmk"));
                            keyResponse.setKcv(jsonObject.getString("kcv"));
                            keyResponse.setIssuerId(key.getCertIssuerId());
                            keyResponse.setKeyType(key.getKeyAlias());
                            return keyResponse;
                        }).collect(Collectors.toList());

                if(CollectionUtils.isNotEmpty(serverKeys)){
                    serverKeysResponse.setServerKeys(serverKeys);
                    serverKeysResponse.setApiOutContext(getApiOutContext(inputRefId, BDK_KEY_FETCHED_SUCCESSFULLY,
                            messages.get(BDK_KEY_FETCHED_SUCCESSFULLY), messages.get(SUCCESS_CODE)));
                    log.info("Retrieved keys  successfully from DB....!");
                } else{
                    serverKeysResponse.setServerKeys(serverKeys);
                    serverKeysResponse.setApiOutContext(getApiOutContext(inputRefId, BDK_KEY_FETCHED_SUCCESSFULLY,
                            messages.get(BDK_KEY_FETCHED_SUCCESSFULLY), messages.get(FAILED_CODE)));
                    log.info("Keys retrieval failed....!");
                }
                return serverKeysResponse;
            } else{
                throw certHandlerException(inputRefId, BDK_KEY_IS_NOT_EXISTED, messages.get(BDK_KEY_IS_NOT_EXISTED));
            }
        } catch (CommonValidationException e) {
            throw certHandlerException(inputRefId, BDK_KEY_IS_NOT_EXISTED, messages.get(BDK_KEY_IS_NOT_EXISTED));
        }
    }
}



