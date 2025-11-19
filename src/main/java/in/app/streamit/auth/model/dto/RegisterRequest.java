package in.app.streamit.auth.model.dto;


import lombok.Data;

@Data
public class RegisterRequest {
    private String email;
    private String password;
}
