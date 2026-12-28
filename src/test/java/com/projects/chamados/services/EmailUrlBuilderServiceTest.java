package com.projects.chamados.services;

import com.projects.chamados.constants.TechnicianConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static com.projects.chamados.constants.EmailConstants.*;
import static com.projects.chamados.constants.OpenTicketConstants.buildOpenTicketCompleted;
import static com.projects.chamados.constants.OpenTicketConstants.buildOpenTicketInProgress;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class EmailUrlBuilderServiceTest {
    @InjectMocks
    private EmailUrlBuilderService emailUrlBuilderService;

    // adiciona lista de destinatários de e-mails fictícios para testes
    @BeforeEach
    public void setUp(){
        ReflectionTestUtils.setField(emailUrlBuilderService, "emailRecipientAddressList", EMAIL_RECIPIENT_LIST);
    }

    @Test
    public void buildUrlByTicketInProgress(){
        var openTicket = buildOpenTicketInProgress();
        var emailUrl = this.emailUrlBuilderService.buildUrl(openTicket, openTicket.getEquipment());

        assertThat(emailUrl).isEqualTo(EMAIL_URL_WITH_TICKET_IN_PROGRESS);
    }

    @Test
    public void buildUrlByTicketCompleted(){
        var openTicket = buildOpenTicketCompleted(TechnicianConstants.TECHNICIAN_ONE);
        var emailUrl = this.emailUrlBuilderService.buildUrl(openTicket, openTicket.getEquipment());

        assertThat(emailUrl).isEqualTo(EMAIL_URL_WITH_TICKET_COMPLETED);
    }
}
