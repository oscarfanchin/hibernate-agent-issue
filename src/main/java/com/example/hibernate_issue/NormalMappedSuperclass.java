package com.example.hibernate_issue;

import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class NormalMappedSuperclass {

	String payload;
}
