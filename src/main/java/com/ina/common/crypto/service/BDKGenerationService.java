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
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;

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

        BDKGenerationCommonResponse bdkGenerationCommonResponse = new BDKGenerationCommonResponse();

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
        BDKGenerationCommonResponse bdkGenerationCommonResponse;
        ApiOutContext apiOutContext = new ApiOutContext();

        BDKGenerationRequest bdkGenerationRequest = BDKGenerationRequest.builder()
                .algo("A128")
                .use_mode("DERIV")
                .key_type("BDK")
                .build();

        BDKGenerationResponse bdkGenerationResponse = callApiToGenerateKeyPair(bdkGenerationRequest, inputReferenceId);

        bdkGenerationCommonResponse = saveBDKKeyIntoDB(bdkGenerationResponse, "SERVER_BDK", serverType, propertyConfig.getIssuerDetails().get(serverType));

        apiOutContext = getApiOutContext(inputReferenceId, BDK_KEY_GENERATION_SUCCESS,
                messages.get(BDK_KEY_GENERATION_SUCCESS), messages.get(SUCCESS_CODE));
        bdkGenerationCommonResponse.setApiOutContext(apiOutContext);

        return bdkGenerationCommonResponse;
    }

    private BDKGenerationResponse callApiToGenerateKeyPair(BDKGenerationRequest bdkGenerationRequest, String inputReferenceId) {
        try {
            // Prepare client service connection
            ClientService<BDKGenerationRequest, BDKGenerationResponse> clientService = new ClientService<>(
                    connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                    propertyConfig.getCryptoConfig().getPathToGenerateKey()
                            + HSM_VARIABLE
                            + propertyConfig.getCryptoConfig().getHsmName(), "CRYPTO", null);
            log.info("Key pair generation request : {}", bdkGenerationRequest.toString());
            // Calling Api and getting response
            return clientService.process(bdkGenerationRequest, BDKGenerationResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId,
                    BDK_KEY_GENERATION_FAILED, messages.get(BDK_KEY_GENERATION_FAILED));
        }
    }


    public BDKGenerationCommonResponse injectAcquirerBDK(InjectBDKRequest request, String inputReferenceId) {
        BDKGenerationCommonResponse bdkGenerationCommonResponse;
        ApiOutContext apiOutContext = new ApiOutContext();

        BDKGenerationResponse bdkGenerationResponse = new BDKGenerationResponse();

        bdkGenerationResponse.setKey_lmk(request.getKey());
        bdkGenerationResponse.setKcv(request.getKcv());

        boolean isKeyExisted = serverKeyRepository
                .existsByCertIssuerIdAndKeyAlias(request.getIssuerId(), request.getKeyAlias());
        if(isKeyExisted){
            serverKeyRepository.deleteByCertIssuerIdAndKeyAlias(request.getIssuerId(), request.getKeyAlias());
        }

        bdkGenerationCommonResponse = saveBDKKeyIntoDB(bdkGenerationResponse, request.getKeyAlias(), request.getIssuer(), request.getIssuerId());

        apiOutContext = getApiOutContext(inputReferenceId, BDK_KEY_GENERATION_SUCCESS,
                messages.get(BDK_KEY_GENERATION_SUCCESS), messages.get(SUCCESS_CODE));
        bdkGenerationCommonResponse.setApiOutContext(apiOutContext);
        return bdkGenerationCommonResponse;
    }


    private BDKGenerationCommonResponse saveBDKKeyIntoDB(BDKGenerationResponse bdkKey, String keyAlias, String issuer, String issuerId) {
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
        response.setBdkGenerationResponse(bdkKey);
        return response;
    }

    private String prepareKeyContent(BDKGenerationResponse bdkGenerationResponse) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("key_lmk", bdkGenerationResponse.getKey_lmk())
                .put("kcv", bdkGenerationResponse.getKcv());
        return jsonObject.toString();
    }

    public BDKKeyResponse getBDKKeys(String keyAlias, String inputRefId){
        BDKKeyResponse bdkKeyResponse = new BDKKeyResponse();
        String bdkKey = serverKeyRepository.fetchKeyContentByKeyTypeAndKeyAlias(keyAlias.equalsIgnoreCase("SERVER_BDK") ? "AES" : "TDES", keyAlias);
        if(StringUtils.isNotBlank(bdkKey)){

            JSONObject jsonObject = new JSONObject(bdkKey);
            bdkKeyResponse.setKey_lmk(jsonObject.getString("key_lmk"));
            bdkKeyResponse.setKcv(jsonObject.getString("kcv"));
            bdkKeyResponse.setApiOutContext(getApiOutContext(inputRefId, BDK_KEY_FETCHED_SUCCESSFULLY,
                    messages.get(BDK_KEY_FETCHED_SUCCESSFULLY), messages.get(SUCCESS_CODE)));
            return bdkKeyResponse;
        } else{
            throw certHandlerException(inputRefId, BDK_KEY_IS_NOT_EXISTED, messages.get(BDK_KEY_IS_NOT_EXISTED));
        }
    }
}



