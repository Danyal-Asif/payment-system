package com.learning.paymentsystem.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "processed_events")
public class ProcessedEvent {

	@Id
	@Column(name = "event_id", length = 150)
	private String eventId;

	@Column(nullable = false)
	private String eventType;

	@Column(nullable = false)
	private LocalDateTime processedAt;

	protected ProcessedEvent() {
	}

	public ProcessedEvent(String eventId, String eventType) {
		this.eventId = eventId;
		this.eventType = eventType;
		this.processedAt = LocalDateTime.now();
	}

	public String getEventId() {
		return eventId;
	}

	public void setEventId(String eventId) {
		this.eventId = eventId;
	}

	public String getEventType() {
		return eventType;
	}


}
