package org.hibernate.bugs;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class NormalDataEntity extends NormalMappedSuperclass {

	@Id long id;
}
