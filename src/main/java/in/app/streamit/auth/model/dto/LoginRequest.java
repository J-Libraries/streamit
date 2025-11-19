package in.app.streamit.auth.model.dto;


import lombok.Data;

@Data
public class LoginRequest {

    private String email;
    private String password;

}
