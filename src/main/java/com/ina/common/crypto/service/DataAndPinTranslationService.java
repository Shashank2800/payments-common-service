package com.ina.common.crypto.service;


import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.crypto.config.PropertyConfig;
import com.ina.common.crypto.entity.DeviceKey;
import com.ina.common.crypto.model.translation.*;
import com.ina.common.crypto.repository.DeviceKeyRepository;
import com.ina.common.crypto.repository.ServerKeyRepository;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.response.message.InaPayMessages;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.ina.common.constants.AppConstants.HSM_VARIABLE;
import static com.ina.common.constants.AppErrorConstants.*;
import static com.ina.common.crypto.util.CryptoUtils.certHandlerException;
import static java.util.Objects.nonNull;

@Slf4j
@Service
public class DataAndPinTranslationService {

    @Autowired
    HttpConnectionManager connectionManager;

    private final PropertyConfig propertyConfig;

    private final InaPayMessages messages;

    private final DeviceKeyRepository deviceKeyRepository;

    private final ServerKeyRepository serverKeyRepository;

    public DataAndPinTranslationService(PropertyConfig propertyConfig, InaPayMessages messages,
                                        DeviceKeyRepository deviceKeyRepository,
                                        ServerKeyRepository serverKeyRepository) {
        this.propertyConfig = propertyConfig;
        this.messages = messages;
        this.deviceKeyRepository = deviceKeyRepository;
        this.serverKeyRepository = serverKeyRepository;
    }

   public DataAndPinTranslationResponse dataTranslation(DataAndPinTranslationRequest request, String deviceId, String inputReferenceId){

        DataAndPinTranslationResponse response = new DataAndPinTranslationResponse();

        DeviceKey deviceKey = deviceKeyRepository
                .findByKeyTypeAndKeyAliasAndDeviceId("AES", "DATA_ENC_KEY", deviceId);

       try {
           if(nonNull(deviceKey)){

               String dataIPEKLmkKey = getIPEKLmkKey(deviceKey);

               Track2DataDecryptionRequest track2DataDecryptionRequest = Track2DataDecryptionRequest.builder()
                       .key_lmk(dataIPEKLmkKey)
                       .ksn(request.getTrack2Ksn())
                       .iv("0000000000000000")
                       .encr_mode("CBC")
                       .encr_msg(request.getTrack2Data())
                       .build();

               Track2DataDecryptionResponse transportKeyInfo = callApiToDecryptData(track2DataDecryptionRequest, inputReferenceId);

               PinTranslationResponse pinTranslationResponse = pinTranslation(request, transportKeyInfo.getMsg(), deviceId, inputReferenceId);

               Track2DataEncryptionResponse track2DataEncryptionResponse = encryptTrack2Data(request, transportKeyInfo.getMsg(), deviceId, inputReferenceId);

               response.setEncryptedTrack2Data(track2DataEncryptionResponse.getEncr_msg());
               response.setTranslatedPinData(pinTranslationResponse.getDest_pinblk());

           } else{
               throw certHandlerException(inputReferenceId, DATA_IPEK_KEY_IS_NOT_CREATED, messages.get(DATA_IPEK_KEY_IS_NOT_CREATED));
           }
       } catch (CommonValidationException e) {
           throw e;
       } catch (Exception e){
           throw certHandlerException(inputReferenceId, DATA_AND_PIN_TRANSLATION_FAILED, messages.get(DATA_AND_PIN_TRANSLATION_FAILED));
       }
       return response;
   }


    private Track2DataDecryptionResponse callApiToDecryptData(Track2DataDecryptionRequest transportKeyRequest, String inputReferenceId) {
        try {
            // Prepare client service connection
            ClientService<Track2DataDecryptionRequest, Track2DataDecryptionResponse> clientService = new ClientService<>(
                    connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                    propertyConfig.getCryptoConfig().getPathToDecryptData()
                            + HSM_VARIABLE
                            + propertyConfig.getCryptoConfig().getHsmName(), "v1", null);
            log.info("Request for pki service to decrypt the data: {}", transportKeyRequest.toString());
            // Calling Api and getting response
            return clientService.process(transportKeyRequest, Track2DataDecryptionResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId, TRANSPORT_KEY_CREATION_FAILED, messages.get(TRANSPORT_KEY_CREATION_FAILED));
        }
    }


