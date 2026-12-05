package com.learning.paymentsystem.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="outbox_events")
public class OutboxEvent {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable=false)
	private String eventType;
	
	@Column(nullable=false)
	private String aggregateId;
	
	@Column(nullable=false,columnDefinition = "TEXT")
	private String payload;
	
	@Column(nullable=false)
	private String status="PENDING";
	
	@Column(nullable=false)
	private LocalDateTime createdAt;
	
	private LocalDateTime publishedAt;
	
	protected OutboxEvent() {}

	public OutboxEvent(String eventType, String aggregateId, String payload) {
		this.eventType = eventType;
		this.aggregateId = aggregateId;
		this.payload = payload;
		this.status = "PENDING";
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public String getEventType() {
		return eventType;
	}

	public String getAggregateId() {
		return aggregateId;
	}

	public String getPayload() {
		return payload;
	}

	public String getStatus() {
		return status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public LocalDateTime getPublishedAt() {
		return publishedAt;
	}
	
	public void markPublished() {
		this.status="PUBLISHED";
		this.publishedAt=LocalDateTime.now();
	}
	
}
