package com.shibananda.dto.resource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResourceRequest {

	@NotBlank(message = "Resource name is required")
	@Size(max = 150, message = "Resource name must not exceed 150 characters")
	private String name;

	@Size(max = 500, message = "Description must not exceed 500 characters")
	private String description;

	private boolean available;

	public ResourceRequest() {
	}

	public ResourceRequest(String name, String description, boolean available) {
		this.name = name;
		this.description = description;
		this.available = available;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isAvailable() {
		return available;
	}

	public void setAvailable(boolean available) {
		this.available = available;
	}
}