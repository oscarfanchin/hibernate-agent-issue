package com.example.hibernate_issue;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class DataEntity extends NormalMappedSuperclass {

	@Id long id;
}
