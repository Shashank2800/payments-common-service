package com.ina.common.crypto.service;


import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.crypto.config.PropertyConfig;
import com.ina.common.crypto.entity.DeviceKey;
import com.ina.common.crypto.entity.ServerKey;
import com.ina.common.crypto.model.aekdek.GenerateAEKAndDEKInfo;
import com.ina.common.crypto.model.keys.*;
import com.ina.common.crypto.repository.DeviceKeyRepository;
import com.ina.common.crypto.repository.ServerKeyRepository;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.response.message.InaPayMessages;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;

import static com.ina.common.constants.AppErrorConstants.*;
import static com.ina.common.crypto.util.CryptoUtils.certHandlerException;
import static com.ina.common.crypto.util.CryptoUtils.getApiOutContext;
import static java.util.Objects.nonNull;

@Slf4j
@Service
public class TranslationKeyGenerationService {

    @Autowired
    HttpConnectionManager connectionManager;

    private final PropertyConfig propertyConfig;

    private final InaPayMessages messages;

    private final DeviceKeyRepository deviceKeyRepository;

    private final ServerKeyRepository serverKeyRepository;

    public TranslationKeyGenerationService(PropertyConfig propertyConfig, InaPayMessages messages,
                                           DeviceKeyRepository deviceKeyRepository,
                                           ServerKeyRepository serverKeyRepository) {
        this.propertyConfig = propertyConfig;
        this.messages = messages;
        this.deviceKeyRepository = deviceKeyRepository;
        this.serverKeyRepository = serverKeyRepository;
    }

    public GenerateAEKAndDEKInfo generateBDKKey(String serverType, String inputReferenceId) {

        GenerateAEKAndDEKInfo generateAEKAndDEKInfo = new GenerateAEKAndDEKInfo();

        boolean bdkKeyIsNotExisted = serverKeyRepository.existsByKeyTypeAndKeyAlias("AES", "BDK");

        if (!bdkKeyIsNotExisted) {

            BDKGenerationRequest bdkGenerationRequest = BDKGenerationRequest.builder()
                    .algo("A128")
                    .use_mode("DERIV")
                    .key_type("BDK")
                    .build();

            BDKGenerationResponse bdkGenerationResponse = callApiToGenerateKeyPair(bdkGenerationRequest, inputReferenceId);

            generateAEKAndDEKInfo = saveBDKKeyIntoDB(bdkGenerationResponse, serverType);

        } else {
            throw certHandlerException(inputReferenceId,
                    BDK_KEY_GENERATION_FAILED, messages.get(BDK_KEY_GENERATION_FAILED));
        }
        return generateAEKAndDEKInfo;
    }

    private BDKGenerationResponse callApiToGenerateKeyPair(BDKGenerationRequest bdkGenerationRequest, String inputReferenceId) {
        try {
            // Prepare client service connection
            ClientService<BDKGenerationRequest, BDKGenerationResponse> clientService = new ClientService<>(
                    connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(), propertyConfig.getCryptoConfig().getPathToGenerateKey(), "v1", null);
            log.info("Key pair generation request : {}", bdkGenerationRequest.toString());
            // Calling Api and getting response
            return clientService.process(bdkGenerationRequest, BDKGenerationResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId,
                    BDK_KEY_GENERATION_FAILED, messages.get(BDK_KEY_GENERATION_FAILED));
        }
    }

    private GenerateAEKAndDEKInfo saveBDKKeyIntoDB(BDKGenerationResponse bdkKey, String initiatedServer) {
        GenerateAEKAndDEKInfo response = new GenerateAEKAndDEKInfo();
        ServerKey serverKey = ServerKey.builder()
                .certIssuer(initiatedServer)
                .certIssuerId(propertyConfig.getIssuerDetails().get(initiatedServer))
                .keyType("AES")
                .keyAlias("BDK")
                .keyExpiry(new Timestamp(System.currentTimeMillis() + 2 * Long.parseLong(propertyConfig.getKeyExpiryInMilliSeconds())))
                .keyContent(prepareKeyContent(bdkKey))
                .enteredBy("SERVER")
                .entryDate(new Timestamp(System.currentTimeMillis()))
                .updateBy("SERVER")
                .updatedDate(new Timestamp(System.currentTimeMillis()))
                .build();
        serverKeyRepository.save(serverKey);
        response.setResponseMessage("BDK key is creation successful");
        response.setStatusCode("200");
        return response;
    }

