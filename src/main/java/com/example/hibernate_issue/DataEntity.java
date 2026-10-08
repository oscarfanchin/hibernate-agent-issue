package com.example.hibernate_issue;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;


/**
 * On Beta1 and older snapshots, the test fails as soon as GenericMappedSuperclass is part of the
 * persistence unit. Since Beta2 that depends on discovery order, so DataEntity extends it with a
 * concrete type argument, which fails on every 8.x version tried so far.
 */
@Entity
public class DataEntity extends GenericMappedSuperclass<String> {

	@Id long id;
}
