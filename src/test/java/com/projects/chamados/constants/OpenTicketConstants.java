package com.projects.chamados.constants;

import com.projects.chamados.dtos.inputs.OpenTicketInputDTO;
import com.projects.chamados.enums.OpenTicketStatus;
import com.projects.chamados.models.OpenTicket;
import com.projects.chamados.models.Technician;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static com.projects.chamados.constants.EquipmentConstants.EQUIPMENT_ID;
import static com.projects.chamados.constants.EquipmentConstants.EQUIPMENT_ONE;
import static com.projects.chamados.constants.TechnicianConstants.TECHNICIAN_ONE;

public class OpenTicketConstants {
    public static final UUID OPEN_TICKET_ID = UUID.randomUUID();
    public static final String ID_CHAMADO = "CH-0001";
    public static final String OTHER_ID_CHAMADO = "CH-0002";

    private static final String INCIDENT = "Câmera sem imagem";
    private static final String OBSERVATIONS = "Observação";
    private static final LocalDate START_DATE = LocalDate.of(2026, 11, 1);
    private static final LocalTime START_TIME = LocalTime.of(8, 0);
    private static final LocalDate END_DATE = LocalDate.of(2026, 11, 1);
    private static final LocalTime END_TIME = LocalTime.of(10, 0);

    public static final Technician OTHER_TECHNICIAN = buildOtherTechnician();

    public static final OpenTicketInputDTO IN_PROGRESS_INPUT = new OpenTicketInputDTO(
            ID_CHAMADO, OpenTicketStatus.IN_PROGRESS, INCIDENT, START_DATE, START_TIME, null, null, OBSERVATIONS, EQUIPMENT_ID);

    public static final OpenTicketInputDTO IN_PROGRESS_OTHER_ID_CHAMADO_INPUT = new OpenTicketInputDTO(
            OTHER_ID_CHAMADO, OpenTicketStatus.IN_PROGRESS, INCIDENT, START_DATE, START_TIME, null, null, OBSERVATIONS, EQUIPMENT_ID);

    public static final OpenTicketInputDTO COMPLETED_INPUT = new OpenTicketInputDTO(
            ID_CHAMADO, OpenTicketStatus.COMPLETED, INCIDENT, START_DATE, START_TIME, END_DATE, END_TIME, OBSERVATIONS, EQUIPMENT_ID);

    public static final OpenTicketInputDTO COMPLETED_WITHOUT_END_FIELDS_INPUT = new OpenTicketInputDTO(
            ID_CHAMADO, OpenTicketStatus.COMPLETED, INCIDENT, START_DATE, START_TIME, null, null, OBSERVATIONS, EQUIPMENT_ID);

    public static final OpenTicketInputDTO COMPLETED_WITH_ONLY_END_DATE_INPUT = new OpenTicketInputDTO(
            ID_CHAMADO, OpenTicketStatus.COMPLETED, INCIDENT, START_DATE, START_TIME, END_DATE, null, OBSERVATIONS, EQUIPMENT_ID);

    public static final OpenTicketInputDTO IN_PROGRESS_WITH_END_FIELDS_INPUT = new OpenTicketInputDTO(
            ID_CHAMADO, OpenTicketStatus.IN_PROGRESS, INCIDENT, START_DATE, START_TIME, END_DATE, END_TIME, OBSERVATIONS, EQUIPMENT_ID);


    public static OpenTicket buildOpenTicketInProgress() {
        return new OpenTicket(OPEN_TICKET_ID, ID_CHAMADO, OpenTicketStatus.IN_PROGRESS, INCIDENT,
                START_DATE, START_TIME, null, null, OBSERVATIONS, TECHNICIAN_ONE, null, EQUIPMENT_ONE);
    }

    public static OpenTicket buildOpenTicketCompleted(Technician finishedBy) {
        return new OpenTicket(OPEN_TICKET_ID, ID_CHAMADO, OpenTicketStatus.COMPLETED, INCIDENT,
                START_DATE, START_TIME, END_DATE, END_TIME, OBSERVATIONS, TECHNICIAN_ONE, finishedBy, EQUIPMENT_ONE);
    }

    private static Technician buildOtherTechnician() {
        var technician = new Technician();
        technician.setId(UUID.randomUUID());
        return technician;
    }
}