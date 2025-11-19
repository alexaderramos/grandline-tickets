package com.grandline.tickets.dto.comment;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentRequest {
    
    @NotBlank(message = "El contenido del comentario es requerido")
    private String content;
    
    private Boolean isInternal = false;
}
