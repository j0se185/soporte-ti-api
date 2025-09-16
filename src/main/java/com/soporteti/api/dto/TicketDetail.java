package com.soporteti.api.dto;

import java.util.List;

public class TicketDetail {
    public Long id;
    public String title;
    public String description;
    public String status;
    public String priority;
    public String created_at;
    public String updated_at;

    public String location;           // <-- NUEVO

    public ApiUser user;
    public ApiUser assignee;
    public List<CommentDTO> comments;
}