    public PinTranslationResponse pinTranslation(DataAndPinTranslationRequest request, String decryptedData, String deviceId, String inputReferenceId){

        DeviceKey pinKey = deviceKeyRepository.findByKeyTypeAndKeyAliasAndDeviceId("AES", "PIN_KEY", deviceId);
        if(nonNull(pinKey)){

            String pinIPEKLmkKey = getIPEKLmkKey(pinKey);

            String zpkLmkKey = getZonalLmkKey(request.getAcquireId(), "ZPK_LMK");

            if (StringUtils.isNotBlank(zpkLmkKey)) {
                PinTranslationRequest pinTranslationRequest = PinTranslationRequest.builder()
                        .key_lmk(pinIPEKLmkKey)
                        .ksn(request.getPinKsn())
                        .src_pinblk(request.getPinBlock())
                        .dest_key(zpkLmkKey)
                        .pan(decryptedData)
                        .build();

                return callApiToDecryptPinData(pinTranslationRequest, inputReferenceId);
            } else{
                throw certHandlerException(inputReferenceId, ZPK_KEY_IS_NOT_EXISTED, messages.get(ZPK_KEY_IS_NOT_EXISTED));
            }
        } else{
            throw certHandlerException(inputReferenceId, PIN_IPEK_KEY_IS_NOT_CREATED, messages.get(PIN_IPEK_KEY_IS_NOT_CREATED));
        }

    }

    private PinTranslationResponse callApiToDecryptPinData(PinTranslationRequest transportKeyRequest, String inputReferenceId) {
        try {
            // Prepare client service connection
            ClientService<PinTranslationRequest, PinTranslationResponse> clientService = new ClientService<>(
                    connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                    propertyConfig.getCryptoConfig().getPathToPinTrans()
                            + HSM_VARIABLE
                            + propertyConfig.getCryptoConfig().getHsmName(), "v1", null);
            log.info("Request for pki service to translate pin block: {}", transportKeyRequest.toString());
            // Calling Api and getting response
            return clientService.process(transportKeyRequest, PinTranslationResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId, TRANSPORT_KEY_CREATION_FAILED, messages.get(TRANSPORT_KEY_CREATION_FAILED));
        }
    }

    public Track2DataEncryptionResponse encryptTrack2Data(DataAndPinTranslationRequest request, String decryptedData, String deviceId, String inputReferenceId){

        String zekLmk = getZonalLmkKey(request.getAcquireId(), "ZEK_LMK");
        if(StringUtils.isNotBlank(zekLmk)){
            Track2DataEncryptionRequest track2DataEncryptionRequest = Track2DataEncryptionRequest.builder()
                    .key_lmk(zekLmk)
                    .ksn(request.getPinKsn())
                    .iv("0000000000000000")
                    .encr_mode("CBC")
                    .msg(decryptedData)
                    .build();

            return callApiToEncryptTrack2Data(track2DataEncryptionRequest, inputReferenceId);
        } else{
            throw certHandlerException(inputReferenceId, ZEK_KEY_IS_NOT_EXISTED, messages.get(ZEK_KEY_IS_NOT_EXISTED));
        }

    }

    private Track2DataEncryptionResponse callApiToEncryptTrack2Data(Track2DataEncryptionRequest transportKeyRequest, String inputReferenceId) {
        try {
            // Prepare client service connection
            ClientService<Track2DataEncryptionRequest, Track2DataEncryptionResponse> clientService = new ClientService<>(
                    connectionManager, propertyConfig.getCryptoConfig().getBaseUrl(),
                    propertyConfig.getCryptoConfig().getPathToEncryptData()
                            + HSM_VARIABLE
                            + propertyConfig.getCryptoConfig().getHsmName(), "v1", null);
            log.info("Request for crypto service to encrypt the decrypt track 2 data: {}", transportKeyRequest.toString());
            // Calling Api and getting response
            return clientService.process(transportKeyRequest, Track2DataEncryptionResponse.class);
        } catch (Exception e) {
            throw certHandlerException(inputReferenceId, TRANSPORT_KEY_CREATION_FAILED, messages.get(TRANSPORT_KEY_CREATION_FAILED));
        }
    }

    private String getIPEKLmkKey(DeviceKey deviceKey) {
        JSONObject jsonObject = new JSONObject(deviceKey.getKeyContent());
        return jsonObject.getString("ipek_lmk");
    }

    private String getZonalLmkKey(String issuerId, String keyAlias) {
        String keyContent = serverKeyRepository
                .fetchKeyContentByCertIssuerIdAndKeyTypeAndKeyAlias(issuerId, "TDES", keyAlias);
        JSONObject jsonObject = new JSONObject(keyContent);
        return jsonObject.getString("key_lmk");
    }

    private String getMADABDKLmkKey() {
        String keyContent = serverKeyRepository
                .fetchKeyContentByKeyTypeAndKeyAlias("AES", "MADA_BDK");
        JSONObject jsonObject = new JSONObject(keyContent);
        return jsonObject.getString("key_lmk");
    }


}



