package com.projects.chamados.services;

import com.projects.chamados.dtos.outputs.OpenTicketOutputDTO;
import com.projects.chamados.enums.OpenTicketStatus;
import com.projects.chamados.exceptions.BadRequestException;
import com.projects.chamados.exceptions.ConflictException;
import com.projects.chamados.exceptions.NotFoundException;
import com.projects.chamados.models.OpenTicket;
import com.projects.chamados.repositories.OpenTicketRepository;
import com.projects.chamados.utils.Constants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.projects.chamados.constants.EquipmentConstants.EQUIPMENT_ID;
import static com.projects.chamados.constants.EquipmentConstants.EQUIPMENT_ONE;
import static com.projects.chamados.constants.OpenTicketConstants.*;
import static com.projects.chamados.constants.TechnicianConstants.TECHNICIAN_ONE;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OpenTicketServiceTest {
    @InjectMocks
    private OpenTicketService openTicketService;

    @Mock
    private OpenTicketRepository openTicketRepository;

    @Mock
    private EquipmentService equipmentService;

    @Mock
    private TechnicianService technicianService;

    @Mock
    private EmailUrlBuilderService emailUrlBuilderService;

    private String getEmailUrl(OpenTicket openTicket) {
        return this.emailUrlBuilderService.buildUrl(openTicket, openTicket.getEquipment());
    }

    @Test
    public void listAllBySearch() {
        var searchTerm = "CH-0001";
        var page = PageRequest.of(0, 10);
        var openTicket = buildOpenTicketInProgress();
        Page<OpenTicket> openTicketPage = new PageImpl<>(List.of(openTicket), page, 1);

        when(this.openTicketRepository
                .findByIdChamadoContainingIgnoreCaseOrEquipment_IdSefitContainingIgnoreCaseOrderByIdChamadoDesc(searchTerm, searchTerm, page))
                .thenReturn(openTicketPage);

        var openTicketList = this.openTicketService.listAllBySearch(searchTerm, page);

        assertThat(openTicketList.total()).isEqualTo(1);
        assertThat(openTicketList.items().getFirst()).isEqualTo(new OpenTicketOutputDTO(openTicket, getEmailUrl(openTicket)));
        assertThat(openTicketList.items().size()).isEqualTo(1);
    }

    @Test
    public void listAllBySearchReturnsEmptyPage() {
        var searchTerm = "Inexistente";
        var page = PageRequest.of(0, 10);

        when(this.openTicketRepository
                .findByIdChamadoContainingIgnoreCaseOrEquipment_IdSefitContainingIgnoreCaseOrderByIdChamadoDesc(searchTerm, searchTerm, page))
                .thenReturn(Page.empty(page));

        var openTicketList = this.openTicketService.listAllBySearch(searchTerm, page);

        assertThat(openTicketList.total()).isEqualTo(0);
        assertThat(openTicketList.items().size()).isEqualTo(0);
    }

    @Test
    public void createInProgress() {
        when(this.openTicketRepository.existsByIdChamado(ID_CHAMADO)).thenReturn(false);
        when(this.technicianService.findAuthenticated()).thenReturn(TECHNICIAN_ONE);
        when(this.equipmentService.findIfExists(EQUIPMENT_ID)).thenReturn(EQUIPMENT_ONE);

        var createdOpenTicket = this.openTicketService.create(IN_PROGRESS_INPUT);

        var captor = ArgumentCaptor.forClass(OpenTicket.class);
        verify(this.openTicketRepository).save(captor.capture());
        var savedOpenTicket = captor.getValue();

        assertThat(savedOpenTicket.getIdChamado()).isEqualTo(ID_CHAMADO);
        assertThat(savedOpenTicket.getStatus()).isEqualTo(OpenTicketStatus.IN_PROGRESS);
        assertThat(savedOpenTicket.getOpenedBy()).isEqualTo(TECHNICIAN_ONE);
        assertThat(savedOpenTicket.getFinishedBy()).isNull();
        assertThat(savedOpenTicket.getEquipment()).isEqualTo(EQUIPMENT_ONE);
        assertThat(createdOpenTicket).isEqualTo(new OpenTicketOutputDTO(savedOpenTicket, getEmailUrl(savedOpenTicket)));
    }

    @Test
    public void createCompletedSetsFinishedByAsAuthenticatedTechnician() {
        when(this.openTicketRepository.existsByIdChamado(ID_CHAMADO)).thenReturn(false);
        when(this.technicianService.findAuthenticated()).thenReturn(TECHNICIAN_ONE);
        when(this.equipmentService.findIfExists(EQUIPMENT_ID)).thenReturn(EQUIPMENT_ONE);

        var createdOpenTicket = this.openTicketService.create(COMPLETED_INPUT);

        var captor = ArgumentCaptor.forClass(OpenTicket.class);
        verify(this.openTicketRepository).save(captor.capture());
        var savedOpenTicket = captor.getValue();

        assertThat(savedOpenTicket.getStatus()).isEqualTo(OpenTicketStatus.COMPLETED);
        assertThat(savedOpenTicket.getOpenedBy()).isEqualTo(TECHNICIAN_ONE);
        assertThat(savedOpenTicket.getFinishedBy()).isEqualTo(TECHNICIAN_ONE);
        assertThat(createdOpenTicket).isEqualTo(new OpenTicketOutputDTO(savedOpenTicket, getEmailUrl(savedOpenTicket)));
    }

    @Test
    public void createThrowsExceptionIdChamadoAlreadyExists() {
        when(this.openTicketRepository.existsByIdChamado(ID_CHAMADO)).thenReturn(true);

        assertThatThrownBy(() -> this.openTicketService.create(IN_PROGRESS_INPUT))
                .isInstanceOf(ConflictException.class)
                .hasMessage(Constants.ID_CHAMADO_ALREADY_EXISTS);

        verify(this.openTicketRepository, never()).save(any(OpenTicket.class));
    }

    @Test
    public void createThrowsExceptionCompletedWithoutEndDateAndEndTime() {
        when(this.openTicketRepository.existsByIdChamado(ID_CHAMADO)).thenReturn(false);

        assertThatThrownBy(() -> this.openTicketService.create(COMPLETED_WITHOUT_END_FIELDS_INPUT))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(Constants.CHECK_THE_END_DATE_AND_END_TIME_FIELDS);

        verify(this.openTicketRepository, never()).save(any(OpenTicket.class));
    }

    @Test
    public void createThrowsExceptionCompletedWithOnlyEndDate() {
        when(this.openTicketRepository.existsByIdChamado(ID_CHAMADO)).thenReturn(false);

        assertThatThrownBy(() -> this.openTicketService.create(COMPLETED_WITH_ONLY_END_DATE_INPUT))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(Constants.CHECK_THE_END_DATE_AND_END_TIME_FIELDS);

        verify(this.openTicketRepository, never()).save(any(OpenTicket.class));
    }

    @Test
    public void createThrowsExceptionInProgressWithEndDateAndEndTime() {
        when(this.openTicketRepository.existsByIdChamado(ID_CHAMADO)).thenReturn(false);

        assertThatThrownBy(() -> this.openTicketService.create(IN_PROGRESS_WITH_END_FIELDS_INPUT))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(Constants.CHECK_THE_END_DATE_AND_END_TIME_FIELDS);

        verify(this.openTicketRepository, never()).save(any(OpenTicket.class));
    }

    @Test
    public void updateByIdKeepingSameIdChamadoDoesNotCheckDuplicity() {
        var existingOpenTicket = buildOpenTicketInProgress();

        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.of(existingOpenTicket));
        when(this.equipmentService.findIfExists(EQUIPMENT_ID)).thenReturn(EQUIPMENT_ONE);

        var updatedOpenTicket = this.openTicketService.updateById(OPEN_TICKET_ID, IN_PROGRESS_INPUT);

        verify(this.openTicketRepository, never()).existsByIdChamado(anyString());
        verify(this.openTicketRepository).save(existingOpenTicket);
        assertThat(updatedOpenTicket).isEqualTo(new OpenTicketOutputDTO(existingOpenTicket, getEmailUrl(existingOpenTicket)));
    }

    @Test
    public void updateByIdChangingIdChamado() {
        var existingOpenTicket = buildOpenTicketInProgress();

        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.of(existingOpenTicket));
        when(this.openTicketRepository.existsByIdChamado(OTHER_ID_CHAMADO)).thenReturn(false);
        when(this.equipmentService.findIfExists(EQUIPMENT_ID)).thenReturn(EQUIPMENT_ONE);

        var updatedOpenTicket = this.openTicketService.updateById(OPEN_TICKET_ID, IN_PROGRESS_OTHER_ID_CHAMADO_INPUT);

        assertThat(existingOpenTicket.getIdChamado()).isEqualTo(OTHER_ID_CHAMADO);
        assertThat(updatedOpenTicket).isEqualTo(new OpenTicketOutputDTO(existingOpenTicket, getEmailUrl(existingOpenTicket)));
        verify(this.openTicketRepository).save(existingOpenTicket);
    }

    @Test
    public void updateByIdThrowsExceptionNotFound() {
        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> this.openTicketService.updateById(OPEN_TICKET_ID, IN_PROGRESS_INPUT))
                .isInstanceOf(NotFoundException.class)
                .hasMessage(Constants.OPEN_TICKET_NOT_FOUND);

        verify(this.openTicketRepository, never()).save(any(OpenTicket.class));
    }

    @Test
    public void updateByIdThrowsExceptionIdChamadoAlreadyExists() {
        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.of(buildOpenTicketInProgress()));
        when(this.openTicketRepository.existsByIdChamado(OTHER_ID_CHAMADO)).thenReturn(true);

        assertThatThrownBy(() -> this.openTicketService.updateById(OPEN_TICKET_ID, IN_PROGRESS_OTHER_ID_CHAMADO_INPUT))
                .isInstanceOf(ConflictException.class)
                .hasMessage(Constants.ID_CHAMADO_ALREADY_EXISTS);

        verify(this.openTicketRepository, never()).save(any(OpenTicket.class));
    }

    @Test
    public void updateByIdThrowsExceptionCompletedWithoutEndDateAndEndTime() {
        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.of(buildOpenTicketInProgress()));

        assertThatThrownBy(() -> this.openTicketService.updateById(OPEN_TICKET_ID, COMPLETED_WITHOUT_END_FIELDS_INPUT))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(Constants.CHECK_THE_END_DATE_AND_END_TIME_FIELDS);

        verify(this.openTicketRepository, never()).save(any(OpenTicket.class));
    }

    @Test
    public void updateByIdThrowsExceptionInProgressWithEndDateAndEndTime() {
        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.of(buildOpenTicketInProgress()));

        assertThatThrownBy(() -> this.openTicketService.updateById(OPEN_TICKET_ID, IN_PROGRESS_WITH_END_FIELDS_INPUT))
                .isInstanceOf(BadRequestException.class)
                .hasMessage(Constants.CHECK_THE_END_DATE_AND_END_TIME_FIELDS);

        verify(this.openTicketRepository, never()).save(any(OpenTicket.class));
    }

    @Test
    public void updateByIdCompletingSetsFinishedByAsAuthenticatedTechnician() {
        var existingOpenTicket = buildOpenTicketInProgress();

        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.of(existingOpenTicket));
        when(this.equipmentService.findIfExists(EQUIPMENT_ID)).thenReturn(EQUIPMENT_ONE);
        when(this.technicianService.findAuthenticated()).thenReturn(TECHNICIAN_ONE);

        var updatedOpenTicket = this.openTicketService.updateById(OPEN_TICKET_ID, COMPLETED_INPUT);

        assertThat(existingOpenTicket.getStatus()).isEqualTo(OpenTicketStatus.COMPLETED);
        assertThat(existingOpenTicket.getFinishedBy()).isEqualTo(TECHNICIAN_ONE);
        assertThat(updatedOpenTicket).isEqualTo(new OpenTicketOutputDTO(existingOpenTicket, getEmailUrl(existingOpenTicket)));
        verify(this.openTicketRepository).save(existingOpenTicket);
    }

    @Test
    public void updateByIdAlreadyCompletedKeepsFinishedBy() {
        var existingOpenTicket = buildOpenTicketCompleted(OTHER_TECHNICIAN);

        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.of(existingOpenTicket));
        when(this.equipmentService.findIfExists(EQUIPMENT_ID)).thenReturn(EQUIPMENT_ONE);

        this.openTicketService.updateById(OPEN_TICKET_ID, COMPLETED_INPUT);

        assertThat(existingOpenTicket.getFinishedBy()).isEqualTo(OTHER_TECHNICIAN);
        verify(this.technicianService, never()).findAuthenticated();
        verify(this.openTicketRepository).save(existingOpenTicket);
    }

    @Test
    public void updateByIdReopeningClearsFinishedBy() {
        var existingOpenTicket = buildOpenTicketCompleted(OTHER_TECHNICIAN);

        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.of(existingOpenTicket));
        when(this.equipmentService.findIfExists(EQUIPMENT_ID)).thenReturn(EQUIPMENT_ONE);

        this.openTicketService.updateById(OPEN_TICKET_ID, IN_PROGRESS_INPUT);

        assertThat(existingOpenTicket.getStatus()).isEqualTo(OpenTicketStatus.IN_PROGRESS);
        assertThat(existingOpenTicket.getFinishedBy()).isNull();
        assertThat(existingOpenTicket.getEndDate()).isNull();
        assertThat(existingOpenTicket.getEndTime()).isNull();
        verify(this.openTicketRepository).save(existingOpenTicket);
    }

    @Test
    public void deleteById() {
        when(this.openTicketRepository.findById(OPEN_TICKET_ID))
                .thenReturn(Optional.of(buildOpenTicketInProgress()));

        assertThatCode(() -> this.openTicketService.deleteById(OPEN_TICKET_ID)).doesNotThrowAnyException();

        verify(this.openTicketRepository).deleteById(OPEN_TICKET_ID);
    }

    @Test
    public void deleteByIdThrowsExceptionNotFound() {
        when(this.openTicketRepository.findById(OPEN_TICKET_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> this.openTicketService.deleteById(OPEN_TICKET_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage(Constants.OPEN_TICKET_NOT_FOUND);

        verify(this.openTicketRepository, never()).deleteById(any(UUID.class));
    }
}
