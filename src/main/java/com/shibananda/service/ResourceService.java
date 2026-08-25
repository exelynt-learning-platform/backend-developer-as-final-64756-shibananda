package com.shibananda.service;

import java.util.List;

import com.shibananda.dto.resource.ResourceRequest;
import com.shibananda.dto.resource.ResourceResponse;

public interface ResourceService {
	ResourceResponse createResource(ResourceRequest request);

	ResourceResponse getResourceById(Long id);

	List<ResourceResponse> getAllResources();

	ResourceResponse updateResource(Long id, ResourceRequest request);

	void deleteResource(Long id);
}