    private String prepareKeyContent(BDKGenerationResponse bdkGenerationResponse) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("key_lmk", bdkGenerationResponse.getKey_lmk())
                .put("kcv", bdkGenerationResponse.getKcv());
        return jsonObject.toString();
    }

    public TranslationKeysResponse getIPEKData(String keysMetaData, String deviceId, String inputReferenceId) {
        TranslationKeysResponse response = new TranslationKeysResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        Map<String, KeysMetadataResponse> responseMap = new HashMap<>();

        try {
            // Convert to key List
            List<String> keys = Arrays.asList(keysMetaData.split(","));

            // Call API and append response
                keys.forEach(key ->
                    generateIPEKData(key, deviceId, inputReferenceId, responseMap));

            response.setDataEncKey(nonNull(responseMap.get("DATA_ENC")) ? responseMap.get("DATA_ENC") : null);
            response.setPinKey(nonNull(responseMap.get("PIN")) ? responseMap.get("PIN") : null);
            response.setMacKey(nonNull(responseMap.get("MAC")) ? responseMap.get("MAC") : null);

            apiOutContext = getApiOutContext(inputReferenceId, TRANSLATION_KEY_CREATION_SUCCESSFUL,
                    messages.get(TRANSLATION_KEY_CREATION_SUCCESSFUL), messages.get(SUCCESS_CODE));
        } catch (CommonValidationException ce){
            throw ce;
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId,
                    TRANSLATION_KEY_CREATION_FAILED, messages.get(TRANSLATION_KEY_CREATION_FAILED));
        }
        response.setApiOutContext(apiOutContext);
        return response;
    }


    public void generateIPEKData(String keyType, String deviceId,
                                 String inputReferenceId, Map<String, KeysMetadataResponse> responseMap) {

        String serverBDKLmkKey = getServerBDKLmkKey();

        String iksn = generate16DigitRandomNumber();

        String derivedLMK = getDerivedKey(deviceId, inputReferenceId, "derived_key");

        IPEKGenerationRequest ipekGenerationRequest = IPEKGenerationRequest.builder()
                .algo("A128")
                .use_mode("DERIV")
                .bdk_lmk(serverBDKLmkKey)
                .iksn(iksn)
                .build();

        // Generate IPEK and save IPEK LMK key to DataBase
        IPEKGenerationResponse ipekGenerationResponse = callApiToGenerateIPEKData(ipekGenerationRequest, inputReferenceId);
        IPEKKeyResponse ipekKeyResponse = updateIPEKDataIntoDB(ipekGenerationResponse, deviceId, inputReferenceId, keyType);

        KeysMetadataResponse keysMetadataResponse = new KeysMetadataResponse();
        if (ipekKeyResponse.getApiOutContext().getStatus().equalsIgnoreCase(messages.get(SUCCESS_CODE))) {
            ExportTR31Response exportTR31Response = getKeysMetadataResponse(ipekGenerationResponse, derivedLMK, inputReferenceId);
            log.info("Tr31 data with Base64 Url encoded String : {} ", exportTR31Response.getKey_zmk());
            keysMetadataResponse.setData(Base64UrlEncodeToTr31HexFormat(exportTR31Response.getKey_zmk()));
            keysMetadataResponse.setIksn(iksn);
            responseMap.put(keyType, keysMetadataResponse);
        }
    }

    private String Base64UrlEncodeToTr31HexFormat(String base64UrlEncodedString){
        byte[] decodedBytes = Base64.getUrlDecoder().decode(base64UrlEncodedString);
        log.info("Tr31 data after decode : {} ", new String(decodedBytes));
        return new String(decodedBytes);
    }

    private ExportTR31Response getKeysMetadataResponse(IPEKGenerationResponse ipekGenerationResponse, String derivedLMK, String inputReferenceId) {
        log.info("IPEK LMK key :{}", ipekGenerationResponse.getIpek_lmk());
        log.info("Derived transport key :{}", derivedLMK);
        ExportTR31Request tr31Request = ExportTR31Request.builder()
                .key_lmk(ipekGenerationResponse.getIpek_lmk())
                .zmk_lmk(derivedLMK)
                .build();

        return callApiToExportTR31Key(tr31Request, inputReferenceId);
    }

    private IPEKGenerationResponse callApiToGenerateIPEKData(IPEKGenerationRequest ipekGenerationRequest, String inputReferenceId) {
        try {
            // Prepare client service connection
            ClientService<IPEKGenerationRequest, IPEKGenerationResponse> clientService = new ClientService<>(
                    connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                    propertyConfig.getCryptoConfig().getPathToGenerateIPEK(), "v1", null);
            log.info("Generate IPEK data : {}", ipekGenerationRequest.toString());
            // Calling Api and getting response
            return clientService.process(ipekGenerationRequest, IPEKGenerationResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId,
                    IPEK_DATA_GENERATION_FAILED, messages.get(IPEK_DATA_GENERATION_FAILED));
        }
    }

    private ExportTR31Response callApiToExportTR31Key(ExportTR31Request exportTR31Request, String inputReferenceId) {
        try {
            // Prepare client service connection
            ClientService<ExportTR31Request, ExportTR31Response> clientService = new ClientService<>(
                    connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                    propertyConfig.getCryptoConfig().getPathToExportTR31Format(), "v1", null);
            log.info("Export ipek lmk to TR31 format : {}", exportTR31Request.toString());
            // Calling Api and getting response
            return clientService.process(exportTR31Request, ExportTR31Response.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId,
                    EXPORT_TR31_IS_FAILED, messages.get(EXPORT_TR31_IS_FAILED));
        }
    }

    private IPEKKeyResponse updateIPEKDataIntoDB(IPEKGenerationResponse ipekGenerationResponse, String deviceId, String inputReferenceId, String keyType) {
        IPEKKeyResponse ipekKeyResponse = new IPEKKeyResponse();

        try {
            saveKeyInfo(ipekGenerationResponse, deviceId, keyType);
            ipekKeyResponse.setIpekGenerationResponse(ipekGenerationResponse);
            ipekKeyResponse.setApiOutContext(getApiOutContext(
                    inputReferenceId, IPEK_DATA_GENERATION_SUCCESS, messages.get(IPEK_DATA_GENERATION_SUCCESS), messages.get(SUCCESS_CODE)));
        } catch (Exception e) {
            ipekKeyResponse.setApiOutContext(getApiOutContext(
                    inputReferenceId, IPEK_DATA_GENERATION_FAILED, messages.get(IPEK_DATA_GENERATION_FAILED), messages.get(FAILED_CODE)));
            throw certHandlerException(inputReferenceId,
                    IPEK_DATA_GENERATION_FAILED, messages.get(IPEK_DATA_GENERATION_FAILED));
        }
        return ipekKeyResponse;
    }

    private void saveKeyInfo(IPEKGenerationResponse ipekGenerationResponse, String deviceId, String keyType) {
        DeviceKey deviceKeyExistedInDB = deviceKeyRepository
                .findByKeyTypeAndKeyAliasAndDeviceId("AES", keyType + "_KEY", deviceId);
        if(nonNull(deviceKeyExistedInDB)){
            deviceKeyRepository.delete(deviceKeyExistedInDB);
        }
        savingIntoDB(ipekGenerationResponse, deviceId, keyType);
    }

    private void savingIntoDB(IPEKGenerationResponse ipekGenerationResponse, String deviceId, String keyType) {
        DeviceKey deviceKey = DeviceKey.builder()
                .deviceId(deviceId)
                .keyType("AES")
                .keyAlias(keyType + "_KEY")
                .keyContent(prepareKeyContentForIpekData(ipekGenerationResponse))
                .keyExpiry(new Timestamp(System.currentTimeMillis() + 300000))
                .enteredBy("SYSTEM")
                .entryDate(new Timestamp(System.currentTimeMillis()))
                .updateBy("SYSTEM")
                .updatedDate(new Timestamp(System.currentTimeMillis()))
                .build();
        deviceKeyRepository.save(deviceKey);
    }

    private String prepareKeyContentForIpekData(IPEKGenerationResponse ipekGenerationResponse) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ipek_lmk", ipekGenerationResponse.getIpek_lmk())
                .put("kcv", ipekGenerationResponse.getKcv())
                .put("ipek_tk", ipekGenerationResponse.getIpek_tk());
        return jsonObject.toString();
    }

    private String getServerBDKLmkKey() {
        String keyContent = serverKeyRepository
                .fetchKeyContentByKeyTypeAndKeyAlias("AES", "BDK");
        JSONObject jsonObject = new JSONObject(keyContent);
        return jsonObject.getString("key_lmk");
    }

    private String getDerivedKey(String deviceId, String inputReferenceId, String requiredKey) {
        DeviceKey deviceKey = deviceKeyRepository.findByKeyTypeAndKeyAliasAndDeviceId("AES", "TRANSPORT_KEY", deviceId);
        Timestamp currentTimestamp = Timestamp.from(Instant.now());
        if(deviceKey.getKeyExpiry().before(currentTimestamp)) {
            throw certHandlerException(inputReferenceId,
                    TRANSPORT_KEY_EXPIRED, messages.get(TRANSPORT_KEY_EXPIRED));
        } else{
            String keyContent = deviceKeyRepository
                    .fetchKeyContentByKeyTypeAndKeyAliasAndDeviceId("AES", "TRANSPORT_KEY", deviceId);
            JSONObject jsonObject = new JSONObject(keyContent);
            return jsonObject.getString(requiredKey);
        }
    }

    public static String generate16DigitRandomNumber() {
        Random random = new SecureRandom();
        BigInteger bigInteger = new BigInteger(53, random); // 53 bits ≈ 16 digits
        return String.format("%016d", bigInteger);
    }

}



