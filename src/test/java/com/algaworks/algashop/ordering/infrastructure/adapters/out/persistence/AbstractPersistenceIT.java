package com.algaworks.algashop.ordering.infrastructure.adapters.out.persistence;

import com.algaworks.algashop.ordering.core.application.security.SecurityChecks;
import com.algaworks.algashop.ordering.infrastructure.config.auditing.SpringDataAuditingConfig;
import com.algaworks.algashop.ordering.utils.TestContainerPostgreSQLConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.UUID;

import static org.mockito.Mockito.when;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestContainerPostgreSQLConfig.class, SpringDataAuditingConfig.class})
@ExtendWith(MockitoExtension.class)
public abstract class AbstractPersistenceIT {

    @MockitoBean
    protected SecurityChecks securityChecks;

    @BeforeEach
    public void setup() {
        when(securityChecks.isAuthenticated()).thenReturn(true);
        when(securityChecks.isMachineAuthenticated()).thenReturn(false);
        when(securityChecks.getAuthenticatedUserId()).thenReturn(UUID.randomUUID());
    }

}