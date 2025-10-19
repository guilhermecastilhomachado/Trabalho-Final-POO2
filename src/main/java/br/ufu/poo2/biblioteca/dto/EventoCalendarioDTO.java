package br.ufu.poo2.biblioteca.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * DTO para eventos do calendário
 * Implementa padrão Data Transfer Object
 */
public class EventoCalendarioDTO {

    private String id;
    private String title;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date start;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date end;

    private String color;
    private String textColor;
    private String description;
    private String type; // emprestimo, devolucao, aviso
    private Long emprestimoId;
    private boolean allDay = true;

    // Construtores
    public EventoCalendarioDTO() {}

    public EventoCalendarioDTO(String id, String title, Date start, String color, String type) {
        this.id = id;
        this.title = title;
        this.start = start;
        this.color = color;
        this.type = type;
        this.textColor = "#ffffff";
    }

    // Getters e Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Date getStart() {
        return start;
    }

    public void setStart(Date start) {
        this.start = start;
    }

    public Date getEnd() {
        return end;
    }

    public void setEnd(Date end) {
        this.end = end;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getEmprestimoId() {
        return emprestimoId;
    }

    public void setEmprestimoId(Long emprestimoId) {
        this.emprestimoId = emprestimoId;
    }

    public boolean isAllDay() {
        return allDay;
    }

    public void setAllDay(boolean allDay) {
        this.allDay = allDay;
    }

    @Override
    public String toString() {
        return "EventoCalendarioDTO{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", start=" + start +
                ", type='" + type + '\'' +
                ", emprestimoId=" + emprestimoId +
                '}';
    }
}
