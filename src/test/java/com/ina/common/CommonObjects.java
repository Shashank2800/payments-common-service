package com.ina.common;

import java.time.LocalDate;
import java.util.UUID;

import com.ina.common.model.ApiInContext;
import com.ina.common.model.DeviceMetadata;

public class CommonObjects {

	public ApiInContext buildApiInContext() {
		return ApiInContext.builder().inputRefId(UUID.randomUUID().toString()).timeStamp(LocalDate.now().toString()).build();
	}
	
	public DeviceMetadata buildDeviceMetadata() {
		return DeviceMetadata.builder().deviceId(UUID.randomUUID().toString()).build();
	}
}
